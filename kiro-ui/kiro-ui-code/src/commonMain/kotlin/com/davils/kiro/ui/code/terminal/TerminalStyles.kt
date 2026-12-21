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

package com.davils.kiro.ui.code.terminal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [TerminalStyle] of a [Terminal] for a theme.
 *
 * Register your own under [TerminalStyleKey] in the component styles of a theme to change every terminal.
 *
 * @since 1.0.0
 */
public fun interface TerminalStyles {
    /**
     * Returns the style of a terminal.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a terminal.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TerminalStyle

    /**
     * Holds the default terminal styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default terminal styles: a sunken surface with a hairline border, the output in the monospaced font, ANSI
         * colors from the content, accent and status colors of the theme and texts in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: TerminalStyles = TerminalStyles(::defaultTerminalStyle)
    }
}

/**
 * The key of the terminal styles in the component styles of a theme, named `terminal`.
 *
 * @since 1.0.0
 */
public val TerminalStyleKey: StyleKey<TerminalStyles> = StyleKey(name = "terminal") { _ -> TerminalStyles.Default }

/**
 * Returns the terminal style of the current theme.
 *
 * @return the style that the [TerminalStyles] registered under [TerminalStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun terminalStyle(): TerminalStyle = TerminalStyleKey.current.resolve(theme)
