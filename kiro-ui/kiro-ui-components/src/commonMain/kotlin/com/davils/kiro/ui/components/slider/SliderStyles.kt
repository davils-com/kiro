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

package com.davils.kiro.ui.components.slider

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.ringColor
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Derives the style of a [Slider] and a [RangeSlider] from the tokens of a theme.
 *
 * Register an implementation under [SliderStyleKey] in the components of a theme to change how every slider looks.
 *
 * @since 1.0.0
 */
public fun interface SliderStyles {
    /**
     * Returns the style of a slider for a theme.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of the slider.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SliderStyle

    /**
     * Holds the default [SliderStyles].
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default style of a slider, with the range in the primary color and a ring in the ring color of the
         * theme.
         *
         * @since 1.0.0
         */
        public val Default: SliderStyles = SliderStyles(::defaultSliderStyle)
    }
}

/**
 * The key of the styles of a [Slider] and a [RangeSlider] in the components of a theme, with [SliderStyles.Default]
 * as its default.
 *
 * @since 1.0.0
 */
public val SliderStyleKey: StyleKey<SliderStyles> = StyleKey(name = "slider") { _ -> SliderStyles.Default }

/**
 * Returns the style of a [Slider] or a [RangeSlider] in the current theme, with the overrides of its components.
 *
 * @return the style of the slider.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun sliderStyle(): SliderStyle = SliderStyleKey.current.resolve(theme)

internal fun defaultSliderStyle(theme: Theme): SliderStyle = SliderStyle(
    trackThickness = theme.spacing(steps = 1f),
    trackColor = theme.colors.fill.soft,
    rangeColor = theme.colors.accent.solid,
    thumbSize = theme.spacing(steps = 3f),
    thumbColor = Color.White,
    thumbBorder = Border(width = theme.borders.thin, color = theme.colors.stroke.focus),
    ring = Border(width = theme.focusRing.width, color = theme.ringColor()),
    minLength = theme.spacing(steps = 40f),
    disabledAlpha = theme.disabledAlpha,
    colorAnimation = theme.colorTransition(),
)
