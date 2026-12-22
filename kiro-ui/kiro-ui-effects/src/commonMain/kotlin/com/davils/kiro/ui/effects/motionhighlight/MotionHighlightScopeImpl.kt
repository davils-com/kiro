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

package com.davils.kiro.ui.effects.motionhighlight

import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.toSize
import com.davils.kiro.ui.effects.isOver

internal class MotionHighlightScopeImpl(private val tracker: HighlightTracker) : MotionHighlightScope {
    override fun Modifier.highlightItem(index: Int): Modifier {
        val placed: (LayoutCoordinates) -> Unit = { coordinates ->
            val bounds = Rect(offset = coordinates.positionInRoot(), size = coordinates.size.toSize())
            tracker.place(index = index, rect = bounds)
        }
        val item = Modifier
            .then(HighlightItemElement(tracker = tracker, index = index))
            .onGloballyPositioned(onGloballyPositioned = placed)
            .onFocusEvent { state -> tracker.focus(index = index, hasFocus = state.hasFocus) }
            .pointerInput(index) { watchPointer(index) }
        return this.then(item)
    }

    private suspend fun PointerInputScope.watchPointer(index: Int) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val isHovered = tracker.hovered == index
                tracker.hover(index = index, isOver = isOver(type = event.type, wasOver = isHovered))
            }
        }
    }
}
