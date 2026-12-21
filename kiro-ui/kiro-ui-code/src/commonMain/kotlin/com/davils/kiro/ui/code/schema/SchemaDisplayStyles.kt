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

package com.davils.kiro.ui.code.schema

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [SchemaDisplayStyle] of a [SchemaDisplay] for a theme.
 *
 * Register your own under [SchemaDisplayStyleKey] in the component styles of a theme to change every schema display.
 *
 * @since 1.0.0
 */
public fun interface SchemaDisplayStyles {
    /**
     * Returns the style of a schema display.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a schema display.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SchemaDisplayStyle

    /**
     * Holds the default schema display styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default schema display styles: a raised card with a hairline border, the method in a badge of its tone,
         * the path in the monospaced font with its path parameters in the accent color, required fields marked in the
         * critical color and texts in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: SchemaDisplayStyles = SchemaDisplayStyles(::defaultSchemaDisplayStyle)
    }
}

/**
 * The key of the schema display styles in the component styles of a theme, named `schema-display`.
 *
 * @since 1.0.0
 */
public val SchemaDisplayStyleKey: StyleKey<SchemaDisplayStyles> = StyleKey(
    name = "schema-display",
) { _ -> SchemaDisplayStyles.Default }

/**
 * Returns the schema display style of the current theme.
 *
 * @return the style that the [SchemaDisplayStyles] registered under [SchemaDisplayStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun schemaDisplayStyle(): SchemaDisplayStyle = SchemaDisplayStyleKey.current.resolve(theme)
