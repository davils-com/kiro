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

package com.davils.kiro.ui.components.sidebar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp

/**
 * Holds whether the sidebars of a [SidebarProvider] are open and how wide the user made them.
 *
 * @param isInitiallyOpen whether the sidebars are open at first.
 * @param initialWidth the width of the sidebars that can be resized at first, or `null` for the one of their style.
 * @since 1.0.0
 */
@Stable
public class SidebarState(isInitiallyOpen: Boolean = true, initialWidth: Dp? = null) {
    /**
     * Whether the sidebars are open; a closed sidebar collapses as its [SidebarCollapsible] says.
     *
     * @since 1.0.0
     */
    public var isOpen: Boolean by mutableStateOf(isInitiallyOpen)
        private set

    /**
     * How wide the sidebars that can be resized are while they are open, before they grow with the text, or `null` for
     * the width of their style.
     *
     * @since 1.0.0
     */
    public var width: Dp? by mutableStateOf(initialWidth)
        private set

    internal var grabbed: Dp? by mutableStateOf(null)
        private set

    private var kept: Dp? = null

    /**
     * Whether the user holds the edge of a sidebar right now, so that [width] changes until it is released.
     *
     * @since 1.0.0
     */
    public val isDragged: Boolean get() = grabbed != null

    /**
     * Opens the sidebars if they are closed and closes them if they are open.
     *
     * @since 1.0.0
     */
    public fun toggle() {
        isOpen = !isOpen
    }

    /**
     * Opens or closes the sidebars.
     *
     * @param isOpen whether the sidebars are open.
     * @since 1.0.0
     */
    public fun show(isOpen: Boolean) {
        this.isOpen = isOpen
    }

    /**
     * Changes the width of the sidebars that can be resized. A sidebar shows it within the limits of its style.
     *
     * @param width the width before it grows with the text, or `null` for the one of the style.
     * @since 1.0.0
     */
    public fun resize(width: Dp?) {
        this.width = width
    }

    internal fun grab(width: Dp) {
        grabbed = width
        kept = this.width
    }

    internal fun collapse() {
        show(isOpen = false)
        if (isDragged) resize(kept)
    }

    internal fun release() {
        grabbed = null
    }
}

/**
 * Creates a [SidebarState] and remembers it across recompositions.
 *
 * @param isInitiallyOpen whether the sidebars are open at first; later values are ignored.
 * @param initialWidth the width of the sidebars that can be resized at first, or `null` for the one of their style;
 *   later values are ignored.
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun rememberSidebarState(isInitiallyOpen: Boolean = true, initialWidth: Dp? = null): SidebarState =
    remember { SidebarState(isInitiallyOpen = isInitiallyOpen, initialWidth = initialWidth) }
