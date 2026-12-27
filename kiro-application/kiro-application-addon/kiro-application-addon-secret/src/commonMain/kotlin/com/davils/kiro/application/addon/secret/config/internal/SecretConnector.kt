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
package com.davils.kiro.application.addon.secret.config.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonSetup
import com.davils.kaddon.core.addon.Dependency
import com.davils.kiro.application.addon.config.ConfigConfiguration
import com.davils.kiro.application.addon.config.ConfigConnector
import com.davils.kiro.application.addon.config.ConfigDeclaration
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.config.reloadAll
import com.davils.kiro.application.addon.secret.Protection
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.SecretName
import com.davils.kiro.application.addon.secret.SecretVault
import com.davils.kiro.application.addon.secret.Secrets
import com.davils.kiro.application.addon.secret.VaultState
import com.davils.kiro.application.addon.secret.config.SECRET_SCHEME
import com.davils.kiro.application.addon.secret.read
import com.davils.konfig.core.secret.Secret
import com.davils.konfig.core.secret.SecretResolution
import com.davils.konfig.core.secret.SecretResolver
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch

private val missing: Set<SecretFailure> = setOf(SecretFailure.NotFound, SecretFailure.Expired)

private val denied: VaultState = VaultState.Unusable(SecretFailure.Denied)

internal class SecretConnector : ConfigConnector, SecretResolver {
    private val required: MutableStateFlow<Dependency<SecretVault>?> = MutableStateFlow(null)
    private val running: MutableStateFlow<AddonContext?> = MutableStateFlow(null)
    private val waiting: MutableStateFlow<Boolean> = MutableStateFlow(false)

    override val name: String get() = "secrets"

    override val configurations: List<ConfigDeclaration<*>> get() = emptyList()

    override val isApplied: Boolean get() = true

    override val scheme: String get() = SECRET_SCHEME

    override fun AddonSetup<ConfigConfiguration, Configs>.declare() {
        required.value = requires(Secrets)
    }

    override suspend fun start(context: AddonContext, configs: Configs) {
        running.value = context
        val vault = vault()
        val _ = context.scope.launch {
            vault.state.collect { state ->
                val isDue = state == VaultState.Open && waiting.getAndUpdate { false }
                if (isDue) reload(configs)
            }
        }
    }

    override suspend fun resolve(locator: String): SecretResolution {
        val name = SecretName.parseOrNull(locator) ?: return SecretResolution.Missing
        val vault = vault()
        return vault.takeUnless { found -> isHeldBack(found) }?.let { open -> resolved(open, name) }
            ?: SecretResolution.Failed
    }

    override fun toString(): String = "SecretConnector"

    private suspend fun resolved(vault: SecretVault, name: SecretName): SecretResolution {
        val found = vault.read(name) { secret -> secret.reveal { characters -> Secret(characters.concatToString()) } }
        return when (found) {
            is Outcome.Success -> SecretResolution.Resolved(found.value)
            is Outcome.Failure -> unresolved(found.failure)
        }
    }

    private fun vault(): SecretVault = checkNotNull(required.value) { "The vault is required in the setup" }.get()

    private fun isHeldBack(vault: SecretVault): Boolean {
        val isRunning = running.value != null
        if (!isRunning || !isAsking(vault)) return false
        waitForVault()
        return isAsking(vault)
    }

    private fun isAsking(vault: SecretVault): Boolean {
        val state = vault.state.value
        val isBehindUser = vault.protection == Protection.Passphrase || state == denied
        return isBehindUser && state != VaultState.Open
    }

    private fun waitForVault() {
        val context = running.value ?: return
        if (waiting.getAndUpdate { true }) return
        val _ = isolated {
            context.logger.log(LogLevel.Warn) {
                "The vault is not open, so a configuration with a secret keeps its values until it is"
            }
        }
    }

    @OptIn(DavilsInternal::class)
    private suspend fun reload(configs: Configs) {
        val _ = attempted { configs.reloadAll() }
    }

    private fun unresolved(failure: SecretFailure): SecretResolution {
        if (failure in missing) return SecretResolution.Missing
        waitForVault()
        return SecretResolution.Failed
    }
}
