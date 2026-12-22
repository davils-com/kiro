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

package com.davils.kiro.application.addon.navigation.outlet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.application.addon.navigation.texts.NavigationTexts
import com.davils.kiro.ui.components.alertdialog.AlertDialogSize
import com.davils.kiro.ui.components.alertdialog.AlertDialogStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [LeaveDialogStyle] of a [LeaveDialog] for a theme.
 *
 * Register your own under [LeaveDialogStyleKey] in the component styles of a theme to change every leave dialog.
 *
 * @since 1.0.0
 */
public fun interface LeaveDialogStyles {
    /**
     * Returns the style of a leave dialog.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a leave dialog.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): LeaveDialogStyle

    /**
     * Holds the default leave dialog styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default leave dialog styles: the alert dialog style of the theme, a destructive button named Leave and an
         * outlined one named Stay.
         *
         * @since 1.0.0
         */
        public val Default: LeaveDialogStyles = LeaveDialogStyles(::defaultLeaveDialogStyle)
    }
}

/**
 * Returns the leave dialog style of the current theme.
 *
 * @return the style that the [LeaveDialogStyles] registered under [LeaveDialogStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun leaveDialogStyle(): LeaveDialogStyle = LeaveDialogStyleKey.current.resolve(Theme.current)

internal fun defaultLeaveDialogStyle(theme: Theme): LeaveDialogStyle {
    val dialogs = theme.components.resolve(key = AlertDialogStyleKey, theme = theme)
    return LeaveDialogStyle(
        dialog = dialogs.resolve(theme = theme, size = AlertDialogSize.Default),
        size = AlertDialogSize.Default,
        leaveVariant = ButtonVariant.Destructive,
        stayVariant = ButtonVariant.Outline,
        leaveLabel = NavigationTexts.leave.confirm.text(theme.formats),
        stayLabel = NavigationTexts.leave.stay.text(theme.formats),
    )
}

/**
 * The key of the leave dialog styles in the component styles of a theme, named `leave-dialog`.
 *
 * @since 1.0.0
 */
public val LeaveDialogStyleKey: StyleKey<LeaveDialogStyles> = StyleKey(
    name = "leave-dialog",
) { _ -> LeaveDialogStyles.Default }
