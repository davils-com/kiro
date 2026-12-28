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

package com.davils.kiro.application.addon.navigation.ui.fixture

import com.davils.kaddon.core.addon.AddonSetup
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.navigation.NavigationConfiguration
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.ui.DesktopInterfaceConfiguration
import com.davils.kiro.application.addon.navigation.ui.InterfaceConfiguration
import com.davils.kiro.application.addon.navigation.ui.internal.DesktopInterface
import com.davils.kiro.application.addon.navigation.ui.internal.DesktopPresentation
import com.davils.kiro.application.addon.navigation.ui.internal.InterfacePlatform
import com.davils.kiro.application.addon.navigation.window.WindowPlatform
import com.davils.kiro.application.core.ui.ApplicationInterface
import io.kotest.matchers.types.shouldBeInstanceOf

internal class CapturingPlatform : InterfacePlatform {
    private var platform: DesktopPresentation? = null
    private var presented: DesktopInterface? = null

    val shown: DesktopInterface get() = checkNotNull(presented)

    override val windows: WindowPlatform? get() = platform?.windows

    fun capture(desktop: DesktopInterfaceConfiguration): InterfacePlatform {
        platform = DesktopPresentation(desktop)
        return this
    }

    override fun present(
        setup: AddonSetup<NavigationConfiguration, Router>,
        configuration: InterfaceConfiguration,
        appearances: Extensions<AppearanceState>,
    ): ApplicationInterface {
        val shown = checkNotNull(platform)
        val created = shown.present(setup = setup, configuration = configuration, appearances = appearances)
        presented = created.shouldBeInstanceOf<DesktopInterface>()
        return created
    }
}
