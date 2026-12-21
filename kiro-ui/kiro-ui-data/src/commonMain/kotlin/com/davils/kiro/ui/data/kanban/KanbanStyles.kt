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

package com.davils.kiro.ui.data.kanban

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.data.theme

/**
 * Resolves the [KanbanStyle] of a [Kanban] for a theme.
 *
 * Register your own under [KanbanStyleKey] in the component styles of a theme to change every kanban board.
 *
 * @since 1.0.0
 */
public fun interface KanbanStyles {
    /**
     * Returns the style of a kanban board.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a kanban board.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): KanbanStyle

    /**
     * Holds the default kanban board styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default kanban styles: sunken columns with a hairline, raised cards with a border that darkens under the
         * pointer, an accent border on a card that moves, an accent line where it will land and texts in the language
         * of the theme.
         *
         * @since 1.0.0
         */
        public val Default: KanbanStyles = KanbanStyles(::defaultKanbanStyle)
    }
}

/**
 * The key of the kanban board styles in the component styles of a theme, named `kanban`.
 *
 * @since 1.0.0
 */
public val KanbanStyleKey: StyleKey<KanbanStyles> = StyleKey(name = "kanban") { _ -> KanbanStyles.Default }

/**
 * Returns the kanban board style of the current theme.
 *
 * @return the style that the [KanbanStyles] registered under [KanbanStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun kanbanStyle(): KanbanStyle = KanbanStyleKey.current.resolve(theme)
