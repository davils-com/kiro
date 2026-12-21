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

package com.davils.kiro.ui.data

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.utf16CodePoint

private val plainKeys: Map<Key, TreeKey> = mapOf(
    Key.DirectionUp to TreeKey.Previous,
    Key.DirectionDown to TreeKey.Next,
    Key.MoveHome to TreeKey.First,
    Key.MoveEnd to TreeKey.Last,
    Key.Enter to TreeKey.Activate,
    Key.NumPadEnter to TreeKey.Activate,
    Key.Spacebar to TreeKey.Toggle,
    Key.F2 to TreeKey.Rename,
)

internal fun treeKeyOf(event: KeyEvent, isRtl: Boolean): TreeKey? {
    val isCommand = event.isCtrlPressed || event.isMetaPressed
    val opens = Key.DirectionLeft.takeIf { isRtl } ?: Key.DirectionRight
    val closes = Key.DirectionRight.takeIf { isRtl } ?: Key.DirectionLeft
    val directions = mapOf(opens to TreeKey.Open, closes to TreeKey.Close)
    val plain = directions[event.key] ?: plainKeys[event.key]
    val all = TreeKey.All.takeIf { event.key == Key.A }
    return all?.takeIf { isCommand } ?: plain?.takeIf { !isCommand && !event.isAltPressed }
}

internal fun typedOf(event: KeyEvent): Char? {
    val isPlain = !event.isCtrlPressed && !event.isMetaPressed && !event.isAltPressed
    return event.utf16CodePoint.toChar().takeIf { char -> isPlain && char.isLetterOrDigit() }
}
