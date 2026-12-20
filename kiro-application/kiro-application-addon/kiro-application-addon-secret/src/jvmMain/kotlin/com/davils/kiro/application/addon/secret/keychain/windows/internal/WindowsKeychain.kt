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
package com.davils.kiro.application.addon.secret.keychain.windows.internal

import com.davils.kiro.application.addon.secret.keychain.Keychain
import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.Outcome
import com.davils.krypt.core.SecretBytes
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val failures: Map<Int, KeychainFailure> = mapOf(
    CredentialError.ACCESS_DENIED to KeychainFailure.Denied,
    CredentialError.NO_LOGON_SESSION to KeychainFailure.Absent,
)

private val gone: Set<Int> = setOf(CredentialError.NONE, CredentialError.NOT_FOUND)

internal class WindowsKeychain(
    private val credentials: Credentials,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : Keychain {
    override suspend fun load(entry: KeychainEntry): Outcome<SecretBytes?, KeychainFailure> = answering {
        val found = credentials.read(targetOf(entry))
        val isFine = found.error in gone
        Outcome.Success(found.value?.let(SecretBytes::adopt)).takeIf { isFine } ?: refused(found.error)
    }

    override suspend fun store(entry: KeychainEntry, secret: SecretBytes): Outcome<Unit, KeychainFailure> = answering {
        val error = secret.reveal { value ->
            credentials.write(target = targetOf(entry), user = entry.account, value = value)
        }
        Outcome.Success(Unit).takeIf { error == CredentialError.NONE } ?: refused(error)
    }

    override suspend fun delete(entry: KeychainEntry): Outcome<Unit, KeychainFailure> = answering {
        val error = credentials.delete(targetOf(entry))
        Outcome.Success(Unit).takeIf { error in gone } ?: refused(error)
    }

    override fun toString(): String = "WindowsKeychain"

    private fun targetOf(entry: KeychainEntry): String = "${entry.service}/${entry.account}"

    private fun refused(error: Int): Outcome<Nothing, KeychainFailure> =
        Outcome.Failure(failures[error] ?: KeychainFailure.Unavailable)

    private suspend fun <T> answering(block: () -> Outcome<T, KeychainFailure>): Outcome<T, KeychainFailure> =
        withContext(dispatcher) {
            val answer = attempted { block() }
            answer.getOrElse { _ -> Outcome.Failure(KeychainFailure.Unavailable) }
        }
}
