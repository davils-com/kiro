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

package com.davils.kiro.application.addon.desktop.tray

import androidx.compose.runtime.Composable
import com.davils.kiro.application.addon.desktop.ViolationCodes
import com.davils.kiro.application.addon.desktop.internal.line
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.ui.window.tray.TrayIcon
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

/**
 * The validated description of a tray, as [TrayBuilder] describes it.
 *
 * Immutable.
 *
 * @property tooltip the text shown while the pointer rests on the icon, or `null` for the name of the application.
 * @param icon returns the images of the icon.
 * @param menu declares the entries of the menu.
 * @param action runs when the user activates the icon.
 * @param unsupported runs on a desktop without a tray.
 * @since 1.0.0
 */
public class TrayConfiguration internal constructor(
    public val tooltip: String?,
    internal val icon: (@Composable () -> TrayIcon)?,
    internal val menu: TrayMenuScope.() -> Unit,
    internal val action: DesktopSession.() -> Unit,
    internal val unsupported: DesktopSession.() -> Unit,
) : Validatable {
    override fun ValidationScope.validate() {
        line(::tooltip, tooltip)
        if (icon == null) fail(::icon, "must be set", ViolationCodes.MISSING_ICON)
    }

    /**
     * Shows whether the tray has a tooltip of its own.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TrayConfiguration(hasTooltip=${tooltip != null})"
}
