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

@file:OptIn(ExperimentalComposeUiApi::class)

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerKeyboardModifiers
import androidx.compose.ui.input.pointer.isAltPressed
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isMetaPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerInput
import com.davils.kiro.platform.web.view.PaintedView
import com.davils.kiro.platform.web.view.ViewGesture
import com.davils.kiro.platform.web.view.ViewInput
import com.davils.kiro.platform.web.view.ViewModifier
import com.davils.kiro.platform.web.view.ViewPoint

private val gestures: Map<PointerEventType, ViewGesture> = mapOf(
    PointerEventType.Move to ViewGesture.Move,
    PointerEventType.Press to ViewGesture.Press,
    PointerEventType.Release to ViewGesture.Release,
    PointerEventType.Enter to ViewGesture.Enter,
    PointerEventType.Exit to ViewGesture.Leave,
)

private val buttons: Map<PointerButton, Int> = mapOf(
    PointerButton.Primary to 1,
    PointerButton.Tertiary to 2,
    PointerButton.Secondary to 3,
)

internal fun Modifier.pointing(view: PaintedView, requester: FocusRequester): Modifier = pointerInput(view, requester) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            if (event.type == PointerEventType.Press) requester.requestFocus()
            event.changes.firstOrNull()?.let { change -> view.input.follow(event = event, change = change) }
        }
    }
}

private fun ViewInput.follow(event: PointerEvent, change: PointerInputChange) {
    val at = ViewPoint(
        left = change.position.x.toDouble(),
        top = change.position.y.toDouble(),
        modifiers = heldIn(event.keyboardModifiers),
    )
    val distance = change.scrollDelta
    if (event.type == PointerEventType.Scroll) {
        scroll(at = at, across = distance.x.toDouble(), down = distance.y.toDouble())
    }
    gestures[event.type]?.let { gesture -> point(gesture = gesture, at = at, button = buttons[event.button] ?: 0) }
    change.consume()
}

private fun heldIn(keys: PointerKeyboardModifiers): Set<ViewModifier> {
    val held = mapOf(
        ViewModifier.Shift to keys.isShiftPressed,
        ViewModifier.Control to keys.isCtrlPressed,
        ViewModifier.Alt to keys.isAltPressed,
        ViewModifier.Meta to keys.isMetaPressed,
    )
    return held.filterValues { isHeld -> isHeld }.keys
}
