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

package com.davils.kiro.ui.components.alertdialog

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.dialog.DialogStyleKey
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

private val widths: Map<AlertDialogSize, (Theme) -> Dp> = mapOf(
    AlertDialogSize.Default to { theme -> theme.spacing(steps = 96f) },
    AlertDialogSize.Sm to { theme -> theme.spacing(steps = 80f) },
)

/**
 * Resolves the [AlertDialogStyle] of an [AlertDialog] for a theme.
 *
 * Register an implementation under [AlertDialogStyleKey] in the components of a theme to change every alert dialog.
 *
 * @since 1.0.0
 */
public fun interface AlertDialogStyles {
    /**
     * Returns the style of an alert dialog.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the alert dialog, which limits its width.
     * @return the style of the alert dialog.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: AlertDialogSize): AlertDialogStyle

    /**
     * Holds the default styles of an alert dialog.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of an alert dialog, which follow the dialog style of the theme.
         *
         * @since 1.0.0
         */
        public val Default: AlertDialogStyles = AlertDialogStyles(::defaultAlertDialogStyle)
    }
}

/**
 * Returns the style of an [AlertDialog], as the [AlertDialogStyles] of the current theme resolve it.
 *
 * @param size the size of the alert dialog.
 * @return the style of the alert dialog.
 * @throws IllegalArgumentException if [size] is one the styles of the theme do not know.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun alertDialogStyle(size: AlertDialogSize = AlertDialogSize.Default): AlertDialogStyle =
    AlertDialogStyleKey.current.resolve(theme = theme, size = size)

@Composable
@ReadOnlyComposable
internal fun partStyle(): AlertDialogStyle = LocalAlertDialog.current?.style ?: alertDialogStyle()

internal fun defaultAlertDialogStyle(theme: Theme, size: AlertDialogSize): AlertDialogStyle {
    val width = requireNotNull(widths[size]) { "No default width for the alert dialog size $size." }
    val dialogs = theme.components.resolve(key = DialogStyleKey, theme = theme)
    val dialog = dialogs.resolve(theme)
    return AlertDialogStyle(
        dialog = dialog.copy(maxWidth = width(theme)),
        textGap = theme.spacing(steps = 1.5f),
        mediaGap = theme.spacing(steps = 4f),
        mediaSize = theme.spacing(steps = 10f),
        mediaShape = RoundedCornerShape(theme.radii.md),
        mediaContainer = theme.colors.fill.soft,
        mediaIconSize = theme.spacing(steps = 6f),
    )
}

/**
 * The key of the [AlertDialogStyles] of an [AlertDialog] in the components of a theme; its default is
 * [AlertDialogStyles.Default].
 *
 * @since 1.0.0
 */
public val AlertDialogStyleKey: StyleKey<AlertDialogStyles> = StyleKey(name = "alert-dialog") { _ ->
    AlertDialogStyles.Default
}
