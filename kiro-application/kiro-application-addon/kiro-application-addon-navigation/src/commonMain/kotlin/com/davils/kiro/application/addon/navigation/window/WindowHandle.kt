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

import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.workspace.Workspace
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * One open window of the navigation: its kind, its own back stack and what a renderer needs to show it.
 *
 * The navigation itself draws nothing. A renderer, such as a desktop window or a browser tab, shows each handle of
 * [WindowRouter.windows], titles it with [title], brings it to the front on each of [focusRequests] and calls
 * [WindowRouter.close] when the user closes it. A desktop renderer opens it in the middle of its [parent], or at its
 * [geometry] if it has one, and reports where the user moves it through [WindowRouter.reportGeometry]. A
 * shell only ever sees this interface, so it runs without the router.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface WindowHandle {
    /**
     * The id of the window.
     *
     * @since 1.0.0
     */
    public val id: WindowId

    /**
     * The kind of the window.
     *
     * @since 1.0.0
     */
    public val kind: WindowKind<*>

    /**
     * The id of the window this one opens over, the one it was opened from; `null` for a window that opens at a place
     * of its own, as the [WindowKind.origin] of its kind says, or while no other window was open.
     *
     * A desktop renderer opens the window in the middle of its parent. The parent may be closed by now.
     *
     * @since 1.0.0
     */
    public val parent: WindowId?

    /**
     * The page router of the window, with its own back stack.
     *
     * @since 1.0.0
     */
    public val pages: PageRouter

    /**
     * The title of the window: the title of its top page, or the empty text while it has none.
     *
     * @since 1.0.0
     */
    public val title: StateFlow<Message>

    /**
     * The state of the window.
     *
     * @since 1.0.0
     */
    public val state: StateFlow<WindowState>

    /**
     * Where the window is on the desktop: the geometry its renderer reported last, or the one of the snapshot it was
     * restored from until its renderer reports one; `null` while there is none, such as in a browser, or while
     * the [WindowKind.memory] of its kind forgets it.
     *
     * @since 1.0.0
     */
    public val geometry: StateFlow<WindowGeometry?>

    /**
     * Each value asks the renderer to bring the window to the front and to give it the focus; a renderer that
     * collects late misses the requests made before.
     *
     * @since 1.0.0
     */
    public val focusRequests: SharedFlow<Unit>

    /**
     * The workspace the window shows, its own one or, for a window that views were moved to, that of its owner; `null`
     * for a window whose kind declares none.
     *
     * @since 1.0.0
     */
    public val workspace: Workspace? get() = null

    /**
     * Returns the controller of the window, checked against the controller class of [kind].
     *
     * @param C the class of the controller.
     * @param kind the kind of the window.
     * @return the controller, or `null` if [kind] is not the kind of this window or its controller is not created yet.
     * @since 1.0.0
     */
    public fun <C : Controller> controllerOf(kind: WindowKind<C>): C?
}
