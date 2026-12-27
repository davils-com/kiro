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
import com.davils.kiro.application.addon.instance.Instance
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.core.policy.OnPlaintextSecret
import com.davils.konfig.core.policy.OnUnknown
import com.davils.konfig.core.validated
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.log
import kotlinx.coroutines.flow.MutableStateFlow

internal val instanceConfiguration: ConfigDefinition<InstanceSettings> = configuration("instance") {
    policies {
        onUnknown = OnUnknown.Fail
        onPlaintextSecret = OnPlaintextSecret.Refuse
    }
    validated()
}

internal class InstanceConnector(private val environmentPrefix: String?) : ConfigConnector {
    private val source: MutableStateFlow<InstanceSource?> = MutableStateFlow(null)
    private val applied: MutableStateFlow<Boolean> = MutableStateFlow(true)

    override val name: String get() = "instance"

    override val configurations: List<ConfigDeclaration<*>> = listOf(declaration())

    override val isApplied: Boolean get() = applied.value

    override fun AddonSetup<ConfigConfiguration, Configs>.declare() {
        val _ = requires(Instance)
        val created = InstanceSource(configuration, environmentPrefix)
        source.value = created
        extend(InstanceSources, created)
    }

    override suspend fun start(context: AddonContext, configs: Configs) {
        val config = configs.await(instanceConfiguration)
        val isRead = source.value?.isRead(config.value.value) == true
        applied.value = isRead
        if (!isRead) warn(context)
    }

    private fun declaration(): ConfigDeclaration<InstanceSettings> {
        val prefix = environmentPrefix
        return configurationOf(instanceConfiguration) { environmentPrefix = prefix }
    }

    private fun warn(context: AddonContext) {
        val _ = isolated {
            context.logger.log(LogLevel.Warn) {
                "The settings of the instance changed since it was elected, so they apply from the next start on"
            }
        }
    }
}
