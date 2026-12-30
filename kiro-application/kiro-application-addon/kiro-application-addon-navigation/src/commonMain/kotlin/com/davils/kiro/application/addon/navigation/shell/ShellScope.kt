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

package com.davils.kiro.application.addon.navigation.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowHandle

/**
 * What a [Shell] can draw: the window it frames, the page router of the window, the menus the window shows and the
 * outlet of its pages.
 *
 * @since 1.0.0
 */
@Stable
public interface ShellScope {
    /**
     * The window.
     *
     * @since 1.0.0
     */
    public val window: WindowHandle

    /**
     * The page router of [window].
     *
     * @since 1.0.0
     */
    public val pages: PageRouter

    /**
     * Returns the live menu of [key] as [window] shows it.
     *
     * @param key the key of the menu.
     * @return the menu, or `null` when the window does not show it.
     * @since 1.0.0
     */
    public fun menu(key: MenuKey): MenuTree?

    /**
     * Shows the pages of [window] with the leave dialog of the window host.
     *
     * @param modifier the modifier of the outlet.
     * @param isFocusMoved whether a page that opens now takes the focus.
     * @since 1.0.0
     */
    @Composable
    public fun Outlet(modifier: Modifier, isFocusMoved: Boolean = true)

    /**
     * Shows [content] and the question of the leave confirmation of [window], for a shell that draws pages by itself,
     * such as with more than one outlet. The outlets in [content] leave the question to it. In the windows of a
     * workspace a question appears in the one that shows what it is about.
     *
     * @param content the content.
     * @since 1.0.0
     */
    @Composable
    public fun LeaveQuestions(content: @Composable () -> Unit)
}
