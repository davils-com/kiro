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

package com.davils.kiro.ui.components.skipnav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [SkipNavStyle] of a [SkipNav] for a theme.
 *
 * Register your own under [SkipNavStyleKey] in the component styles of a theme to change every skip link.
 *
 * @since 1.0.0
 */
public fun interface SkipNavStyles {
    /**
     * Returns the style of a skip link.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a skip link.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SkipNavStyle

    /**
     * Holds the default skip link styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default skip link styles: a control of the default size in the accent color, named in the language of the
         * theme.
         *
         * @since 1.0.0
         */
        public val Default: SkipNavStyles = SkipNavStyles(::defaultSkipNavStyle)
    }
}

/**
 * The key of the skip link styles in the component styles of a theme, named `skip-nav`.
 *
 * @since 1.0.0
 */
public val SkipNavStyleKey: StyleKey<SkipNavStyles> = StyleKey(name = "skip-nav") { _ -> SkipNavStyles.Default }

/**
 * Returns the skip link style of the current theme.
 *
 * @return the style that the [SkipNavStyles] registered under [SkipNavStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun skipNavStyle(): SkipNavStyle = SkipNavStyleKey.current.resolve(theme)
