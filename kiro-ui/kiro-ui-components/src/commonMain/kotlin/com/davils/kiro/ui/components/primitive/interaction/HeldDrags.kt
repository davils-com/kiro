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
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.positionChange
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Follows a pointer that drags something out of a content that scrolls. A mouse drags as soon as it moves with its
 * primary button, a finger after a long press, so that one that scrolls the page moves nothing.
 *
 * @param onStart called when the drag begins.
 * @param onEnd called when the drag ends, with whether the pointer was lifted; `false` when another gesture took it.
 * @param onDrag called with every move and how far it went.
 * @since 1.0.0
 */
@DavilsInternal
public suspend fun PointerInputScope.detectHeldDrags(
    onStart: () -> Unit,
    onEnd: (isDropped: Boolean) -> Unit,
    onDrag: (change: PointerInputChange, amount: Offset) -> Unit,
) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        var amount = Offset.Zero
        val isDragging = down.type != PointerType.Mouse || currentEvent.buttons.isPrimaryPressed
        val held = down.takeIf { isDragging }?.let { found -> awaitHold(found) { over -> amount = over } }
        if (held != null) {
            onStart()
            onDrag(held, amount)
            val isDropped = drag(held.id) { change ->
                onDrag(change, change.positionChange())
                change.consume()
            }
            onEnd(isDropped)
        }
    }
}

private suspend fun AwaitPointerEventScope.awaitHold(
    down: PointerInputChange,
    onSlop: (Offset) -> Unit,
): PointerInputChange? {
    if (down.type == PointerType.Touch) return awaitLongPressOrCancellation(down.id)
    return awaitTouchSlopOrCancellation(down.id) { change, over ->
        change.consume()
        onSlop(over)
    }
}
