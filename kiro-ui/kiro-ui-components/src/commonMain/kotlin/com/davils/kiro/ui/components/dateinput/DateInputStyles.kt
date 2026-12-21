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

package com.davils.kiro.ui.components.dateinput

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [DateInputStyle] of a [DateInput] for a theme.
 *
 * Register your own under [DateInputStyleKey] in the component styles of a theme to change every date input.
 *
 * @since 1.0.0
 */
public fun interface DateInputStyles {
    /**
     * Returns the style of a date input.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a date input.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): DateInputStyle

    /**
     * Holds the default date input styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default date input styles: a bordered field in the medium control size of the theme with the colors of an
         * input, numbers of equal width, the accent behind the part that has the focus, and names and placeholders in
         * the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: DateInputStyles = DateInputStyles(::defaultDateInputStyle)
    }
}

/**
 * The key of the date input styles in the component styles of a theme, named `date-input`.
 *
 * @since 1.0.0
 */
public val DateInputStyleKey: StyleKey<DateInputStyles> = StyleKey(name = "date-input") { _ -> DateInputStyles.Default }

/**
 * Returns the date input style of the current theme.
 *
 * @return the style that the [DateInputStyles] registered under [DateInputStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun dateInputStyle(): DateInputStyle = DateInputStyleKey.current.resolve(theme)
