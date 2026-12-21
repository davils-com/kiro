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

package com.davils.kiro.ui.components.tableofcontents

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [TableOfContentsStyle] of a [TableOfContents] for a theme.
 *
 * Register your own under [TableOfContentsStyleKey] in the component styles of a theme to change every table of
 * contents.
 *
 * @since 1.0.0
 */
public fun interface TableOfContentsStyles {
    /**
     * Returns the style of a table of contents.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a table of contents.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TableOfContentsStyle

    /**
     * Holds the default table of contents styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default table of contents styles: quiet entries in the small text size, a fine line along their start
         * edge and an indicator in the accent color that slides to the entry of the section in view.
         *
         * @since 1.0.0
         */
        public val Default: TableOfContentsStyles = TableOfContentsStyles(::defaultTableOfContentsStyle)
    }
}

/**
 * The key of the table of contents styles in the component styles of a theme, named `table-of-contents`.
 *
 * @since 1.0.0
 */
public val TableOfContentsStyleKey: StyleKey<TableOfContentsStyles> = StyleKey(
    name = "table-of-contents",
) { _ -> TableOfContentsStyles.Default }

/**
 * Returns the table of contents style of the current theme.
 *
 * @return the style that the [TableOfContentsStyles] registered under [TableOfContentsStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun tableOfContentsStyle(): TableOfContentsStyle = TableOfContentsStyleKey.current.resolve(theme)
