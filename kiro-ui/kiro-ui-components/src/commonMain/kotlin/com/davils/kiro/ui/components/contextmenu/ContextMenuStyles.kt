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

package com.davils.kiro.ui.components.contextmenu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.menu.MenuStyleKey
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ContextMenuStyle] of a [ContextMenu] for a theme.
 *
 * Register an implementation under [ContextMenuStyleKey] in the components of a theme to change every context menu.
 *
 * @since 1.0.0
 */
public fun interface ContextMenuStyles {
    /**
     * Returns the style of a context menu.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of the context menu.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ContextMenuStyle

    /**
     * Holds the default styles of a context menu.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a context menu, which follow the menu style of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ContextMenuStyles = ContextMenuStyles(::defaultContextMenuStyle)
    }
}

/**
 * Returns the style of a [ContextMenu], as the [ContextMenuStyles] of the current theme resolve it.
 *
 * @return the style of the context menu.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun contextMenuStyle(): ContextMenuStyle = ContextMenuStyleKey.current.resolve(theme)

internal fun defaultContextMenuStyle(theme: Theme): ContextMenuStyle {
    val menus = theme.components.resolve(key = MenuStyleKey, theme = theme)
    val menu = menus.resolve(theme)
    return ContextMenuStyle(menu = menu, minWidth = maxOf(a = menu.minWidth, b = theme.spacing(steps = 36f)))
}

/**
 * The key of the [ContextMenuStyles] of a [ContextMenu] in the components of a theme; its default is
 * [ContextMenuStyles.Default].
 *
 * @since 1.0.0
 */
public val ContextMenuStyleKey: StyleKey<ContextMenuStyles> = StyleKey(name = "context-menu") { _ ->
    ContextMenuStyles.Default
}
