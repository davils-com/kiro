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

import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.internal.refuse
import com.davils.kore.core.failure.attempted
import com.davils.krypt.keyset.store.RevisionLedger
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.toHexString

private const val ATTEMPTS: Int = 5

internal class ServiceLedger(private val ledger: RevisionLedger, private val naming: ServiceName) : Ledger {
    override suspend fun current(vaultId: ByteString): Long? = answered {
        val former = naming.former?.let { service -> ledger.current(nameOf(service, vaultId)) }
        listOfNotNull(ledger.current(nameOf(naming.current, vaultId)), former).maxOrNull()
    }

    override suspend fun record(vaultId: ByteString, revision: Long) {
        val name = nameOf(naming.current, vaultId)
        repeat(ATTEMPTS) {
            if (answered { isRecorded(name, revision) }) return
        }
        refuse(SecretFailure.Unavailable)
    }

    private suspend fun isRecorded(name: String, revision: Long): Boolean {
        val expected = ledger.current(name)
        val isKnown = expected != null && expected >= revision
        return isKnown || ledger.record(name = name, revision = revision, expected = expected)
    }

    private suspend fun <T> answered(call: suspend () -> T): T {
        val answer = attempted { call() }
        return answer.getOrElse { _ -> refuse(SecretFailure.Unavailable) }
    }

    private fun nameOf(service: String, vaultId: ByteString): String = "$service.${vaultId.toHexString()}"
}
