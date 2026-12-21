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

package com.davils.kiro.ui.components.autocomplete

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [AutocompleteStyle] of an [Autocomplete] for a theme.
 *
 * Register your own under [AutocompleteStyleKey] in the component styles of a theme to change every autocomplete.
 *
 * @since 1.0.0
 */
public fun interface AutocompleteStyles {
    /**
     * Returns the style of an autocomplete.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an autocomplete.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): AutocompleteStyle

    /**
     * Holds the default autocomplete styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default autocomplete styles: the input group and the menu of the theme, a ghost button with a cross that
         * empties the field, named in the language of the theme, and spaces in steps of the spacing.
         *
         * @since 1.0.0
         */
        public val Default: AutocompleteStyles = AutocompleteStyles(::defaultAutocompleteStyle)
    }
}

/**
 * The key of the autocomplete styles in the component styles of a theme, named `autocomplete`.
 *
 * @since 1.0.0
 */
public val AutocompleteStyleKey: StyleKey<AutocompleteStyles> = StyleKey(
    name = "autocomplete",
) { _ -> AutocompleteStyles.Default }

/**
 * Returns the autocomplete style of the current theme.
 *
 * @return the style that the [AutocompleteStyles] registered under [AutocompleteStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun autocompleteStyle(): AutocompleteStyle = AutocompleteStyleKey.current.resolve(theme)
