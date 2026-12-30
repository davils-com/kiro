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

package com.davils.kiro.application.addon.navigation.menu

import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import kotlinx.coroutines.flow.StateFlow

/**
 * A menu as one window shows it: its entries follow the principal, the top page of the window and the badges.
 *
 * @since 1.0.0
 */
public interface MenuTree {
    /**
     * The key of the menu.
     *
     * @since 1.0.0
     */
    public val key: MenuKey

    /**
     * The visible entries now.
     *
     * @since 1.0.0
     */
    public val nodes: StateFlow<List<MenuNode>>

    /**
     * Navigates the window to the destination of [item], on top of the stack unless it is shown there already.
     *
     * @param item an item of this tree.
     * @return the result; [NavigationResult.NotFound] for an item of another tree or one the window may not show.
     * @since 1.0.0
     */
    public suspend fun select(item: MenuNode.Item): NavigationResult

    /**
     * Opens the destination of [item] like [select], in a window with a workspace beside the page in use instead of as
     * one more tab of its group. In any other window it is the same as [select].
     *
     * @param item an item of this tree.
     * @return the result, as for [select].
     * @since 1.0.0
     */
    public suspend fun selectBeside(item: MenuNode.Item): NavigationResult = select(item)

    /**
     * Runs [action], contained, and waits for it. However it is started, by a click, by its keys or by this call, the
     * action belongs to the navigation and not to who started it: it goes on when the caller is cancelled, when its
     * entry disappears and when the window closes, and while it runs it does not start a second time in this window.
     *
     * @param action an action of this tree.
     * @return whether the action ran without failure; `false` for an action of another tree, one the principal may not
     *   see, one that a condition holds back or one that still runs.
     * @since 1.0.0
     */
    public suspend fun run(action: MenuNode.Action): Boolean
}
