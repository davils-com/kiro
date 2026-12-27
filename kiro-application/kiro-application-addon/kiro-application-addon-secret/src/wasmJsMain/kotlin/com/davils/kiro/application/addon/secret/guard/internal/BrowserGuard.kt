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
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.kiro.application.addon.secret.internal.refuse
import com.davils.kore.core.failure.attempted
import com.davils.krypt.keyset.kms.KeyManagementService
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.decodeToString
import kotlinx.io.bytestring.encodeToByteString

internal class BrowserGuard(private val service: String) : KeyGuard {
    private val waiting: MutableMap<ByteString, String> = mutableMapOf()

    override val protection: Protection get() = Protection.Browser

    override val isRenewable: Boolean get() = true

    override suspend fun isKnown(): Boolean = false

    override suspend fun create(vaultId: ByteString): Guarded {
        val id = answered { BrowserKeys.create(service) }
        waiting[vaultId] = id
        return Guarded(service = serviceOf(id), parameters = id.encodeToByteString(), onCommit = { promote(id) })
    }

    override suspend fun open(
        header: VaultHeader,
        isHeld: Boolean,
        isOpening: suspend (KeyManagementService) -> Boolean,
    ): Guarded? {
        val id = header.parameters.decodeToString()
        val place = answered { BrowserKeys.placeOf(store = service, id = id) }
        if (place == KeyPlace.Nowhere && isHeld) refuse(SecretFailure.KeyLost)
        if (place == KeyPlace.Waiting && isHeld) promote(id)
        val isReady = place == KeyPlace.Current || isHeld
        return Guarded(service = serviceOf(id), parameters = header.parameters).takeIf { isReady }
    }

    override suspend fun discard(vaultId: ByteString) {
        val id = waiting.remove(vaultId) ?: return
        answered { BrowserKeys.discard(store = service, id = id) }
    }

    override suspend fun forget(vaultId: ByteString) {
        answered { BrowserKeys.forget(service) }
    }

    private suspend fun promote(id: String) {
        val isPromoted = answered { BrowserKeys.isPromoted(store = service, id = id) }
        if (!isPromoted) refuse(SecretFailure.KeyLost)
    }

    private fun serviceOf(id: String): KeyManagementService = BrowserKeyService(store = service, id = id)

    private suspend fun <T> answered(call: suspend () -> T): T {
        val answer = attempted { call() }
        return answer.getOrElse { _ -> refuse(SecretFailure.Unavailable) }
    }
}
