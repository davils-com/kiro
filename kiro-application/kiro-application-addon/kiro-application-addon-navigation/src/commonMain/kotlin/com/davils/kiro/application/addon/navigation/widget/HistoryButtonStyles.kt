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

package com.davils.kiro.application.addon.navigation.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.icons.lucide.ArrowLeft
import com.davils.kiro.ui.icons.lucide.ArrowRight
import com.davils.kiro.ui.icons.lucide.Lucide

/**
 * Resolves the [HistoryButtonStyle] of a [BackButton] and a [ForwardButton] for a theme.
 *
 * Register your own under [HistoryButtonStyleKey] in the component styles of a theme to change every one of them.
 *
 * @since 1.0.0
 */
public fun interface HistoryButtonStyles {
    /**
     * Returns the style for [theme].
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): HistoryButtonStyle

    /**
     * Holds the default styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles: a ghost icon button of the theme with arrows.
         *
         * @since 1.0.0
         */
        public val Default: HistoryButtonStyles = HistoryButtonStyles(::defaultHistoryButtonStyle)
    }
}

/**
 * Returns the style of the current theme.
 *
 * @return the style that the [HistoryButtonStyles] registered under [HistoryButtonStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun historyButtonStyle(): HistoryButtonStyle = HistoryButtonStyleKey.current.resolve(Theme.current)

internal fun defaultHistoryButtonStyle(theme: Theme): HistoryButtonStyle {
    val buttons = theme.components.resolve(key = ButtonStyleKey, theme = theme)
    return HistoryButtonStyle(
        button = buttons.resolve(theme = theme, variant = ButtonVariant.Ghost, size = ButtonSize.Icon),
        backIcon = Lucide.ArrowLeft,
        forwardIcon = Lucide.ArrowRight,
    )
}

/**
 * The key of the styles in the component styles of a theme, named `history-button`.
 *
 * @since 1.0.0
 */
public val HistoryButtonStyleKey: StyleKey<HistoryButtonStyles> = StyleKey(
    name = "history-button",
) { _ -> HistoryButtonStyles.Default }
