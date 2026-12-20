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

package com.davils.kiro.application.addon.navigation.ui

import androidx.compose.runtime.Composable
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.ui.internal.InterfacePlatform
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.PreferenceSource
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

/**
 * The validated description of how the addon Navigation shows the application, as [InterfaceBuilder] describes it.
 *
 * Immutable.
 *
 * @since 1.0.0
 */
public class InterfaceConfiguration internal constructor(
    internal val theme: @Composable (Appearance) -> Theme,
    internal val shell: (Router) -> Shell,
    internal val title: (WindowHandle, String) -> String,
    internal val shortcuts: Set<MenuKey>,
    internal val leaveDialog: @Composable (LeaveRequest?, LeaveConfirmation) -> Unit,
    internal val preferences: PreferenceSource,
    internal val platform: InterfacePlatform,
) : Validatable {
    override fun ValidationScope.validate(): Unit = Unit

    /**
     * Shows the platform and the number of menus.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String = "InterfaceConfiguration(platform=$platform, shortcuts=${shortcuts.size})"
}
