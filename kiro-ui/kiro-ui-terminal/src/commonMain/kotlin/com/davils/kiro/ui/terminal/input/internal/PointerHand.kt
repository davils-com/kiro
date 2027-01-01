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

package com.davils.kiro.ui.terminal.input.internal

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerKeyboardModifiers
import com.davils.kiro.ui.terminal.drawing.internal.CellMetrics
import com.davils.kiro.ui.terminal.input.TerminalInput
import com.davils.kiro.ui.terminal.input.TerminalPointer
import com.davils.kiro.ui.terminal.input.TerminalPointerKind
import com.davils.kiro.ui.terminal.view.TerminalViewState
import kotlin.math.floor

private const val REPEAT_MILLIS: Long = 50

internal class PointerHand(
    private val state: TerminalViewState,
    private val input: TerminalInput,
    private val metrics: CellMetrics,
    private val wheelLines: Float,
) {
    private var pressed: PointerButton? = null
    private var last: TerminalPointer? = null
    private var pressedAt: Long = 0
    private var clicks: Int = 1
    private var turned: Float = 0f

    suspend fun PointerInputScope.follow() {
        val patience = viewConfiguration.doubleTapTimeoutMillis
        awaitPointerEventScope {
            while (true) {
                val event = next()
                if (event == null) last?.let(input::point)
                if (event != null) handle(event, patience)
            }
        }
    }

    private suspend fun AwaitPointerEventScope.next(): PointerEvent? {
        val isWaiting = pressed != null && last?.let(::isBeside) == true
        if (!isWaiting) return awaitPointerEvent()
        return withTimeoutOrNull(REPEAT_MILLIS) { awaitPointerEvent() }
    }

    private fun isBeside(pointer: TerminalPointer): Boolean {
        val isBeside = pointer.row !in state.screen.lines.indices
        return isBeside && pointer.kind == TerminalPointerKind.Drag
    }

    private fun handle(event: PointerEvent, patience: Long) {
        val change = event.changes.firstOrNull() ?: return
        var isUsed = false
        when (event.type) {
            PointerEventType.Press -> isUsed = press(event = event, change = change, patience = patience)
            PointerEventType.Release -> isUsed = release(event, change)
            PointerEventType.Move -> isUsed = move(event, change)
            PointerEventType.Scroll -> isUsed = scroll(event, change)
            PointerEventType.Exit -> isUsed = leave(event, change)
        }
        if (isUsed) event.changes.forEach(PointerInputChange::consume)
    }

    private fun press(event: PointerEvent, change: PointerInputChange, patience: Long): Boolean {
        state.focus()
        val button = event.button ?: PointerButton.Primary
        val before = last
        val next = pointerOf(kind = TerminalPointerKind.Press, event = event, change = change)
        val isSoon = change.uptimeMillis - pressedAt <= patience
        val isSamePlace = before != null && before.row == next.row && before.column == next.column
        val isSame = isSamePlace && before.button == button
        clicks = (clicks + 1).takeIf { isSame && isSoon } ?: 1
        pressedAt = change.uptimeMillis
        pressed = button
        val isUsed = tell(TerminalPointerKind.Press, event, change)
        if (!isUsed) pressed = null
        return isUsed
    }

    private fun release(event: PointerEvent, change: PointerInputChange): Boolean {
        if (pressed == null) return false
        val isUsed = tell(TerminalPointerKind.Release, event, change)
        pressed = null
        return isUsed
    }

    private fun move(event: PointerEvent, change: PointerInputChange): Boolean {
        val kind = TerminalPointerKind.Move.takeIf { pressed == null } ?: TerminalPointerKind.Drag
        return tell(kind, event, change)
    }

    private fun leave(event: PointerEvent, change: PointerInputChange): Boolean =
        pressed == null && tell(TerminalPointerKind.Leave, event, change)

    private fun scroll(event: PointerEvent, change: PointerInputChange): Boolean {
        turned += change.scrollDelta.y * wheelLines
        val lines = turned.toInt()
        turned -= lines
        if (lines != 0) input.scroll(lines = lines, pointer = pointerOf(TerminalPointerKind.Move, event, change))
        return true
    }

    private fun tell(kind: TerminalPointerKind, event: PointerEvent, change: PointerInputChange): Boolean {
        val pointer = pointerOf(kind = kind, event = event, change = change)
        if (kind != TerminalPointerKind.Move) last = pointer
        return input.point(pointer)
    }

    private fun pointerOf(
        kind: TerminalPointerKind,
        event: PointerEvent,
        change: PointerInputChange,
    ): TerminalPointer = pointerAt(kind = kind, position = change.position, modifiers = event.keyboardModifiers)

    private fun pointerAt(
        kind: TerminalPointerKind,
        position: Offset,
        modifiers: PointerKeyboardModifiers,
    ): TerminalPointer {
        val place = position.x / metrics.width
        val column = floor(place).toInt()
        return TerminalPointer(
            kind = kind,
            column = column,
            row = floor(position.y / metrics.height).toInt(),
            position = position,
            isSecondHalf = place - column >= HALF,
            button = pressed,
            clicks = clicks,
            modifiers = modifiers,
        )
    }

    private companion object {
        const val HALF: Float = 0.5f
    }
}
