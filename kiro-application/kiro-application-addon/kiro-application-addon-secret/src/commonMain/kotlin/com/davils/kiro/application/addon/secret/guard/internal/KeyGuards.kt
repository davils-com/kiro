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
import com.davils.kiro.application.addon.secret.SecretsConfiguration
import com.davils.kiro.application.addon.secret.internal.refuse
import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePrompt
import com.davils.krypt.primitive.Crypto

internal class KeyGuards(
    private val configuration: SecretsConfiguration,
    platform: PlatformKeys,
    prompt: PassphrasePrompt,
    crypto: Crypto,
    service: String,
) {
    private val keyService: KeyGuard? = configuration.keyService?.let(::KeyServiceGuard)

    private val keychain: KeychainGuard? =
        (configuration.keychain ?: platform.keychain)?.let { found -> KeychainGuard(found, crypto, service) }

    private val browser: KeyGuard? = platform.browser.takeIf { configuration.keychain == null }

    private val passphrase: KeyGuard = PassphraseGuard(
        prompt = { request ->
            val answer = prompt.ask(request)
            platform.console?.takeIf { answer == PassphraseAnswer.Unavailable }?.ask(request) ?: answer
        },
        crypto = crypto,
        minimumLength = configuration.minimumPassphrase,
    )

    suspend fun forNew(): KeyGuard {
        val found = keyService ?: browser ?: keychain?.takeUnless { guard -> guard.isAbsent() } ?: passphrase
        return permitted(found)
    }

    suspend fun trusted(protection: Protection): KeyGuard {
        val guard = of(protection)
        val stronger = keychain?.takeIf { protection < Protection.Keychain }
        val isPlanted = stronger != null && !stronger.isAbsent() && stronger.isKnown()
        return guard.takeUnless { isPlanted } ?: refuse(SecretFailure.Refused)
    }

    fun of(protection: Protection): KeyGuard {
        val found = when (protection) {
            Protection.Passphrase -> passphrase
            Protection.Browser -> browser
            Protection.Keychain -> keychain
            Protection.KeyService -> keyService
        }
        val isOther = keyService != null && protection != Protection.KeyService
        return permitted(found.takeUnless { isOther } ?: refuse(SecretFailure.Refused))
    }

    private fun permitted(guard: KeyGuard): KeyGuard =
        guard.takeIf { found -> found.protection >= configuration.minimumProtection } ?: refuse(SecretFailure.Refused)
}
