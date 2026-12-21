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

package com.davils.kiro.ui.components.dial

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [CircularSliderStyle] of a [CircularSlider] for a theme.
 *
 * Register your own under [CircularSliderStyleKey] in the component styles of a theme to change every circular slider.
 *
 * @since 1.0.0
 */
public fun interface CircularSliderStyles {
    /**
     * Returns the style of a circular slider.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the dial.
     * @return the style of a circular slider.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: DialSize): CircularSliderStyle

    /**
     * Holds the default circular slider styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default circular slider styles: a soft track that leaves a gap at the bottom, the arc in the accent
         * color, a thumb in the knob color, and the value written in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: CircularSliderStyles = CircularSliderStyles(::defaultCircularSliderStyle)
    }
}

/**
 * The key of the circular slider styles in the component styles of a theme, named `circular-slider`.
 *
 * @since 1.0.0
 */
public val CircularSliderStyleKey: StyleKey<CircularSliderStyles> = StyleKey(
    name = "circular-slider",
) { _ -> CircularSliderStyles.Default }

/**
 * Returns the circular slider style of the current theme.
 *
 * @param size the size of the dial.
 * @return the style that the [CircularSliderStyles] registered under [CircularSliderStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun circularSliderStyle(size: DialSize = DialSize.Default): CircularSliderStyle =
    CircularSliderStyleKey.current.resolve(theme, size)
