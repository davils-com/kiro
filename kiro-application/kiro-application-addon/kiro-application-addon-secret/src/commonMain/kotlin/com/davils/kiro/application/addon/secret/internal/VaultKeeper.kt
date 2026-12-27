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

import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.document.internal.VaultMark
import com.davils.kiro.application.addon.secret.guard.internal.KeyGuards
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.fold
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.concurrent.Volatile
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val patience: Duration = 2.seconds

internal class VaultKeeper(
    private val files: VaultFiles,
    private val guards: KeyGuards,
    private val telemetry: SecretTelemetry,
) {
    @Volatile
    private var isForgetful: Boolean = false

    @Volatile
    private var isStranded: Boolean = false

    val isUntold: Boolean get() = isForgetful || isStranded

    private var isLost: Boolean = false

    fun assure() {
        if (isLost) refuse(SecretFailure.KeyLost)
    }

    suspend fun written(vault: OpenVault): OpenVault = withContext(NonCancellable) {
        val placed = vault.placed(files.write(vault.document.encoded()))
        remember(placed)
        placed
    }

    suspend fun begun(vault: OpenVault): OpenVault = withContext(NonCancellable) {
        val placed = vault.placed(files.begin(vault.document.encoded()))
        mark(placed)
        remember(placed)
        placed
    }

    suspend fun remember(vault: OpenVault) {
        val told = guarded {
            vault.guarded.commit()
            vault.guarded.ledger?.record(vaultId = vault.vaultId, revision = vault.revision)
        }
        val failure = told.failureOrNull()
        isForgetful = failure != null
        if (failure != null) telemetry.unremembered(failure)
        isLost = failure == SecretFailure.KeyLost
    }

    suspend fun mark(vault: OpenVault, known: VaultMark? = null) {
        if (guards.isMarked(known, vault.header)) return
        val marked = guarded { files.mark(guards.markOf(vault.header)) }
        marked.failureOrNull()?.let(telemetry::unmarked)
    }

    suspend fun house(vault: OpenVault): FileStamp? {
        if (!files.isStray(vault.header)) return vault.stamp
        val housed = guarded { files.house(vault.document) }
        isStranded = housed.failureOrNull() != null
        return housed.fold(
            onSuccess = { stamp -> stamp },
            onFailure = { failure ->
                telemetry.unmoved(failure)
                files.stamp()
            },
        )
    }

    suspend fun sealed(vault: OpenVault) {
        val _ = files.write(vault.document.encoded())
    }

    suspend fun tell(vault: OpenVault) {
        val ledger = vault.guarded.ledger ?: return
        val seal = vault.directory.audit?.seal ?: return
        val _ = quickly {
            ledger.record(vault.vaultId, vault.revision)
            ledger.seal(vault.vaultId, seal)
        }
    }

    suspend fun toldOf(vault: OpenVault): String? = quickly { vault.guarded.ledger?.sealOf(vault.vaultId) }

    private suspend fun <T> quickly(call: suspend () -> T?): T? =
        guarded { withTimeoutOrNull(patience) { call() } }.getOrNull()
}
