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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalViewConfiguration
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val pressKeys: Set<Key> = setOf(Key.Enter, Key.NumPadEnter, Key.Spacebar, Key.DirectionCenter)

/**
 * Keeps a press from acting on something else than what was shown when it began, and a second press of a double click
 * from acting on what the first one brought up.
 *
 * @since 1.0.0
 */
@DavilsInternal
@Stable
public class PressGuard internal constructor(
    private var shown: Any?,
    private var isResting: Boolean,
    private val isAbleToRest: Boolean,
) {
    private val presses: MutableMap<Source, Press> = mutableMapOf()

    internal var rests: Int by mutableIntStateOf(0)
        private set

    internal fun show(subject: Any?) {
        if (subject == shown) return
        shown = subject
        rest()
    }

    internal fun press(source: Source) {
        if (source !in presses) presses[source] = Press(subject = shown, isEarly = isResting)
    }

    internal fun release(source: Source) {
        presses -= source
    }

    /**
     * Runs [action] when the press that asks for it began on what is shown now.
     *
     * @param action what the press asks for.
     * @since 1.0.0
     */
    public fun act(action: () -> Unit) {
        val isMeant = !isResting && presses.values.all { press -> press.subject == shown && !press.isEarly }
        presses.clear()
        if (!isMeant) return
        rest()
        action()
    }

    internal fun wake() {
        isResting = false
    }

    private fun rest() {
        if (!isAbleToRest) return
        isResting = true
        rests += 1
    }

    internal enum class Source {
        Pointer,
        Key,
    }

    private class Press(val subject: Any?, val isEarly: Boolean)
}

/**
 * Remembers a [PressGuard] for a control whose meaning changes with [subject].
 *
 * @param subject what a press acts on now.
 * @param canRest whether presses rest for the time of a double click after the subject changed or a press acted.
 * @param isRestingAtFirst whether presses rest from the start, for a control that appears under the pointer.
 * @return the remembered guard.
 * @since 1.0.0
 */
@DavilsInternal
@Composable
public fun rememberPressGuard(subject: Any?, canRest: Boolean = true, isRestingAtFirst: Boolean = false): PressGuard {
    val guard = remember { PressGuard(shown = subject, isResting = isRestingAtFirst, isAbleToRest = canRest) }
    val pause = LocalViewConfiguration.current.doubleTapTimeoutMillis.milliseconds
    SideEffect { guard.show(subject) }
    LaunchedEffect(key1 = guard, key2 = guard.rests) {
        delay(pause)
        guard.wake()
    }
    return guard
}

/**
 * Lets [guard] see the presses on this element before the element handles them.
 *
 * @param guard the guard of the element.
 * @return the modifier that watches the presses.
 * @since 1.0.0
 */
@DavilsInternal
public fun Modifier.guardedBy(guard: PressGuard): Modifier {
    val pressed = pointerInput(guard) { watchPresses(guard) }.onPreviewKeyEvent { event ->
        if (isPress(event)) guard.press(PressGuard.Source.Key)
        false
    }
    return pressed.onFocusChanged { focus -> if (!focus.hasFocus) guard.release(PressGuard.Source.Key) }
}

private fun isPress(event: KeyEvent): Boolean = event.type == KeyEventType.KeyDown && event.key in pressKeys

private suspend fun PointerInputScope.watchPresses(guard: PressGuard) {
    awaitPointerEventScope {
        while (true) {
            val begun = awaitPointerEvent(PointerEventPass.Initial)
            if (begun.changes.any { change -> change.changedToDown() }) guard.press(PressGuard.Source.Pointer)
            val settled = awaitPointerEvent(PointerEventPass.Final)
            if (settled.changes.none { change -> change.pressed }) guard.release(PressGuard.Source.Pointer)
        }
    }
}
