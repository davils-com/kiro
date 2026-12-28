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

package com.davils.kiro.application.addon.navigation.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.menubar.MenubarStyleKey
import com.davils.kiro.ui.components.menubar.MenubarVariant
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [MenuBarStyle] of a [MenuBar] for a theme.
 *
 * Register your own under [MenuBarStyleKey] in the component styles of a theme to change every one of them.
 *
 * @since 1.0.0
 */
public fun interface MenuBarStyles {
    /**
     * Returns the style for [theme].
     *
     * @param theme the theme whose tokens the style follows.
     * @param variant the variant of the menubar, which decides whether a border surrounds it.
     * @return the style.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, variant: MenubarVariant): MenuBarStyle

    /**
     * Holds the default styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles: the menubar style of the theme in the given variant.
         *
         * @since 1.0.0
         */
        public val Default: MenuBarStyles = MenuBarStyles(::defaultMenuBarStyle)
    }
}

/**
 * Returns the style of the current theme.
 *
 * @param variant the variant of the menubar, which decides whether a border surrounds it.
 * @return the style that the [MenuBarStyles] registered under [MenuBarStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun menuBarStyle(variant: MenubarVariant = MenubarVariant.Default): MenuBarStyle =
    MenuBarStyleKey.current.resolve(Theme.current, variant)

internal fun defaultMenuBarStyle(theme: Theme, variant: MenubarVariant): MenuBarStyle {
    val menubars = theme.components.resolve(key = MenubarStyleKey, theme = theme)
    return MenuBarStyle(menubar = menubars.resolve(theme, variant))
}

/**
 * The key of the styles in the component styles of a theme, named `menu-bar`.
 *
 * @since 1.0.0
 */
public val MenuBarStyleKey: StyleKey<MenuBarStyles> = StyleKey(
    name = "menu-bar",
) { _ -> MenuBarStyles.Default }
