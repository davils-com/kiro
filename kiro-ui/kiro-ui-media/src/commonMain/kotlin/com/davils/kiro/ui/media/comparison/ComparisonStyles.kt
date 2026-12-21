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

package com.davils.kiro.ui.media.comparison

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.media.theme

/**
 * Resolves the [ComparisonStyle] of a [Comparison] for a theme.
 *
 * Register your own under [ComparisonStyleKey] in the component styles of a theme to change every comparison.
 *
 * @since 1.0.0
 */
public fun interface ComparisonStyles {
    /**
     * Returns the style of a comparison.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a comparison.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ComparisonStyle

    /**
     * Holds the default comparison styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default comparison styles: a hairline border, a thick line in the color of the canvas and a round handle
         * in the color of a knob that takes the accent while it is active, with lengths from the sizes of controls.
         *
         * @since 1.0.0
         */
        public val Default: ComparisonStyles = ComparisonStyles(::defaultComparisonStyle)
    }
}

/**
 * The key of the comparison styles in the component styles of a theme, named `comparison`.
 *
 * @since 1.0.0
 */
public val ComparisonStyleKey: StyleKey<ComparisonStyles> = StyleKey(
    name = "comparison",
) { _ -> ComparisonStyles.Default }

/**
 * Returns the comparison style of the current theme.
 *
 * @return the style that the [ComparisonStyles] registered under [ComparisonStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun comparisonStyle(): ComparisonStyle = ComparisonStyleKey.current.resolve(theme)
