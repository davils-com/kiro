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

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerInputScope
import com.davils.kiro.ui.components.Orientation
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Follows a pointer that takes hold of something that slides along [orientation]. A mouse takes hold with its press, a
 * finger only once it moves along the orientation or is lifted, so that one that scrolls the page changes nothing.
 *
 * @param orientation the axis the content slides along.
 * @param onGrip called when the pointer takes hold and when it lets go.
 * @param onMove called with the position of the pointer from the moment it takes hold.
 * @since 1.0.0
 */
@DavilsInternal
public suspend fun PointerInputScope.detectGrips(
    orientation: Orientation,
    onGrip: (Boolean) -> Unit,
    onMove: (Offset) -> Unit,
) {
    val claim = TouchClaim(orientation = orientation, isUnclaimedTaken = false)
    awaitEachGesture {
        val down = awaitFirstDown()
        awaitGrip(down = down, claim = claim)?.let { grip ->
            try {
                onGrip(true)
                onMove(grip.position)
                drag(down.id) { change ->
                    onMove(change.position)
                    change.consume()
                }
            } finally {
                onGrip(false)
            }
        }
    }
}
