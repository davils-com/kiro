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

/**
 * The frame of a window around its pages, such as a sidebar with the menu, a toolbar and the outlet. A shell knows
 * nothing of the router: it draws what its [ShellScope] offers, the window, its page router, its menus and its outlet,
 * all interfaces, so it renders the same against a running navigation and against test doubles.
 *
 * ```
 * val AdminShell = Shell { Row { menu(Primary)?.let { tree -> MenuSidebar(tree) }; Outlet() } }
 * ```
 *
 * @since 1.0.0
 */
public fun interface Shell {
    /**
     * Draws the frame of the window.
     *
     * @since 1.0.0
     */
    @Composable
    public fun ShellScope.Content()
}
