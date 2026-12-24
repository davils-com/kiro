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
import java.awt.event.KeyEvent

/**
 * What the user does with a [PaintedView].
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface ViewInput {
    /**
     * Gives the page what the pointer does.
     *
     * @param gesture what it does.
     * @param at where it is.
     * @param button which button it is about: 1 for the main one, 2 for the middle one and 3 for the other one.
     * @since 1.0.0
     */
    public fun point(gesture: ViewGesture, at: ViewPoint, button: Int = 0)

    /**
     * Scrolls what lies under the pointer.
     *
     * @param at where the pointer is.
     * @param across how many steps of a wheel to the right.
     * @param down how many steps of a wheel downwards.
     * @since 1.0.0
     */
    public fun scroll(at: ViewPoint, across: Double, down: Double)

    /**
     * Gives the page a key.
     *
     * @param event what the keyboard did.
     * @return whether the page took it.
     * @since 1.0.0
     */
    public fun type(event: KeyEvent): Boolean

    /**
     * Shows a text that an input method is still working on.
     *
     * @param text the text so far, or an empty one to end that.
     * @param cursor how many characters lie before the cursor.
     * @since 1.0.0
     */
    public fun compose(text: String, cursor: Int)

    /**
     * Writes a text of an input method, in place of the one it was working on.
     *
     * @param text the text.
     * @since 1.0.0
     */
    public fun write(text: String)

    /**
     * Gives the keyboard to the page, or takes it away.
     *
     * @param isFocused whether the page has it.
     * @since 1.0.0
     */
    public fun focus(isFocused: Boolean)
}
