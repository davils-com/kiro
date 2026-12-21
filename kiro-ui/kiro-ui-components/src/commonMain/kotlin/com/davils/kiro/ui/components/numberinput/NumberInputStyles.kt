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

package com.davils.kiro.ui.components.numberinput

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [NumberInputStyle] of a [NumberInput] for a theme.
 *
 * Register your own under [NumberInputStyleKey] in the component styles of a theme to change every number input.
 *
 * @since 1.0.0
 */
public fun interface NumberInputStyles {
    /**
     * Returns the style of a number input.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a number input.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): NumberInputStyle

    /**
     * Holds the default number input styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default number input styles: the input group of the theme with ghost buttons for minus and plus, named in
         * the language of the theme, and numbers written with its decimal separator.
         *
         * @since 1.0.0
         */
        public val Default: NumberInputStyles = NumberInputStyles(::defaultNumberInputStyle)
    }
}

/**
 * The key of the number input styles in the component styles of a theme, named `number-input`.
 *
 * @since 1.0.0
 */
public val NumberInputStyleKey: StyleKey<NumberInputStyles> = StyleKey(
    name = "number-input",
) { _ -> NumberInputStyles.Default }

/**
 * Returns the number input style of the current theme.
 *
 * @return the style that the [NumberInputStyles] registered under [NumberInputStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun numberInputStyle(): NumberInputStyle = NumberInputStyleKey.current.resolve(theme)
