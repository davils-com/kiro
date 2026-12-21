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

package com.davils.kiro.ui.data.keyboardtable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.data.theme

/**
 * Resolves the [KeyboardTableStyle] of a [KeyboardTable] for a theme.
 *
 * Register your own under [KeyboardTableStyleKey] in the component styles of a theme to change every keyboard table.
 *
 * @since 1.0.0
 */
public fun interface KeyboardTableStyles {
    /**
     * Returns the style of a keyboard table.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the rows, the text and the key caps.
     * @return the style of a keyboard table.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: KeyboardTableSize): KeyboardTableStyle

    /**
     * Holds the default keyboard table styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default keyboard table styles: key caps of the theme in a first column, what they do in a second,
         * hairlines between the rows and headings in the language of the theme; the compact size sets the rows closer
         * and the text smaller.
         *
         * @since 1.0.0
         */
        public val Default: KeyboardTableStyles = KeyboardTableStyles(::defaultKeyboardTableStyle)
    }
}

/**
 * The key of the keyboard table styles in the component styles of a theme, named `keyboard-table`.
 *
 * @since 1.0.0
 */
public val KeyboardTableStyleKey: StyleKey<KeyboardTableStyles> = StyleKey(
    name = "keyboard-table",
) { _ -> KeyboardTableStyles.Default }

/**
 * Returns the keyboard table style of the current theme.
 *
 * @param size the size of the rows, the text and the key caps.
 * @return the style that the [KeyboardTableStyles] registered under [KeyboardTableStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun keyboardTableStyle(size: KeyboardTableSize): KeyboardTableStyle =
    KeyboardTableStyleKey.current.resolve(theme, size)
