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

package com.davils.kiro.application.testing

import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowState
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.identity.UuidV7
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.reflect.safeCast

/**
 * A [WindowHandle] that no router opened, so that a shell or a window renders without a router.
 *
 * Its title, its state, its geometry and its focus requests are set by the test; its pages are [pages], an idle
 * [RecordingPageRouter] by default, or the pages of a window of [testNavigation] to show real entries.
 *
 * ```
 * val window = FakeWindowHandle(kind = MainWindow, title = "Servers")
 * window.updateTitle("Server 3")
 * window.requestFocus()
 * ```
 *
 * Thread-safe.
 *
 * @property kind the kind of the window.
 * @property pages the pages of the window.
 * @param title the title at first.
 * @property id the id of the window, a new one by default, which no router knows.
 * @param geometry the geometry at first, `null` by default.
 * @property parent the id of the window it was opened from, `null` by default.
 * @param controller the controller of the window, `null` by default.
 * @since 1.0.0
 */
public class FakeWindowHandle(
    override val kind: WindowKind<*>,
    override val pages: PageRouter = RecordingPageRouter(),
    title: String = "",
    override val id: WindowId = WindowId(UuidV7.random()),
    geometry: WindowGeometry? = null,
    override val parent: WindowId? = null,
    private val controller: Controller? = null,
) : WindowHandle {
    private val titles: MutableStateFlow<Message> = MutableStateFlow(Message.of(title))
    private val states: MutableStateFlow<WindowState> = MutableStateFlow(WindowState.Open)
    private val geometries: MutableStateFlow<WindowGeometry?> = MutableStateFlow(geometry)
    private val requests: MutableSharedFlow<Unit> =
        MutableSharedFlow(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    override val title: StateFlow<Message> = titles.asStateFlow()

    override val state: StateFlow<WindowState> = states.asStateFlow()

    override val focusRequests: SharedFlow<Unit> = requests.asSharedFlow()

    override val geometry: StateFlow<WindowGeometry?> = geometries.asStateFlow()

    override fun <C : Controller> controllerOf(kind: WindowKind<C>): C? {
        val found = kind.controllerClass.safeCast(controller)
        return found.takeIf { kind === this.kind }
    }

    /**
     * Changes the title of the window.
     *
     * @param text the new title.
     * @since 1.0.0
     */
    public fun updateTitle(text: String) {
        updateTitle(Message.of(text))
    }

    /**
     * Changes the title of the window to a translated one.
     *
     * @param message the new title.
     * @since 1.0.0
     */
    public fun updateTitle(message: Message) {
        titles.value = message
    }

    /**
     * Changes the state of the window, such as to [WindowState.Closing] while its leave guards are asked.
     *
     * @param state the new state.
     * @since 1.0.0
     */
    public fun updateState(state: WindowState) {
        states.value = state
    }

    /**
     * Changes the geometry of the window, as a desktop renderer reports it to the router.
     *
     * @param geometry the new geometry, or `null` for none.
     * @since 1.0.0
     */
    public fun updateGeometry(geometry: WindowGeometry?) {
        geometries.value = geometry
    }

    /**
     * Asks the window to come to the front, as the router does when it focuses a window. As with the windows of the
     * router, a request reaches only those who collect [focusRequests] at that moment.
     *
     * @since 1.0.0
     */
    public fun requestFocus() {
        val _ = requests.tryEmit(Unit)
    }

    override fun toString(): String = "FakeWindowHandle(${kind.id}, $id, ${states.value})"
}
