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

package com.davils.kiro.ui.code.primitive

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type

internal fun LazyListState.keyScrollOf(event: KeyEvent, step: Float, toEnd: suspend () -> Unit): (suspend () -> Unit)? {
    if (event.type != KeyEventType.KeyDown) return null
    val viewport = layoutInfo.viewportSize
    val page = viewport.height.toFloat()
    val moves: Map<Key, suspend () -> Unit> = mapOf(
        Key.DirectionUp to { scrollBy(value = -step) },
        Key.DirectionDown to { scrollBy(value = step) },
        Key.PageUp to { scrollBy(value = -page) },
        Key.PageDown to { scrollBy(value = page) },
        Key.MoveHome to { scrollToItem(index = 0) },
        Key.MoveEnd to toEnd,
    )
    return moves[event.key]
}

internal suspend fun LazyListState.scrollToLast() {
    val count = layoutInfo.totalItemsCount
    if (count > 0) scrollToItem(index = count - 1)
}

internal fun isSubmitted(event: KeyEvent, submit: () -> Unit): Boolean {
    val isEnter = event.key == Key.Enter || event.key == Key.NumPadEnter
    if (event.type != KeyEventType.KeyDown || !isEnter) return false
    submit()
    return true
}
