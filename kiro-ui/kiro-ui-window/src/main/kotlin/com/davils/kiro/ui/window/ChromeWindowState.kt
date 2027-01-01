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

package com.davils.kiro.ui.window

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.size
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.rememberWindowState
import com.davils.kiro.ui.window.frame.boundsOf
import com.davils.kiro.ui.window.screen.Screen
import com.davils.kiro.ui.window.screen.fittedSizeOf
import com.davils.kiro.ui.window.screen.positionOver
import com.davils.kiro.ui.window.screen.screenOf

/**
 * The state of a [ChromeWindow]: the [WindowState] of the operating system, the bounds a window returns to after
 * Kiro maximized it on its own, and the keyboard focus of the window.
 *
 * Kiro maximizes a window on its own where the operating system would cover its task bar, and keeps the bounds of
 * the window from before in [restoreBounds]. When their screen is gone by the time the window is restored, it lands in
 * the middle of the screen it is on.
 *
 * A [window] that names no position, as a new [WindowState] does, opens in the middle of the screen.
 *
 * [isFocused] tells whether the user works in the window, such as for a router that follows the focused window, and
 * [requestFocus] brings the window to the front.
 *
 * @param window the position, size and placement of the window.
 * @param restoreBounds the bounds a window maximized by Kiro returns to, or `null` if Kiro did not maximize it.
 * @since 1.0.0
 */
@Stable
public class ChromeWindowState(public val window: WindowState = WindowState(), restoreBounds: DpRect? = null) {
    /**
     * The bounds a window maximized by Kiro returns to, or `null` if Kiro did not maximize it.
     *
     * @since 1.0.0
     */
    public var restoreBounds: DpRect? by mutableStateOf(restoreBounds)
        internal set

    /**
     * Whether the window has the keyboard focus of the operating system; `false` while the window is not shown.
     *
     * @since 1.0.0
     */
    public var isFocused: Boolean by mutableStateOf(false)
        internal set

    private var settled: DpRect by mutableStateOf(boundsOf(window))

    internal val currentBounds: DpRect?
        get() = boundsOf(window).takeIf { window.placement == WindowPlacement.Floating && !window.isMinimized }

    internal var isFocusRequested: Boolean by mutableStateOf(false)

    /**
     * Whether Kiro maximized the window on its own.
     *
     * @since 1.0.0
     */
    public val isMaximized: Boolean
        get() = restoreBounds != null

    /**
     * The placement of the window, [WindowPlacement.Maximized] also while Kiro maximized it on its own.
     *
     * @since 1.0.0
     */
    public val placement: WindowPlacement
        get() {
            if (isMaximized) return WindowPlacement.Maximized
            return window.placement
        }

    /**
     * The bounds the window has while it is neither maximized nor in full screen.
     *
     * @since 1.0.0
     */
    public val floatingBounds: DpRect
        get() = restoreBounds ?: currentBounds ?: settled

    /**
     * The layout of the window to remember, such as when the application quits.
     *
     * @since 1.0.0
     */
    public val layout: WindowLayout
        get() = WindowLayout(bounds = floatingBounds, placement = placement)

    /**
     * Brings the window to the front, restores it if it is minimized and asks the operating system for the keyboard
     * focus. A request made before the window is shown is carried out once it is; several requests made in between
     * are carried out once.
     *
     * @since 1.0.0
     */
    public fun requestFocus() {
        isFocusRequested = true
    }

    /**
     * Moves the window to the middle of [parent], such as before it opens as a window that belongs to it.
     *
     * The window keeps its size and stays on the work area of the screen the middle of [parent] is on. While [parent]
     * has no position yet, or the window no size, it goes to the middle of the screen.
     *
     * @param parent the state of the window to lie over; a minimized one counts with the bounds it returns to.
     * @param screens the screens attached now, such as the ones of [com.davils.kiro.ui.window.screen.ScreenApi.System].
     * @since 1.0.0
     */
    public fun centerOver(parent: ChromeWindowState, screens: List<Screen>) {
        window.position = positionOver(parent = parent.shownBounds(), size = window.size, screens = screens)
            ?: WindowPosition(Alignment.Center)
    }

    /**
     * Gives the window the size and the placement of a remembered [layout], but not its position, such as before it
     * opens in the middle of the screen or of its parent.
     *
     * A window larger than the screen it opens on shrinks to it: the screen of [parent], else the one of its position,
     * else the primary one.
     *
     * @param layout the remembered layout.
     * @param screens the screens attached now, such as the ones of [com.davils.kiro.ui.window.screen.ScreenApi.System].
     * @param isFitted whether a window larger than the work area of its screen shrinks to it.
     * @param parent the state of the window it opens over, or `null` for none.
     * @since 1.0.0
     */
    public fun resizeTo(
        layout: WindowLayout,
        screens: List<Screen>,
        isFitted: Boolean = true,
        parent: ChromeWindowState? = null,
    ) {
        val screen = screenOf(bounds = parent?.shownBounds() ?: shownBounds(), screens = screens)
        val fitted = screen?.let { found -> fittedSizeOf(size = layout.bounds.size, area = found.workArea) }
        window.size = fitted?.takeIf { isFitted } ?: layout.bounds.size
        settled = boundsOf(window)
        window.placement = layout.placement
    }

    private fun shownBounds(): DpRect? {
        if (!window.position.isSpecified) return null
        return floatingBounds.takeIf { window.isMinimized } ?: boundsOf(window)
    }

    internal fun placed(): WindowState {
        if (window.position == WindowPosition.PlatformDefault) window.position = WindowPosition(Alignment.Center)
        return window
    }

    internal fun settle(bounds: DpRect) {
        settled = bounds
    }
}

/**
 * Remembers the state of a [ChromeWindow].
 *
 * @param window the position, size and placement of the window.
 * @param restoreBounds the bounds a window maximized by Kiro returns to, or `null` if Kiro did not maximize it.
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun rememberChromeWindowState(
    window: WindowState = rememberWindowState(),
    restoreBounds: DpRect? = null,
): ChromeWindowState = remember(window) { ChromeWindowState(window = window, restoreBounds = restoreBounds) }
