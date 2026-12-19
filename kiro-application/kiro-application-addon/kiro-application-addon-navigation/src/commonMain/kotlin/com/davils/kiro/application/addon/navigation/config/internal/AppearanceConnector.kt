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

package com.davils.kiro.application.addon.navigation.config.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonSetup
import com.davils.kiro.application.addon.config.ConfigConfiguration
import com.davils.kiro.application.addon.config.ConfigConnector
import com.davils.kiro.application.addon.config.ConfigDeclaration
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.config.OnInvalidText
import com.davils.kiro.application.addon.config.configurationOf
import com.davils.kiro.application.addon.navigation.Appearances
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.config.AppearanceSettings
import com.davils.kiro.application.addon.navigation.config.appearanceConfiguration

internal class AppearanceConnector(defaults: Appearance) : ConfigConnector {
    private val state: KeptAppearance = KeptAppearance(defaults)

    override val name: String get() = "appearance"

    override val configurations: List<ConfigDeclaration<*>> = listOf(
        configurationOf(appearanceConfiguration, defaults = AppearanceSettings.of(defaults)) {
            isProfiled = false
            onInvalid = OnInvalidText.Defaults
        },
    )

    override val isApplied: Boolean get() = true

    override fun AddonSetup<ConfigConfiguration, Configs>.declare() {
        extend(Appearances, state)
    }

    override suspend fun start(context: AddonContext, configs: Configs) {
        state.keep(config = configs.await(appearanceConfiguration), scope = context.scope)
    }
}
