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

package com.davils.kiro.platform.terminal.mode.internal

internal enum class Mode(
    val number: Int,
    val isPrivate: Boolean = true,
    val isOn: Boolean = false,
    val isFixed: Boolean = false,
) {
    KeyboardLocked(number = 2, isPrivate = false),
    Insert(number = 4, isPrivate = false),
    NewLine(number = 20, isPrivate = false),
    CursorKeys(number = 1),
    Columns(number = 3),
    Reverse(number = 5),
    Origin(number = 6),
    Wrap(number = 7, isOn = true),
    MousePress(number = 9),
    CursorBlink(number = 12, isOn = true),
    CursorShown(number = 25, isOn = true),
    ColumnsAllowed(number = 40),
    ReverseWrap(number = 45),
    AlternateOld(number = 47),
    Keypad(number = 66),
    BackspaceKey(number = 67),
    Margins(number = 69),
    SixelFixed(number = 80),
    MouseClicks(number = 1000),
    MouseDrags(number = 1002),
    MouseMoves(number = 1003),
    FocusTold(number = 1004),
    MouseUtf8(number = 1005),
    MouseNumbers(number = 1006),
    AlternateScroll(number = 1007, isOn = true),
    MouseDecimal(number = 1015),
    MousePixels(number = 1016),
    Alternate(number = 1047),
    CursorSaved(number = 1048),
    AlternateSaved(number = 1049),
    PasteMarked(number = 2004),
    Synchronized(number = 2026),
    Clusters(number = 2027, isOn = true, isFixed = true),
    LookTold(number = 2031),
    SizeTold(number = 2048),
    SixelBehind(number = 8452),
    ;

    companion object {
        private val known: Map<Pair<Int, Boolean>, Mode> = entries.associateBy { mode -> mode.number to mode.isPrivate }

        fun of(number: Int, isPrivate: Boolean): Mode? = known[number to isPrivate]
    }
}
