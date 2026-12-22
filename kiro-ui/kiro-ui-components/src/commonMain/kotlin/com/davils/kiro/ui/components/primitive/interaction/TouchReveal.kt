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
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Shows actions that wait for a hover to a finger as well, which cannot hover. The first touch of the [area] reveals
 * them, and until then the [guard] keeps a touch from pressing what nobody sees.
 *
 * @since 1.0.0
 */
@DavilsInternal
@Stable
public class TouchReveal {
    /**
     * Whether a finger has touched the [area].
     *
     * @since 1.0.0
     */
    public var isRevealed: Boolean by mutableStateOf(false)
        private set

    /**
     * Marks the element whose touch reveals the actions.
     *
     * @since 1.0.0
     */
    public val area: Modifier = Modifier.pointerInput(this) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Final)
                if (event.isTouch()) isRevealed = true
            }
        }
    }

    /**
     * Keeps a touch away from the actions while they are hidden.
     *
     * @return the modifier of the element that holds the actions.
     * @since 1.0.0
     */
    public fun guard(): Modifier = Modifier.pointerInput(this) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.isTouch() && !isRevealed) event.changes.forEach { change -> change.consume() }
            }
        }
    }

    override fun toString(): String = "TouchReveal(isRevealed=$isRevealed)"
}

private fun PointerEvent.isTouch(): Boolean =
    type == PointerEventType.Press && changes.any { change -> change.type == PointerType.Touch }

/**
 * Remembers a [TouchReveal].
 *
 * @return the reveal.
 * @since 1.0.0
 */
@DavilsInternal
@Composable
public fun rememberTouchReveal(): TouchReveal = remember { TouchReveal() }
