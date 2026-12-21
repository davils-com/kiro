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

package com.davils.kiro.ui.components.listbox

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ListboxStyle] of a [Listbox] for a theme.
 *
 * Register your own under [ListboxStyleKey] in the component styles of a theme to change every listbox.
 *
 * @since 1.0.0
 */
public fun interface ListboxStyles {
    /**
     * Returns the style of a listbox.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the options.
     * @return the style of a listbox.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: ListboxSize): ListboxStyle

    /**
     * Holds the default listbox styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default listbox styles: a bordered surface whose options take their lengths from the control sizes of the
         * theme, a soft fill and a check on a chosen option, and an empty text in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ListboxStyles = ListboxStyles(::defaultListboxStyle)
    }
}

/**
 * The key of the listbox styles in the component styles of a theme, named `listbox`.
 *
 * @since 1.0.0
 */
public val ListboxStyleKey: StyleKey<ListboxStyles> = StyleKey(name = "listbox") { _ -> ListboxStyles.Default }

/**
 * Returns the listbox style of the current theme.
 *
 * @param size the size of the options.
 * @return the style that the [ListboxStyles] registered under [ListboxStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun listboxStyle(size: ListboxSize = ListboxSize.Default): ListboxStyle =
    ListboxStyleKey.current.resolve(theme, size)
