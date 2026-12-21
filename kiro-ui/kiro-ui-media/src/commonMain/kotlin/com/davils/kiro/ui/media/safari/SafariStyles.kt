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

package com.davils.kiro.ui.media.safari

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.media.theme

/**
 * Resolves the [SafariStyle] of a [Safari] for a theme.
 *
 * Register your own under [SafariStyleKey] in the component styles of a theme to change every browser frame.
 *
 * @since 1.0.0
 */
public fun interface SafariStyles {
    /**
     * Returns the style of a browser frame.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a browser frame.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SafariStyle

    /**
     * Holds the default browser frame styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default browser frame styles: a window with a hairline border, a sunken toolbar with neutral window
         * buttons and a centered address bar, with lengths in steps of the spacing.
         *
         * @since 1.0.0
         */
        public val Default: SafariStyles = SafariStyles(::defaultSafariStyle)
    }
}

/**
 * The key of the browser frame styles in the component styles of a theme, named `safari`.
 *
 * @since 1.0.0
 */
public val SafariStyleKey: StyleKey<SafariStyles> = StyleKey(name = "safari") { _ -> SafariStyles.Default }

/**
 * Returns the browser frame style of the current theme.
 *
 * @return the style that the [SafariStyles] registered under [SafariStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun safariStyle(): SafariStyle = SafariStyleKey.current.resolve(theme)
