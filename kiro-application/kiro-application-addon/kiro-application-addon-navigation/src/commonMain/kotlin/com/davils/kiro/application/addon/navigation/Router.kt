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

package com.davils.kiro.application.addon.navigation

import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.link.Links
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.state.NavigationSnapshot
import com.davils.kiro.application.addon.navigation.theme.ThemeCatalog
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.addon.shortcut.keymap.Keymap
import kotlinx.coroutines.flow.StateFlow

/**
 * The navigation of a host, the instance of the addon [Navigation]: its windows, its links, its menus and its
 * snapshots. The user interface renders [windows] and asks for the [MenuTree] of each window.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface Router {
    /**
     * The windows.
     *
     * @since 1.0.0
     */
    public val windows: WindowRouter

    /**
     * The links.
     *
     * @since 1.0.0
     */
    public val links: Links

    /**
     * The appearance of the application, which its theme follows; kept by the addon that extends [Appearances], or
     * until the application ends without one.
     *
     * @since 1.0.0
     */
    public val appearance: AppearanceState

    /**
     * The themes the appearance can name, with those of the user; kept by the addon that extends [ThemeStores], or
     * until the application ends without one.
     *
     * @since 1.0.0
     */
    public val themes: ThemeCatalog

    /**
     * The destinations the router knows now: those of its configuration and those other addons contribute, live as
     * addons are loaded and unloaded.
     *
     * @since 1.0.0
     */
    public val destinations: StateFlow<List<Destination<*, *>>>

    /**
     * The keymap of the addon `Shortcuts`, or null when it is not installed; then the keys of the navigation and of its
     * menus are the ones they are described with. When `Shortcuts` is loaded anew, this is the keymap of the new one;
     * read it again instead of keeping it.
     *
     * @since 1.0.0
     */
    public val keymap: Keymap?

    /**
     * Returns the live menu of [key] as [window] shows it, the same tree for every call while the window is open.
     *
     * @param window the window.
     * @param key the key of the menu.
     * @return the tree; `null` when the window is not open or its kind does not show the menu.
     * @since 1.0.0
     */
    public fun menuOf(window: WindowHandle, key: MenuKey): MenuTree?

    /**
     * Captures the windows and their stacks now, without the entries of reactive redirects.
     *
     * @return the snapshot.
     * @since 1.0.0
     */
    public fun snapshot(): NavigationSnapshot

    /**
     * Keeps a snapshot in the snapshot store, which the addon also does when it stops: a snapshot of the open windows,
     * or, while none is open, the one captured just before the user closed the last of them.
     *
     * @return whether the store kept it; `false` without a store, when the store failed or took longer than
     *   [Timeouts.store].
     * @since 1.0.0
     */
    public suspend fun save(): Boolean
}
