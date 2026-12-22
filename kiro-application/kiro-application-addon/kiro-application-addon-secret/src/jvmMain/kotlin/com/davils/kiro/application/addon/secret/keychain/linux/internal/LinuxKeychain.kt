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
@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.secret.keychain.linux.internal

import com.davils.katalog.files.Disk
import com.davils.katalog.files.FilePath
import com.davils.katalog.files.exists
import com.davils.kiro.application.addon.secret.keychain.Keychain
import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kiro.platform.foreign.dbus.DbusAddress
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.Outcome
import com.davils.krypt.core.SecretBytes
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import java.security.SecureRandom
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

internal class LinuxKeychain(
    private val environment: (String) -> String? = System::getenv,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val timeout: Duration = 10.seconds,
    private val promptTimeout: Duration = 2.minutes,
) : Keychain {
    private val random: SecureRandom = SecureRandom()

    override suspend fun load(entry: KeychainEntry): Outcome<SecretBytes?, KeychainFailure> =
        connected { client -> client.read(entry)?.let(SecretBytes::adopt) }

    override suspend fun store(entry: KeychainEntry, secret: SecretBytes): Outcome<Unit, KeychainFailure> =
        connected { client -> secret.reveal { value -> client.write(entry, value) } }

    override suspend fun delete(entry: KeychainEntry): Outcome<Unit, KeychainFailure> =
        connected { client -> client.delete(entry) }

    override fun toString(): String = "LinuxKeychain"

    private suspend fun <T> connected(block: suspend (SecretServiceClient) -> T): Outcome<T, KeychainFailure> {
        val path = DbusAddress.of(environment)
        val connection = path?.let { found -> DbusConnection.open(found, dispatcher, timeout) }
        val opened = connection ?: return Outcome.Failure(missing(path))
        val client = SecretServiceClient(connection = opened, random = random, promptTimeout = promptTimeout)
        val answer = attempted {
            coroutineScope {
                try {
                    opened.listen(this, onSignal = client::heard)
                    client.begin()
                    block(client)
                } finally {
                    opened.close()
                    client.wipe()
                }
            }
        }
        return answer.fold(onSuccess = { value -> Outcome.Success(value) }, onFailure = ::refused)
    }

    private suspend fun missing(path: FilePath?): KeychainFailure {
        val socket = path?.let { found -> Disk(dispatcher).file(found) }
        val isThere = socket?.exists() ?: false
        return KeychainFailure.Unavailable.takeIf { isThere } ?: KeychainFailure.Absent
    }

    private fun refused(cause: Throwable): Outcome<Nothing, KeychainFailure> =
        Outcome.Failure((cause as? SecretServiceRefusal)?.failure ?: KeychainFailure.Unavailable)
}
