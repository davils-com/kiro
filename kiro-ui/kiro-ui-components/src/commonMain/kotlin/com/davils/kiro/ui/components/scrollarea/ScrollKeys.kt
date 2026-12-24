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

package com.davils.kiro.ui.components.scrollarea

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.launch

private const val FAR: Int = Int.MAX_VALUE / 2

private val backward: Set<Key> = setOf(Key.DirectionUp, Key.PageUp, Key.MoveHome)

private val forward: Set<Key> = setOf(Key.DirectionDown, Key.PageDown, Key.MoveEnd)

/**
 * Lets the keys scroll a list while the focus is on this element or in it, as far as the list still can: the arrows by
 * [step], Page Up and Page Down by what is in view, Home and End to its start and its end. A key together with
 * Shift, Control, Alt or Command is left alone, and so is one that an element in the list used.
 *
 * @param state the scroll position of the list.
 * @param step how far an arrow scrolls.
 * @return the modifier.
 * @since 1.0.0
 */
@DavilsInternal
@Composable
public fun Modifier.scrollKeys(state: LazyListState, step: Dp): Modifier {
    val pixels = with(LocalDensity.current) { step.toPx() }
    return movedByKeys { event -> state.keyScrollOf(event = event, step = pixels) }
}

/**
 * Returns what a key does to a list that scrolls down: the arrows move it by [step], Page Up and Page Down by what is
 * in view, Home to its start and End to its end.
 *
 * @param event the event of the keyboard.
 * @param step how far an arrow scrolls, in pixels.
 * @param toEnd scrolls to the end.
 * @return the move, or `null` when the event is none of these keys or the list is already there.
 * @since 1.0.0
 */
@DavilsInternal
public fun LazyListState.keyScrollOf(
    event: KeyEvent,
    step: Float,
    toEnd: suspend () -> Unit = { scrollToLast() },
): (suspend () -> Unit)? {
    if (!canFollow(event)) return null
    val page = layoutInfo.viewportSize.height.toFloat()
    val moves = movesOf(step = step, page = page, toStart = { scrollToItem(index = 0) }, toEnd = toEnd)
    return moves[event.key]
}

/**
 * Scrolls to the end of the last item, however tall it is.
 *
 * @since 1.0.0
 */
@DavilsInternal
public suspend fun LazyListState.scrollToLast() {
    val count = layoutInfo.totalItemsCount
    if (count > 0) scrollToItem(index = count - 1, scrollOffset = FAR)
}

@Composable
internal fun Modifier.sideKeys(state: ScrollableState, step: Dp): Modifier {
    val pixels = with(LocalDensity.current) { step.toPx() }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    return movedByKeys { event -> state.sideScrollOf(event = event, step = pixels, isRtl = isRtl) }
}

@Composable
internal fun Modifier.movedByKeys(moveOf: (event: KeyEvent) -> (suspend () -> Unit)?): Modifier {
    val scope = rememberCoroutineScope()
    return onKeyEvent { event ->
        val move = moveOf(event)
        move?.let { action -> scope.launch { action() } }
        move != null
    }
}

internal fun ScrollState.keyScrollOf(event: KeyEvent, step: Float): (suspend () -> Unit)? {
    if (!canFollow(event)) return null
    val page = viewportSize.toFloat()
    val moves = movesOf(step = step, page = page, toStart = { scrollTo(0) }, toEnd = { scrollTo(maxValue) })
    return moves[event.key]
}

internal fun ScrollableState.sideScrollOf(event: KeyEvent, step: Float, isRtl: Boolean): (suspend () -> Unit)? {
    val back = Key.DirectionRight.takeIf { isRtl } ?: Key.DirectionLeft
    val onward = Key.DirectionLeft.takeIf { isRtl } ?: Key.DirectionRight
    val moves: Map<Key, Float> = buildMap {
        if (canScrollBackward) put(key = back, value = -step)
        if (canScrollForward) put(key = onward, value = step)
    }
    val distance = moves[event.key].takeIf { isPlainPress(event) } ?: return null
    return { scrollBy(distance) }
}

private fun ScrollableState.movesOf(
    step: Float,
    page: Float,
    toStart: suspend () -> Unit,
    toEnd: suspend () -> Unit,
): Map<Key, suspend () -> Unit> = mapOf(
    Key.DirectionUp to { scrollBy(value = -step) },
    Key.DirectionDown to { scrollBy(value = step) },
    Key.PageUp to { scrollBy(value = -page) },
    Key.PageDown to { scrollBy(value = page) },
    Key.MoveHome to toStart,
    Key.MoveEnd to toEnd,
)

private fun ScrollableState.canFollow(event: KeyEvent): Boolean {
    val isBack = canScrollBackward && event.key in backward
    val isOnward = canScrollForward && event.key in forward
    return isPlainPress(event) && (isBack || isOnward)
}

private fun isPlainPress(event: KeyEvent): Boolean {
    val held = listOf(event.isShiftPressed, event.isCtrlPressed, event.isAltPressed, event.isMetaPressed)
    return event.type == KeyEventType.KeyDown && held.none { isHeld -> isHeld }
}
