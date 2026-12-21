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

package com.davils.kiro.ui.data.gantt

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type

internal enum class GanttKey {
    Earlier,
    Later,
    EndEarlier,
    EndLater,
    Previous,
    Next,
    ;

    companion object {
        fun of(event: KeyEvent, isRtl: Boolean): GanttKey? {
            val isModified = event.isCtrlPressed || event.isAltPressed || event.isMetaPressed
            val isPlain = event.type == KeyEventType.KeyDown && !isModified
            val earlier = Key.DirectionRight.takeIf { isRtl } ?: Key.DirectionLeft
            val later = Key.DirectionLeft.takeIf { isRtl } ?: Key.DirectionRight
            val moves = mapOf(
                earlier to Earlier,
                later to Later,
                Key.DirectionUp to Previous,
                Key.DirectionDown to Next,
            )
            val ends = mapOf(earlier to EndEarlier, later to EndLater)
            val keys = ends.takeIf { event.isShiftPressed } ?: moves
            return keys[event.key]?.takeIf { isPlain }
        }
    }
}
