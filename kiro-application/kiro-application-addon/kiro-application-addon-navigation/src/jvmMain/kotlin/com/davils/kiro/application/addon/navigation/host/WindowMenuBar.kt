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

package com.davils.kiro.application.addon.navigation.host

import androidx.compose.runtime.Composable
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.application.addon.navigation.widget.MenuBarStyle
import com.davils.kiro.application.addon.navigation.widget.menuBarStyle
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.ui.components.menubar.MenubarCollapse
import com.davils.kiro.ui.components.menubar.MenubarOptions
import com.davils.kiro.ui.components.menubar.MenubarVariant

/**
 * The menu bar of the windows of an application.
 *
 * On macOS it goes to the menu bar of the system and is there for every window. Elsewhere it is drawn in the title bar
 * of the windows [isShown] names, in the menu slot, and becomes one button where it does not fit. The shortcuts of its
 * menu work in every window, also where it is not drawn.
 *
 * A kind of window that names the menus it shows names [key] too; otherwise the bar is missing in its windows.
 *
 * @property key the key of the menu whose groups are the menus of the bar.
 * @property isShown whether the bar is drawn in the title bar of a window; not asked on macOS.
 * @property options how the bar behaves where it is drawn; [Options] by default.
 * @property icons turns the icon keys of the entries into graphics.
 * @property style returns the look of the bar where it is drawn; it reads the theme of the application.
 * @since 1.0.0
 */
public class WindowMenuBar(
    public val key: MenuKey,
    public val isShown: (window: WindowHandle) -> Boolean = { _ -> true },
    public val options: MenubarOptions = Options,
    public val icons: IconResolver = IconResolver.Lucide,
    public val style: @Composable () -> MenuBarStyle = { menuBarStyle(MenubarVariant.Plain) },
) {
    /**
     * Shows the key.
     *
     * @return the menu bar as text.
     * @since 1.0.0
     */
    override fun toString(): String = "WindowMenuBar(${key.id})"

    /**
     * Holds the default options.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The menus become one button where they do not fit, and a menu closes when an entry with a mark is chosen, as
         * the menus of the system do.
         *
         * @since 1.0.0
         */
        public val Options: MenubarOptions =
            MenubarOptions(collapse = MenubarCollapse.WhenNarrow, isClosedByMarks = true)
    }
}
