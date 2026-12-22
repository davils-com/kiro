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
import kotlin.time.Duration

internal const val VAULT: String = "vault"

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
    private var isClosed: Boolean = false

    val state: StateFlow<VaultState> = current.asStateFlow()

    var protection: Protection? = null
        private set

    fun health(): HealthStatus {
        val isWeak = protection?.let { found -> found < Protection.Keychain } ?: false
        if (current.value is VaultState.Unusable) return HealthStatus.Down
        return HealthStatus.Degraded.takeIf { isWeak || audit.isFailing } ?: HealthStatus.Up
    }

    suspend fun <T> reading(
        action: AuditAction,
        subject: String = VAULT,
        block: suspend (OpenVault) -> T,
    ): Outcome<T, SecretFailure> = using.withLock {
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
    ): Outcome<T, SecretFailure> = using.withLock {
        val change = Change(action, subject)
        val result = guarded {
            val _ = opened()
            store.exclusively { change.block(opened(isForced = true)) }
        }
        if (result is Outcome.Failure) {
            val _ = recorded(action, subject, result)
        }
        result
    }

    suspend fun reopening(action: AuditAction, block: suspend () -> OpenVault): Outcome<Unit, SecretFailure> =
        using.withLock {
            dismiss()
            val result = guarded {
                if (isClosed) refuse(SecretFailure.Closed)
                val _ = adopt(block())
            }
            val isRecorded = recorded(action, VAULT, result)
            result.takeIf { isRecorded } ?: Outcome.Failure(SecretFailure.AuditUnavailable)
        }

    suspend fun opening(): Outcome<Unit, SecretFailure> = using.withLock {
        guarded { val _ = opened() }
    }

    suspend fun lock() {
        using.withLock { dismiss() }
    }

    suspend fun close() {
        using.withLock {
            isClosed = true
            dismiss()
        }
    }

    fun abandon() {
        isClosed = true
        locking?.cancel()
        vault?.let(store::wipe)
        vault = null
    }

    private suspend fun opened(isForced: Boolean = false): OpenVault {
        if (isClosed) refuse(SecretFailure.Closed)
        val known = vault
        val found = known?.let { open -> store.refreshed(open, isForced) }
        if (known != null && found == null) dismiss()
        if (found != null) return adopt(found)
        val result = guarded { store.open(isHeld = isForced) }
        val isRecorded = recorded(AuditEntries.OPEN, VAULT, result)
        return when (result) {
            is Outcome.Success -> admitted(result.value, isRecorded)
            is Outcome.Failure -> unusable(result.failure)
        }
    }

    private fun admitted(opened: OpenVault, isRecorded: Boolean): OpenVault {
        if (!isRecorded) {
            store.wipe(opened)
            unusable(SecretFailure.AuditUnavailable)
        }
        return adopt(opened)
    }

    private fun unusable(failure: SecretFailure): Nothing {
        val state = VaultState.Unusable(failure)
        val isNew = current.value != state
        current.value = state
        if (isNew) telemetry.unusable(failure)
        refuse(failure)
    }

    private fun adopt(opened: OpenVault): OpenVault {
        val isNew = vault == null
        vault = opened
        protection = opened.guard.protection
        current.value = VaultState.Open
        if (isNew) telemetry.opened(protection = opened.guard.protection, secrets = opened.directory.entries.size)
        locking?.cancel()
        locking = scope.launch {
            delay(lockAfter)
            using.withLock { withContext(NonCancellable) { wipe() } }
        }
        return opened
    }

    private suspend fun dismiss() {
        locking?.cancel()
        withContext(NonCancellable) { wipe() }
    }

    private suspend fun wipe() {
        val open = vault ?: return
        vault = null
        val _ = audit.isRecorded(action = AuditEntries.LOCK, subject = VAULT, outcome = AuditOutcome.Succeeded)
        audit.seal(open.directory.auditKey)
        store.wipe(open)
        current.value = VaultState.Locked
        telemetry.locked()
    }

    private suspend fun recorded(action: AuditAction, subject: String, result: Outcome<*, SecretFailure>): Boolean {
        val failure = (result as? Outcome.Failure)?.failure
        val refused = AuditOutcome.Failed.takeIf { failure in broken } ?: AuditOutcome.Refused
        val outcome = refused.takeIf { failure != null } ?: AuditOutcome.Succeeded
        telemetry.accessed(action = action.value, outcome = outcome.name)
        return audit.isRecorded(action = action, subject = subject, outcome = outcome)
    }

    inner class Change(private val action: AuditAction, private val subject: String) {
        suspend fun announce() {
            val isRecorded = recorded(action, subject, Outcome.Success(Unit))
            if (!isRecorded) refuse(SecretFailure.AuditUnavailable)
        }

        fun replace(vault: OpenVault) {
            val _ = adopt(vault)
        }
    }
}
