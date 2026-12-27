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

package com.davils.kiro.ui.components.contextmenu

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType

internal val LocalLongTouch: ProvidableCompositionLocal<LongTouch?> = compositionLocalOf { null }

internal class LongTouch(private val outer: LongTouch?) {
    private var isTaken: Boolean = false

    suspend fun detect(scope: PointerInputScope, onOpen: (Offset) -> Unit) {
        scope.awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val isInner = isTaken
            isTaken = false
            outer?.take()
            val isHeld = down.type == PointerType.Touch && !isInner && isHeld(down)
            if (isHeld) {
                onOpen(down.position)
                consumeRest()
            }
        }
    }

    private fun take() {
        isTaken = true
        outer?.take()
    }

    private suspend fun AwaitPointerEventScope.isHeld(down: PointerInputChange): Boolean {
        val end = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
            var isResting = true
            while (isResting) {
                val changes = awaitPointerEvent(PointerEventPass.Final).changes
                isResting = changes.size == 1 && changes.all { change -> isResting(change = change, down = down) }
            }
            down
        }
        return end == null
    }

    private fun AwaitPointerEventScope.isResting(change: PointerInputChange, down: PointerInputChange): Boolean {
        val distance = (change.position - down.position).getDistance()
        return change.pressed && !change.isConsumed && distance <= viewConfiguration.touchSlop
    }

    private suspend fun AwaitPointerEventScope.consumeRest() {
        var isPressed = true
        while (isPressed) {
            val changes = awaitPointerEvent(PointerEventPass.Initial).changes
            changes.forEach { change -> change.consume() }
            isPressed = changes.any { change -> change.pressed }
        }
    }
}
