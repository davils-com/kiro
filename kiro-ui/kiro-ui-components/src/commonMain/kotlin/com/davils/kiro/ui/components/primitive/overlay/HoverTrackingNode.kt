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

package com.davils.kiro.ui.components.primitive.overlay

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.unit.IntSize

private val hoverEvents: Map<PointerEventType, Boolean> = mapOf(
    PointerEventType.Enter to true,
    PointerEventType.Exit to false,
)

internal class HoverTrackingNode(var onHover: (Boolean) -> Unit, var onPress: () -> Unit) :
    Modifier.Node(),
    PointerInputModifierNode {
    private var isOver: Boolean = false

    override fun onPointerEvent(pointerEvent: PointerEvent, pass: PointerEventPass, bounds: IntSize) {
        if (pass != PointerEventPass.Initial) return
        hoverEvents[pointerEvent.type]?.let(::hover)
        if (pointerEvent.type == PointerEventType.Press) onPress()
    }

    override fun onCancelPointerInput(): Unit = Unit

    override fun onDetach() {
        if (isOver) hover(isNowOver = false)
    }

    private fun hover(isNowOver: Boolean) {
        val isChanged = isNowOver != isOver
        isOver = isNowOver
        if (isChanged) onHover(isNowOver)
    }
}
