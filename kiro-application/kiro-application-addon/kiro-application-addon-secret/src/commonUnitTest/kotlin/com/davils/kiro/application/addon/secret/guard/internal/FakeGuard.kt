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
import kotlinx.io.bytestring.ByteString

internal class FakeGuard : KeyGuard {
    override val protection: Protection get() = Protection.Browser

    override val isRenewable: Boolean get() = true

    override suspend fun isKnown(): Boolean = false

    override suspend fun create(vaultId: ByteString): Guarded = error("Not used")

    override suspend fun open(
        header: VaultHeader,
        isHeld: Boolean,
        isOpening: suspend (KeyManagementService) -> Boolean,
    ): Guarded = error("Not used")
}
