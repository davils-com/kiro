/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.davils.kiro.application.addon.secret.internal

import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.secret.Protection
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.VaultState
import com.davils.kiro.application.addon.secret.audit.internal.AuditEntries
import com.davils.kiro.application.addon.secret.audit.internal.AuditLog
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.krypt.core.SecretBytes
import com.davils.krypt.core.audit.AuditAction
import com.davils.krypt.core.audit.AuditOutcome
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.concurrent.Volatile
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal const val VAULT: String = "vault"

private val patience: Duration = 3.seconds

private val broken: Set<SecretFailure> = setOf(
    SecretFailure.Damaged,
    SecretFailure.Unavailable,
    SecretFailure.AuditUnavailable,
)

internal class VaultSession(
    private val store: VaultStore,
    private val audit: AuditLog,
    private val telemetry: SecretTelemetry,
    private val scope: CoroutineScope,
    private val lockAfter: Duration,
) {
    private val using: Mutex = Mutex()
    private val current: MutableStateFlow<VaultState> = MutableStateFlow(VaultState.Locked)
    private var vault: OpenVault? = null
    private var locking: Job? = null

    @Volatile
    private var isClosed: Boolean = false

    @Volatile
    private var isBlind: Boolean = false

    @Volatile
    private var isWaiting: Boolean = false

    val state: StateFlow<VaultState> = current.asStateFlow()

    var protection: Protection? = null
        private set

    fun health(): HealthStatus {
        if (current.value is VaultState.Unusable) return HealthStatus.Down
        val isImpaired = isBlind || store.isUntold || audit.isFailing || audit.isTorn
        return HealthStatus.Degraded.takeIf { isImpaired } ?: HealthStatus.Up
    }

    suspend fun <T> reading(
        action: AuditAction,
        subject: String = VAULT,
        block: suspend (OpenVault) -> T,
    ): Outcome<T, SecretFailure> = answered {
        val result = guarded { block(opened()) }
        val isRecorded = recorded(action, subject, result)
        if (isRecorded) return result
        ((result as? Outcome.Success)?.value as? SecretBytes)?.destroy()
        Outcome.Failure(SecretFailure.AuditUnavailable)
    }

    suspend fun <T> changing(
        action: AuditAction,
        subject: String = VAULT,
        block: suspend Change.(OpenVault) -> T,
    ): Outcome<T, SecretFailure> = answered {
        val change = Change(action, subject)
        val result = guarded {
            val _ = opened()
            store.exclusively { change.block(opened(isHeld = true)) }
        }
        if (result is Outcome.Failure) {
            val _ = recorded(action, subject, result)
        }
        result
    }

    suspend fun reopening(action: AuditAction, block: suspend Change.() -> OpenVault): Outcome<Unit, SecretFailure> =
        answered {
            val change = Change(action, VAULT)
            val result = guarded {
                if (isClosed) refuse(SecretFailure.Closed)
                val _ = adopt(change.block())
            }
            val failure = result.failureOrNull()
            if (failure != null) {
                val _ = recorded(action, VAULT, result)
                if (change.isReleased) show(failure)
            }
            result
        }

    suspend fun opening(): Outcome<Unit, SecretFailure> = exclusively {
        try {
            guarded { val _ = opened() }
        } finally {
            isWaiting = false
        }
    }

    fun waitOn() {
        val waiting = VaultState.Unusable(SecretFailure.Locked)
        isWaiting = true
        val isShown = current.compareAndSet(expect = VaultState.Locked, update = waiting)
        if (isShown) return telemetry.waiting()
        isWaiting = false
    }

    suspend fun lock() {
        exclusively { dismiss() }
    }

    suspend fun close() {
        isClosed = true
        val _ = withTimeoutOrNull(patience) { exclusively { } }
    }

    fun abandon() {
        isClosed = true
        locking?.cancel()
        vault?.let(store::wipe)
        vault = null
    }

    private suspend inline fun <T> answered(block: () -> Outcome<T, SecretFailure>): Outcome<T, SecretFailure> {
        if (isWaiting) return Outcome.Failure(SecretFailure.Locked)
        return exclusively(block)
    }

    private suspend inline fun <T> exclusively(block: () -> T): T = using.withLock {
        try {
            block()
        } finally {
            if (isClosed) withContext(NonCancellable) { dismiss() }
        }
    }

    private suspend fun opened(isHeld: Boolean = false): OpenVault {
        if (isClosed) refuse(SecretFailure.Closed)
        val known = vault
        val refreshed = guarded { known?.let { open -> store.refreshed(open, isHeld) } }
        val found = when (refreshed) {
            is Outcome.Success -> refreshed.value
            is Outcome.Failure -> unusable(refreshed.failure)
        }
        if (known != null && found == null) dismiss(isAnchoring = false)
        return adopt(found ?: unlocked(isHeld))
    }

    private suspend fun unlocked(isHeld: Boolean): OpenVault {
        val result = guarded { store.open(isHeld = isHeld) }
        val isRecorded = recorded(AuditEntries.OPEN, VAULT, result)
        val opened = when (result) {
            is Outcome.Success -> result.value
            is Outcome.Failure -> unusable(result.failure)
        }
        if (isRecorded) return opened
        store.wipe(opened)
        unusable(SecretFailure.AuditUnavailable)
    }

    private fun unusable(failure: SecretFailure): Nothing {
        show(failure)
        refuse(failure)
    }

    private fun show(failure: SecretFailure) {
        val state = VaultState.Unusable(failure)
        val isNew = current.value != state
        current.value = state
        if (isNew) telemetry.unusable(failure)
    }

    private fun adopt(opened: OpenVault): OpenVault {
        val former = vault?.run { directory.auditKey }
        if (former !== opened.directory.auditKey) former?.destroy()
        vault = opened
        if (isClosed) refuse(SecretFailure.Closed)
        protection = opened.guard.protection
        isBlind = opened.guarded.ledger == null
        val isNew = current.value != VaultState.Open
        isWaiting = false
        current.value = VaultState.Open
        if (isNew) telemetry.opened(vault = opened, isWatched = !isBlind)
        locking?.cancel()
        locking = scope.launch {
            delay(lockAfter)
            exclusively { withContext(NonCancellable) { wipe(isAnchoring = true) } }
        }
        return opened
    }

    private suspend fun dismiss(isAnchoring: Boolean = true) {
        locking?.cancel()
        withContext(NonCancellable) { wipe(isAnchoring) }
    }

    private suspend fun wipe(isAnchoring: Boolean) {
        val open = vault ?: return
        vault = null
        val _ = audit.isRecorded(action = AuditEntries.LOCK, subject = VAULT, outcome = AuditOutcome.Succeeded)
        val anchored = open.takeIf { isAnchoring }?.let { found -> store.seal(found) }
        if (!isAnchoring) store.sealAlone(open)
        store.wipe(open)
        current.value = VaultState.Locked
        telemetry.locked()
        anchored?.let { found -> store.tell(found) }
    }

    private suspend fun recorded(action: AuditAction, subject: String, result: Outcome<*, SecretFailure>): Boolean {
        val failure = result.failureOrNull()
        val refused = AuditOutcome.Failed.takeIf { failure in broken } ?: AuditOutcome.Refused
        val outcome = refused.takeIf { failure != null } ?: AuditOutcome.Succeeded
        telemetry.accessed(action = action.value, outcome = outcome.name)
        return audit.isRecorded(action = action, subject = subject, outcome = outcome)
    }

    inner class Change(private val action: AuditAction, private val subject: String) {
        var isReleased: Boolean = false
            private set

        suspend fun announce() {
            val isRecorded = recorded(action, subject, Outcome.Success(Unit))
            if (!isRecorded) refuse(SecretFailure.AuditUnavailable)
        }

        fun replace(vault: OpenVault) {
            val _ = adopt(vault)
        }

        suspend fun release() {
            isReleased = true
            dismiss()
        }
    }
}
