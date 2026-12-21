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
package com.davils.kiro.application.testing

import com.davils.kiro.application.addon.secret.keychain.Keychain
import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kore.core.outcome.Outcome
import com.davils.krypt.core.SecretBytes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * A keychain in memory for the tests of an application with the addon `Secrets`, so that a test never touches the one
 * of the computer: `install(Secrets) { keychain = KeychainMock() }`.
 *
 * Thread-safe. Two applications that share one behave like two starts of the same application.
 *
 * @param failure what every call answers with, or `null` to work.
 * @constructor Creates an empty keychain.
 * @since 1.0.0
 */
public class KeychainMock(failure: KeychainFailure? = null) : Keychain {
    private val kept: MutableStateFlow<Map<KeychainEntry, SecretBytes>> = MutableStateFlow(emptyMap())

    private val failing: MutableStateFlow<KeychainFailure?> = MutableStateFlow(failure)

    /**
     * The places that have a value.
     *
     * @since 1.0.0
     */
    public val entries: Set<KeychainEntry> get() = kept.value.keys

    /**
     * Makes every call from now on fail.
     *
     * @param failure what they answer with, or `null` to work again.
     * @since 1.0.0
     */
    public fun fail(failure: KeychainFailure?) {
        failing.value = failure
    }

    /**
     * Forgets every value, such as after the keychain of a user was reset.
     *
     * @since 1.0.0
     */
    public fun clear() {
        kept.value = emptyMap()
    }

    override suspend fun load(entry: KeychainEntry): Outcome<SecretBytes?, KeychainFailure> =
        answer { kept.value[entry]?.copy() }

    override suspend fun store(entry: KeychainEntry, secret: SecretBytes): Outcome<Unit, KeychainFailure> =
        answer { kept.update { found -> found + (entry to secret.copy()) } }

    override suspend fun delete(entry: KeychainEntry): Outcome<Unit, KeychainFailure> =
        answer { kept.update { found -> found - entry } }

    /**
     * Shows the number of values.
     *
     * @return the keychain as text.
     * @since 1.0.0
     */
    override fun toString(): String = "KeychainMock(entries=${kept.value.size})"

    private fun <T> answer(block: () -> T): Outcome<T, KeychainFailure> =
        failing.value?.let { found -> Outcome.Failure(found) } ?: Outcome.Success(block())
}
