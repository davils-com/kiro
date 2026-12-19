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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.ui.internal.FrameSettings
import com.davils.kiro.application.addon.navigation.ui.internal.MenuActions
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

/**
 * The validated description of an application on the desktop, as [DesktopInterfaceBuilder] describes it.
 *
 * Immutable.
 *
 * @property name the name macOS shows; `null` for the name of the identity of the application.
 * @property platform the operating system whose windows the windows resemble.
 * @param frame how every window looks and where it opens.
 * @param actions what the application menu does.
 * @since 1.0.0
 */
public class DesktopInterfaceConfiguration internal constructor(
    public val name: String?,
    public val platform: DesktopPlatform,
    internal val frame: FrameSettings,
    internal val actions: MenuActions,
) : Validatable {
    override fun ValidationScope.validate() {
        val text = name ?: return
        val isShown = text.isNotBlank() && text.none(Char::isISOControl)
        val isNamed = isShown && text.length <= Limits.MAX_APPLICATION_NAME_LENGTH
        if (isNamed) return
        fail(
            ::name,
            "must be one line of at most ${Limits.MAX_APPLICATION_NAME_LENGTH} characters and not blank",
            ViolationCodes.INVALID_APPLICATION_NAME,
        )
    }

    /**
     * Shows the platform.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String = "DesktopInterfaceConfiguration(platform=$platform)"
}
