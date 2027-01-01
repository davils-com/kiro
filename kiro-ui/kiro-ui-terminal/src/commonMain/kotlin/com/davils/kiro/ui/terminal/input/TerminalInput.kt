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

package com.davils.kiro.ui.terminal.input

import androidx.compose.ui.input.key.KeyEvent

/**
 * Takes what a person does in a terminal. The view itself changes nothing: it shows a screen and tells these.
 *
 * Every function is called on the thread of the user interface.
 *
 * @since 1.0.0
 */
public interface TerminalInput {
    /**
     * Takes another size. It is told once at the beginning and whenever another number of cells fits.
     *
     * @param grid how many cells fit now.
     * @since 1.0.0
     */
    public fun resize(grid: TerminalGrid)

    /**
     * Takes a key: its press, its release and the character it types, as the system tells them.
     *
     * @param event the key.
     * @return whether the key was used. A key that was not goes on to the application.
     * @since 1.0.0
     */
    public fun key(event: KeyEvent): Boolean

    /**
     * Takes a text an input method finished, such as a word in Chinese or a letter with an accent.
     *
     * @param text the text.
     * @since 1.0.0
     */
    public fun text(text: String)

    /**
     * Takes something the pointer did.
     *
     * @param pointer what it did.
     * @return whether it was used. A press that was not goes on to the application, such as to a context menu, and
     *   nothing more is told of it.
     * @since 1.0.0
     */
    public fun point(pointer: TerminalPointer): Boolean

    /**
     * Takes a turn of the wheel.
     *
     * @param lines how many lines to go down, or up if it is negative.
     * @param pointer where the pointer is.
     * @since 1.0.0
     */
    public fun scroll(lines: Int, pointer: TerminalPointer)

    /**
     * Takes a move of the scroll bar.
     *
     * @param top the number of the line to show first.
     * @since 1.0.0
     */
    public fun scrollTo(top: Long)

    /**
     * Takes whether the terminal has the keyboard.
     *
     * @param isFocused whether it has it now.
     * @since 1.0.0
     */
    public fun focus(isFocused: Boolean)
}
