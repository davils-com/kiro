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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.route.Route
import kotlinx.coroutines.flow.StateFlow

/**
 * The windows of the navigation: which are open, which has the focus, and the operations that open, close and focus
 * them.
 *
 * Each window has a page router of its own. A window opens with the start of its kind, or with a route and the start
 * beneath it; when its kind allows a single window and that is open, opening it again focuses it and navigates it to
 * the route. Closing asks the leave guards of every entry of the window first. When the user closes the last window,
 * the [LastWindowPolicy] of its kind decides whether the application exits.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface WindowRouter {
    /**
     * The open windows, in the order they were opened.
     *
     * @since 1.0.0
     */
    public val windows: StateFlow<List<WindowHandle>>

    /**
     * The window with the focus, the last one opened or focused; `null` while no window is open.
     *
     * @since 1.0.0
     */
    public val focused: StateFlow<WindowHandle?>

    /**
     * Opens a window of [kind], with [route] on top of the start of the kind, or with the start alone when [route]
     * is `null`.
     *
     * A window whose [WindowKind.origin] puts it over its parent opens over the window that has the focus, which
     * [WindowHandle.parent] names.
     *
     * The windows of one kind open one after another, and a window that is asked whether it may be left holds back only
     * those of its own kind. Beyond [com.davils.kiro.application.addon.navigation.Limits.MAX_WAITING_OPENINGS] that
     * wait, an opening is refused at once with
     * [com.davils.kiro.application.addon.navigation.stack.NavigationResult.Busy].
     *
     * @param kind the kind of the window.
     * @param route the route to show, or `null` for the start of the kind.
     * @return how it ended.
     * @since 1.0.0
     */
    public suspend fun open(kind: WindowKind<*>, route: Route? = null): WindowOpenResult

    /**
     * Closes [window] once the leave guards of its entries allow it, closing every entry with
     * [LeaveReason.CloseWindow]. The windows that [WindowKind.closing] of its kind names close with it, once all
     * of them were asked.
     *
     * @param window the window.
     * @return how it ended.
     * @since 1.0.0
     */
    public suspend fun close(window: WindowHandle): WindowCloseResult

    /**
     * Closes every window once the leave guards of all their entries allow it, such as when the user quits; when one
     * refuses, no window is closed.
     *
     * A window that asks the person comes to the front. Because the other windows can be used meanwhile, they are asked
     * again after every answer, and so are windows that opened in between, until nothing new is asked. A window the
     * person agreed to leave is not asked twice.
     *
     * @param reason why, given to the leave guards and to the entries; usually [LeaveReason.Exit].
     * @return how it ended.
     * @since 1.0.0
     */
    public suspend fun closeAll(reason: LeaveReason = LeaveReason.Exit): WindowCloseResult

    /**
     * Gives [window] the focus and asks its renderer to bring it to the front.
     *
     * @param window the window.
     * @return whether the window is open.
     * @since 1.0.0
     */
    public fun focus(window: WindowHandle): Boolean

    /**
     * Records where the renderer of [window] shows it, so that a snapshot keeps it and a restored window opens there
     * again; a desktop renderer calls it whenever the user moves, resizes, maximizes or restores the window.
     *
     * Nothing is recorded for a window whose [WindowKind.memory] forgets its place.
     *
     * @param window the window.
     * @param geometry where the window is now.
     * @return whether the window is open and its place is recorded.
     * @since 1.0.0
     */
    public fun reportGeometry(window: WindowHandle, geometry: WindowGeometry): Boolean
}
