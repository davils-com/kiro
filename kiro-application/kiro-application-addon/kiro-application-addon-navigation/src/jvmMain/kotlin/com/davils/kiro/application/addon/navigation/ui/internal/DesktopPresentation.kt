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

package com.davils.kiro.application.addon.navigation.ui.internal

import com.davils.kaddon.core.addon.AddonSetup
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.navigation.NavigationConfiguration
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.ui.ApplicationDialogs
import com.davils.kiro.application.addon.navigation.ui.ApplicationParts
import com.davils.kiro.application.addon.navigation.ui.DesktopInterfaceConfiguration
import com.davils.kiro.application.addon.navigation.ui.InterfaceConfiguration
import com.davils.kiro.application.addon.navigation.ui.StartScreens
import com.davils.kiro.application.addon.navigation.window.WindowPlatform
import com.davils.kiro.application.core.activation.ApplicationActivations
import com.davils.kiro.application.core.ui.ApplicationInterface

internal class DesktopPresentation(private val desktop: DesktopInterfaceConfiguration) : InterfacePlatform {
    override val windows: WindowPlatform? get() = null

    override fun present(
        setup: AddonSetup<NavigationConfiguration, Router>,
        configuration: InterfaceConfiguration,
        appearances: Extensions<AppearanceState>,
    ): ApplicationInterface {
        val screens = setup.declare(StartScreens)
        val parts = setup.declare(ApplicationParts)
        val dialogs = setup.declare(ApplicationDialogs)
        val activations = DesktopActivations()
        setup.extend(ApplicationActivations, activations)
        val kinds = setup.configuration.kinds
        return DesktopInterface(
            configuration = configuration,
            desktop = desktop,
            main = kinds.first(),
            screens = screens,
            parts = parts,
            dialogs = dialogs,
            activations = activations,
            appearances = appearances,
        )
    }

    override fun toString(): String = "$desktop"
}
