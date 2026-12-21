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

package com.davils.kiro.ui.components.colorpicker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ColorPickerStyle] of a [ColorPicker] for a theme.
 *
 * Register your own under [ColorPickerStyleKey] in the component styles of a theme to change every color picker.
 *
 * @since 1.0.0
 */
public fun interface ColorPickerStyles {
    /**
     * Returns the style of a color picker.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a color picker.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ColorPickerStyle

    /**
     * Holds the default color picker styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default color picker styles: flat chrome with hairline borders around the color ramps, thumbs ringed in
         * the knob color, a checker pattern from the surface and fill colors, the input of the theme, and every part
         * named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ColorPickerStyles = ColorPickerStyles(::defaultColorPickerStyle)
    }
}

/**
 * The key of the color picker styles in the component styles of a theme, named `color-picker`.
 *
 * @since 1.0.0
 */
public val ColorPickerStyleKey: StyleKey<ColorPickerStyles> = StyleKey(
    name = "color-picker",
) { _ -> ColorPickerStyles.Default }

/**
 * Returns the color picker style of the current theme.
 *
 * @return the style that the [ColorPickerStyles] registered under [ColorPickerStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun colorPickerStyle(): ColorPickerStyle = ColorPickerStyleKey.current.resolve(theme)
