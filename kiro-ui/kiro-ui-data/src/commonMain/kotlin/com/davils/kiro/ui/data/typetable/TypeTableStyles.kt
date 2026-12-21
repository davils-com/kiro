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

package com.davils.kiro.ui.data.typetable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.data.theme

/**
 * Resolves the [TypeTableStyle] of a [TypeTable] for a theme.
 *
 * Register your own under [TypeTableStyleKey] in the component styles of a theme to change every type table.
 *
 * @since 1.0.0
 */
public fun interface TypeTableStyles {
    /**
     * Returns the style of a type table.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the rows and of the text.
     * @return the style of a type table.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: TypeTableSize): TypeTableStyle

    /**
     * Holds the default type table styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default type table styles: a bordered table with hairlines between its rows, names and types in the
         * monospaced font, a chevron that turns when a row opens and labels in the language of the theme; the compact
         * size sets the rows lower and the text smaller.
         *
         * @since 1.0.0
         */
        public val Default: TypeTableStyles = TypeTableStyles(::defaultTypeTableStyle)
    }
}

/**
 * The key of the type table styles in the component styles of a theme, named `type-table`.
 *
 * @since 1.0.0
 */
public val TypeTableStyleKey: StyleKey<TypeTableStyles> = StyleKey(name = "type-table") { _ -> TypeTableStyles.Default }

/**
 * Returns the type table style of the current theme.
 *
 * @param size the size of the rows and of the text.
 * @return the style that the [TypeTableStyles] registered under [TypeTableStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun typeTableStyle(size: TypeTableSize): TypeTableStyle = TypeTableStyleKey.current.resolve(theme, size)
