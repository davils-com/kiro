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
import com.davils.kiro.application.addon.secret.internal.refuse
import com.davils.kore.core.failure.attempted
import com.davils.krypt.keyset.kms.KeyManagementService
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.decodeToString
import kotlinx.io.bytestring.encodeToByteString

private const val CURRENT: String = "current"

private const val NEXT: String = "next"

internal class BrowserGuard(private val service: String) : KeyGuard {
    override val protection: Protection get() = Protection.Browser

    override val isRenewable: Boolean get() = true

    override suspend fun isKnown(): Boolean = false

    override suspend fun create(): Guarded {
        val id = answered { BrowserKeys.create(store = service, slot = NEXT) }
        return Guarded(service = serviceOf(id), parameters = id.encodeToByteString(), onCommit = { promote(id) })
    }

    override suspend fun open(parameters: ByteString, isOpening: suspend (KeyManagementService) -> Boolean): Guarded {
        val id = parameters.decodeToString()
        val slot = answered { BrowserKeys.slotOf(store = service, id = id) }
        if (slot.isEmpty()) refuse(SecretFailure.KeyLost)
        if (slot == NEXT) promote(id)
        return Guarded(service = serviceOf(id), parameters = parameters)
    }

    override suspend fun forget() {
        answered { BrowserKeys.forget(service) }
    }

    private suspend fun promote(id: String) {
        answered { BrowserKeys.promote(store = service, id = id, from = NEXT, to = CURRENT) }
    }

    private fun serviceOf(id: String): KeyManagementService = BrowserKeyService(store = service, id = id)

    private suspend fun <T> answered(call: suspend () -> T): T {
        val answer = attempted { call() }
        return answer.getOrElse { _ -> refuse(SecretFailure.Unavailable) }
    }
}
