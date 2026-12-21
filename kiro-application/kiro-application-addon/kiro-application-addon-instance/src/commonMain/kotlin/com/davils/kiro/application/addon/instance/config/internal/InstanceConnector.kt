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

package com.davils.kiro.application.addon.instance.config.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonSetup
import com.davils.kiro.application.addon.config.ConfigConfiguration
import com.davils.kiro.application.addon.config.ConfigConnector
import com.davils.kiro.application.addon.config.ConfigDeclaration
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.config.configurationOf
import com.davils.kiro.application.addon.instance.internal.Policy
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.core.policy.OnPlaintextSecret
import com.davils.konfig.core.policy.OnUnknown
import com.davils.konfig.core.validated

internal val instanceConfiguration: ConfigDefinition<InstanceSettings> = configuration("instance") {
    policies {
        onUnknown = OnUnknown.Fail
        onPlaintextSecret = OnPlaintextSecret.Refuse
    }
    validated()
}

internal fun policyOf(configs: Configs): Policy? {
    val live = configs.find(instanceConfiguration) ?: return null
    return live.value.value.toPolicy()
}

internal class InstanceConnector(environmentPrefix: String?) : ConfigConnector {
    override val name: String get() = "instance"

    override val configurations: List<ConfigDeclaration<*>> =
        listOf(configurationOf(instanceConfiguration) { this.environmentPrefix = environmentPrefix })

    override val isApplied: Boolean get() = true

    override fun AddonSetup<ConfigConfiguration, Configs>.declare() = Unit

    override suspend fun start(context: AddonContext, configs: Configs) {
        val _ = configs.await(instanceConfiguration)
    }
}
