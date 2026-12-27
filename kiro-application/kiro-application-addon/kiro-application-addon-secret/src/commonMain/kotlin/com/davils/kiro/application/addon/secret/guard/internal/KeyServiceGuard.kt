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
package com.davils.kiro.application.addon.secret.guard.internal

import com.davils.kiro.application.addon.secret.Protection
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.krypt.keyset.kms.KeyManagementService
import com.davils.krypt.keyset.store.RevisionLedger
import kotlinx.io.bytestring.ByteString

internal class KeyServiceGuard(
    private val service: KeyManagementService,
    revisions: RevisionLedger?,
    naming: ServiceName,
) : KeyGuard {
    private val ledger: Ledger? = revisions?.let { found -> ServiceLedger(found, naming) }

    override val protection: Protection get() = Protection.KeyService

    override val isRenewable: Boolean get() = true

    override suspend fun isKnown(): Boolean = false

    override suspend fun create(vaultId: ByteString): Guarded = guarded()

    override suspend fun open(
        header: VaultHeader,
        isHeld: Boolean,
        isOpening: suspend (KeyManagementService) -> Boolean,
    ): Guarded = guarded()

    override suspend fun forget(vaultId: ByteString) {
        ledger?.record(vaultId, Ledger.FINAL)
    }

    private fun guarded(): Guarded = Guarded(service = service, parameters = ByteString(), ledger = ledger)
}
