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

import com.davils.kiro.application.addon.secret.Protection
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.VaultMaintenance
import com.davils.kiro.application.addon.secret.audit.AuditReport
import com.davils.kiro.application.addon.secret.audit.internal.AuditEntries
import com.davils.kiro.application.addon.secret.audit.internal.AuditLog
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.Outcome

internal class VaultMaintenanceImpl(
    private val session: VaultSession,
    private val store: VaultStore,
    private val audit: AuditLog,
) : VaultMaintenance {
    override suspend fun rotate(): Outcome<Unit, SecretFailure> = session.changing(AuditEntries.ROTATE) { vault ->
        announce()
        replace(store.rotated(vault))
        store.assure()
    }

    override suspend fun changePassphrase(): Outcome<Unit, SecretFailure> =
        session.changing(AuditEntries.PASSPHRASE) { vault ->
            if (vault.guard.protection != Protection.Passphrase) refuse(SecretFailure.Refused)
            announce()
            replace(store.reprotected(vault))
        }

    override suspend fun acceptRestored(): Outcome<Unit, SecretFailure> = session.reopening(AuditEntries.RESTORE) {
        announce()
        release()
        store.open(isRestored = true)
    }

    override suspend fun reset(): Outcome<Unit, SecretFailure> = renewed(isCutOffAccepted = false)

    override suspend fun resetWithoutKeychain(): Outcome<Unit, SecretFailure> = renewed(isCutOffAccepted = true)

    override suspend fun verifyAudit(): Outcome<AuditReport, SecretFailure> =
        session.reading(AuditEntries.VERIFY) { vault ->
            val report = attempted { audit.verify(vault.directory.auditKey, store.anchorOf(vault)) }
            report.getOrElse { _ -> refuse(SecretFailure.Unavailable) }
        }

    override fun toString(): String = "VaultMaintenance"

    private suspend fun renewed(isCutOffAccepted: Boolean): Outcome<Unit, SecretFailure> =
        session.reopening(AuditEntries.RESET) {
            store.renewed(isCutOffAccepted) {
                announce()
                release()
            }
        }
}
