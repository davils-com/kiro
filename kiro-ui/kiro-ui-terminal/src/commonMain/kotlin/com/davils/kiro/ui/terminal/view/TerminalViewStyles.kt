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

package com.davils.kiro.ui.terminal.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davils.kiro.ui.components.scrollarea.ScrollAreaStyles
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.TerminalColors
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.terminal.theme

/**
 * Chooses the look of a [TerminalView] from the tokens of the theme.
 *
 * @since 1.0.0
 */
public fun interface TerminalViewStyles {
    /**
     * Returns the style of a terminal.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a terminal.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TerminalViewStyle

    /**
     * Holds the default styles of a terminal.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a terminal: the colors the theme has for one, or those that match its other roles.
         *
         * @since 1.0.0
         */
        public val Default: TerminalViewStyles = TerminalViewStyles(::defaultTerminalViewStyle)
    }
}

/**
 * The key under which a theme holds the [TerminalViewStyles].
 *
 * @since 1.0.0
 */
public val TerminalViewStyleKey: StyleKey<TerminalViewStyles> =
    StyleKey(name = "terminalView") { _ -> TerminalViewStyles.Default }

/**
 * Returns the style that the current theme gives a [TerminalView].
 *
 * @return the style of a terminal.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun terminalViewStyle(): TerminalViewStyle = TerminalViewStyleKey.current.resolve(theme)

private fun defaultTerminalViewStyle(theme: Theme): TerminalViewStyle {
    val colors = theme.colors
    val terminal = TerminalColors.of(colors)
    return TerminalViewStyle(
        colors = terminal,
        match = TerminalMarkColors(background = colors.status.warning.soft, foreground = colors.status.warning.content),
        currentMatch = TerminalMarkColors(
            background = colors.status.warning.solid,
            foreground = colors.status.warning.onSolid,
        ),
        badges = TerminalBadgeColors(
            open = colors.content.faint,
            success = colors.status.success.solid,
            failure = colors.status.critical.solid,
            bookmark = colors.status.info.solid,
        ),
        text = TextStyle(fontFamily = theme.typography.families.mono, fontSize = 13.sp),
        lineHeight = 1.15f,
        hasLigatures = true,
        cursorWidth = 2.dp,
        padding = 8.dp,
        scroll = ScrollAreaStyles.Default.resolve(theme),
    )
}
