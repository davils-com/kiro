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

package com.davils.kiro.ui.components.floating

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [FloatingStyle] of a [Floating] for a theme.
 *
 * Register your own under [FloatingStyleKey] in the component styles of a theme to change every floating element.
 *
 * @since 1.0.0
 */
public fun interface FloatingStyles {
    /**
     * Returns the style of a floating element.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a floating element.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): FloatingStyle

    /**
     * Holds the default floating element styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default floating styles: the pinned element lies half outside of the content, without an offset.
         *
         * @since 1.0.0
         */
        public val Default: FloatingStyles = FloatingStyles(::defaultFloatingStyle)
    }
}

/**
 * The key of the floating element styles in the component styles of a theme, named `floating`.
 *
 * @since 1.0.0
 */
public val FloatingStyleKey: StyleKey<FloatingStyles> = StyleKey(name = "floating") { _ -> FloatingStyles.Default }

/**
 * Returns the floating element style of the current theme.
 *
 * @return the style that the [FloatingStyles] registered under [FloatingStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun floatingStyle(): FloatingStyle = FloatingStyleKey.current.resolve(theme)
