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
import com.davils.kiro.application.addon.navigation.host.WebWindowPlatform
import com.davils.kiro.application.addon.navigation.ui.BrowserInterfaceConfiguration
import com.davils.kiro.application.addon.navigation.ui.InterfaceConfiguration
import com.davils.kiro.application.addon.navigation.window.WindowPlatform
import com.davils.kiro.application.core.ui.ApplicationInterface

internal class BrowserPresentation(private val browser: BrowserInterfaceConfiguration) : InterfacePlatform {
    override val windows: WindowPlatform = WebWindowPlatform(basePath = browser.basePath)

    override fun present(
        setup: AddonSetup<NavigationConfiguration, Router>,
        configuration: InterfaceConfiguration,
        appearances: Extensions<AppearanceState>,
    ): ApplicationInterface = BrowserInterface(configuration = configuration, browser = browser)

    override fun toString(): String = "$browser"
}
