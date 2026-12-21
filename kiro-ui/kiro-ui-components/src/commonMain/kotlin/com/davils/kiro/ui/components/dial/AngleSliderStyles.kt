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
 * Resolves the [AngleSliderStyle] of an [AngleSlider] for a theme.
 *
 * Register your own under [AngleSliderStyleKey] in the component styles of a theme to change every angle slider.
 *
 * @since 1.0.0
 */
public fun interface AngleSliderStyles {
    /**
     * Returns the style of an angle slider.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the dial.
     * @return the style of an angle slider.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: DialSize): AngleSliderStyle

    /**
     * Holds the default angle slider styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default angle slider styles: a hairline ring with a thumb in the accent color, zero degrees at the top,
         * no tick marks, and the angle written in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: AngleSliderStyles = AngleSliderStyles(::defaultAngleSliderStyle)
    }
}

/**
 * The key of the angle slider styles in the component styles of a theme, named `angle-slider`.
 *
 * @since 1.0.0
 */
public val AngleSliderStyleKey: StyleKey<AngleSliderStyles> = StyleKey(
    name = "angle-slider",
) { _ -> AngleSliderStyles.Default }

/**
 * Returns the angle slider style of the current theme.
 *
 * @param size the size of the dial.
 * @return the style that the [AngleSliderStyles] registered under [AngleSliderStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun angleSliderStyle(size: DialSize = DialSize.Default): AngleSliderStyle =
    AngleSliderStyleKey.current.resolve(theme, size)
