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

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerKeyboardModifiers

/**
 * Something the pointer did over a terminal.
 *
 * @property kind what it did.
 * @property column the cell it is over. It is outside of the line while the pointer is beside it.
 * @property row the line on the screen it is over. It is negative above the screen and not below the number of lines
 *   under it.
 * @property position where it is in pixels, from the corner of the first cell.
 * @property isSecondHalf whether it is over the right half of the cell, where a selection begins after the cell.
 * @property button the button of a press, a drag and a release, or `null` for none.
 * @property clicks how many presses followed each other at the same place, from one.
 * @property modifiers the keys that are held.
 * @since 1.0.0
 */
@Immutable
public class TerminalPointer(
    public val kind: TerminalPointerKind,
    public val column: Int,
    public val row: Int,
    public val position: Offset,
    public val isSecondHalf: Boolean,
    public val button: PointerButton?,
    public val clicks: Int,
    public val modifiers: PointerKeyboardModifiers,
) {
    override fun toString(): String =
        "TerminalPointer(kind=$kind, column=$column, row=$row, button=${button ?: "null"}, clicks=$clicks)"
}
