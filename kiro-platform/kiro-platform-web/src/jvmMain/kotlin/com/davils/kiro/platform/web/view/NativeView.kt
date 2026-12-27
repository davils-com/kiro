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

package com.davils.kiro.platform.web.view

import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * A view of the operating system that shows a page inside of a window. Every function can be called from any thread.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface NativeView {
    /**
     * Whether the keyboard writes into the page.
     *
     * @since 1.0.0
     */
    public val focus: StateFlow<Boolean>

    /**
     * Every time the keyboard wants to leave the page, because Tab went past its last element, or past its first one
     * for `true`.
     *
     * @since 1.0.0
     */
    public val exits: SharedFlow<Boolean>

    /**
     * Puts the view into a window, out of any other one.
     *
     * @param window the handle of the window, as `ComposeWindow.windowHandle` has it.
     * @param isBelow whether the view lies below what the application draws, which then leaves a hole for it, or on
     *   top of everything.
     * @since 1.0.0
     */
    public fun attach(window: Long, isBelow: Boolean)

    /**
     * Moves the view.
     *
     * @param bounds where the whole page lies.
     * @param clip the part of it that can be seen.
     * @since 1.0.0
     */
    public fun place(bounds: ViewBounds, clip: ViewBounds)

    /**
     * Tells whether the pointer is over the page and not over something that lies on top of it.
     *
     * @param isOpen whether the page gets what the pointer does.
     * @since 1.0.0
     */
    public fun reach(isOpen: Boolean)

    /**
     * Gives the page a press. Every press goes to the application first, for only it knows whether something lies over
     * the page, and reaches the page through this. A press the page was not told of here never reaches it.
     *
     * @param at when the press happened, in milliseconds as the event of the window says it.
     * @since 1.0.0
     */
    public fun replay(at: Long)

    /**
     * Does what a shortcut for editing stands for, if the keyboard writes into the page. Engines that know these keys
     * themselves do nothing here.
     *
     * @param command what to do.
     * @since 1.0.0
     */
    public fun edit(command: ViewCommand)

    /**
     * Gives the keyboard to the page, or back to the window.
     *
     * @param isFocused whether the page gets it.
     * @since 1.0.0
     */
    public fun focus(isFocused: Boolean)

    /**
     * Takes the view out of its window. The page goes on.
     *
     * @since 1.0.0
     */
    public fun detach()
}
