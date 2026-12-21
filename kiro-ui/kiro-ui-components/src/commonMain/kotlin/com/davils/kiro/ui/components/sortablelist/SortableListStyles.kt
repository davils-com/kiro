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

package com.davils.kiro.ui.components.sortablelist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [SortableListStyle] of a [SortableList] for a theme.
 *
 * Register your own under [SortableListStyleKey] in the component styles of a theme to change every sortable list.
 *
 * @since 1.0.0
 */
public fun interface SortableListStyles {
    /**
     * Returns the style of a sortable list.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a sortable list.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SortableListStyle

    /**
     * Holds the default sortable list styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default sortable list styles: bordered rows with a ghost button that shows a grip, a row that glides to
         * its place on the spatial spring of the theme and jumps when the motion is reduced, named and announced in the
         * language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: SortableListStyles = SortableListStyles(::defaultSortableListStyle)
    }
}

/**
 * The key of the sortable list styles in the component styles of a theme, named `sortable-list`.
 *
 * @since 1.0.0
 */
public val SortableListStyleKey: StyleKey<SortableListStyles> = StyleKey(
    name = "sortable-list",
) { _ -> SortableListStyles.Default }

/**
 * Returns the sortable list style of the current theme.
 *
 * @return the style that the [SortableListStyles] registered under [SortableListStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun sortableListStyle(): SortableListStyle = SortableListStyleKey.current.resolve(theme)
