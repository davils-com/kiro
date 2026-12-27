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
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.kiro.application.addon.secret.document.internal.VaultMark
import com.davils.kiro.application.addon.secret.internal.FormerVault
import com.davils.kiro.application.addon.secret.internal.refuse
import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePrompt
import com.davils.krypt.primitive.Crypto
import kotlinx.io.bytestring.ByteString

internal class KeyGuards(
    private val configuration: SecretsConfiguration,
    platform: PlatformKeys,
    prompt: PassphrasePrompt,
    crypto: Crypto,
    private val naming: ServiceName,
) {
    private val sources: KeySources = configuration.keys

    private val keyService: KeyGuard? = sources.service?.let { found ->
        KeyServiceGuard(service = found, revisions = sources.ledger, naming = naming)
    }

    private val keychain: KeychainGuard? = (sources.keychain ?: platform.keychain)
        ?.takeIf { keyService == null }
        ?.let { found -> KeychainGuard(found, crypto, naming) }

    private val browser: KeyGuard? = platform.browser.takeIf { sources.keychain == null && keyService == null }

    private val passphrase: KeyGuard = PassphraseGuard(
        prompt = { request ->
            val answer = prompt.ask(request)
            platform.console?.takeIf { answer == PassphraseAnswer.Unavailable }?.ask(request) ?: answer
        },
        crypto = crypto,
        minimumLength = configuration.minimumPassphrase,
    )

    suspend fun forNew(): KeyGuard {
        val found = keyService ?: browser ?: reachable() ?: passphrase
        return permitted(found)
    }

    suspend fun trusted(protection: Protection): KeyGuard {
        val guard = of(protection)
        val stronger = keychain?.takeIf { protection < Protection.Keychain }
        val isPlanted = stronger != null && !stronger.isAbsent() && stronger.isKnowingAny()
        return guard.takeUnless { isPlanted } ?: refuse(SecretFailure.Refused)
    }

    fun follow(mark: VaultMark?) {
        naming.follow(mark)
    }

    fun markOf(header: VaultHeader): VaultMark =
        VaultMark(vaultId = header.vaultId, protection = header.protection, service = naming.current)

    fun isMarked(mark: VaultMark?, header: VaultHeader): Boolean = mark?.isOf(header, naming.current) ?: false

    suspend fun isCutOff(): Boolean = keychain?.isAbsent() ?: false

    suspend fun isCrowded(): Boolean = reachable()?.isKnowingAny() ?: false

    suspend fun strangerOf(header: VaultHeader): SecretFailure {
        val isUnknown = header.protection == Protection.Keychain && keychain?.isKnowing(header.vaultId) == false
        return SecretFailure.KeyUnknown.takeIf { isUnknown } ?: SecretFailure.Rollback
    }

    suspend fun isOurs(vault: FormerVault): Boolean {
        val isElsewhere = vault.protection == Protection.Keychain && reachable()?.isOurs(vault.vaultId) == false
        return !isElsewhere
    }

    suspend fun forget(vaultId: ByteString, successor: KeyGuard) {
        reachable()?.forget(vaultId)
        keyService?.forget(vaultId)
        browser?.takeUnless { guard -> guard === successor }?.forget(vaultId)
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

    private suspend fun reachable(): KeychainGuard? = keychain?.takeUnless { guard -> guard.isAbsent() }

    private fun permitted(guard: KeyGuard): KeyGuard =
        guard.takeIf { found -> found.protection >= configuration.minimumProtection } ?: refuse(SecretFailure.Refused)
}
