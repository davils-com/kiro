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
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.SecretName
import com.davils.kiro.application.addon.secret.SecretVault
import com.davils.kiro.application.addon.secret.Secrets
import com.davils.kiro.application.addon.secret.config.SECRET_SCHEME
import com.davils.kiro.application.addon.secret.read
import com.davils.konfig.core.secret.Secret
import com.davils.konfig.core.secret.SecretResolution
import com.davils.konfig.core.secret.SecretResolver
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.flow.MutableStateFlow

private val missing: Set<SecretFailure> = setOf(SecretFailure.NotFound, SecretFailure.Expired)

internal class SecretConnector : ConfigConnector, SecretResolver {
    private val required: MutableStateFlow<Dependency<SecretVault>?> = MutableStateFlow(null)

    override val name: String get() = "secrets"

    override val configurations: List<ConfigDeclaration<*>> get() = emptyList()

    override val isApplied: Boolean get() = true

    override val scheme: String get() = SECRET_SCHEME

    override fun AddonSetup<ConfigConfiguration, Configs>.declare() {
        required.value = requires(Secrets)
    }

    override suspend fun start(context: AddonContext, configs: Configs) = Unit

    override suspend fun resolve(locator: String): SecretResolution {
        val name = SecretName.parseOrNull(locator) ?: return SecretResolution.Missing
        val vault = checkNotNull(required.value) { "The vault is required in the setup" }.get()
        val found = vault.read(name) { secret -> secret.reveal { characters -> Secret(characters.concatToString()) } }
        return when (found) {
            is Outcome.Success -> SecretResolution.Resolved(found.value)
            is Outcome.Failure -> unresolved(found.failure)
        }
    }

    override fun toString(): String = "SecretConnector"

    private fun unresolved(failure: SecretFailure): SecretResolution =
        SecretResolution.Missing.takeIf { failure in missing } ?: SecretResolution.Failed
}
