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

package com.davils.kiro.ui.components.menudock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [MenuDockStyle] of a [MenuDock] for a theme.
 *
 * Register your own under [MenuDockStyleKey] in the component styles of a theme to change every menu dock.
 *
 * @since 1.0.0
 */
public fun interface MenuDockStyles {
    /**
     * Returns the style of a menu dock.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the dock.
     * @return the style of a menu dock.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: MenuDockSize): MenuDockStyle

    /**
     * Holds the default menu dock styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default menu dock styles: a rounded flat bar with a fine border, heights, paddings and icons from the
         * control sizes of the theme and a line in the accent color that slides to the chosen item.
         *
         * @since 1.0.0
         */
        public val Default: MenuDockStyles = MenuDockStyles(::defaultMenuDockStyle)
    }
}

/**
 * The key of the menu dock styles in the component styles of a theme, named `menu-dock`.
 *
 * @since 1.0.0
 */
public val MenuDockStyleKey: StyleKey<MenuDockStyles> = StyleKey(name = "menu-dock") { _ -> MenuDockStyles.Default }

/**
 * Returns the menu dock style of the current theme.
 *
 * @param size the size of the dock.
 * @return the style that the [MenuDockStyles] registered under [MenuDockStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun menuDockStyle(size: MenuDockSize = MenuDockSize.Default): MenuDockStyle =
    MenuDockStyleKey.current.resolve(theme, size)
