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

package com.davils.kiro.application.addon.navigation.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ShellStyle] of a ready shell for a theme.
 *
 * Register your own under [ShellStyleKey] in the component styles of a theme to change every one of them.
 *
 * @since 1.0.0
 */
public fun interface ShellStyles {
    /**
     * Returns the style for [theme].
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ShellStyle

    /**
     * Holds the default styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles: the background of the theme, two steps of spacing in the toolbar and a thin border line.
         *
         * @since 1.0.0
         */
        public val Default: ShellStyles = ShellStyles(::defaultShellStyle)
    }
}

/**
 * Returns the style of the current theme.
 *
 * @return the style that the [ShellStyles] registered under [ShellStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun shellStyle(): ShellStyle = ShellStyleKey.current.resolve(Theme.current)

internal fun defaultShellStyle(theme: Theme): ShellStyle = ShellStyle(
    background = theme.colors.surface.canvas,
    toolbarPadding = theme.spacing(2f),
    toolbarGap = theme.spacing(1f),
    divider = Border(width = theme.borders.thin, color = theme.colors.stroke.default),
)

/**
 * The key of the styles in the component styles of a theme, named `shell`.
 *
 * @since 1.0.0
 */
public val ShellStyleKey: StyleKey<ShellStyles> = StyleKey(
    name = "shell",
) { _ -> ShellStyles.Default }
