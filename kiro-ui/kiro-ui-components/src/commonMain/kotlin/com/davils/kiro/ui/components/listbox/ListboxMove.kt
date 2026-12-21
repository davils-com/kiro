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

package com.davils.kiro.ui.components.listbox

import androidx.compose.ui.input.key.Key

internal enum class ListboxMove {
    Next,
    Previous,
    Above,
    Below,
    First,
    Last,
}

private val listMoves: Map<Key, ListboxMove> = mapOf(
    Key.DirectionUp to ListboxMove.Above,
    Key.DirectionDown to ListboxMove.Below,
    Key.MoveHome to ListboxMove.First,
    Key.MoveEnd to ListboxMove.Last,
)

private val gridMoves: Map<Key, ListboxMove> = mapOf(
    Key.DirectionRight to ListboxMove.Next,
    Key.DirectionLeft to ListboxMove.Previous,
)

private val mirroredMoves: Map<ListboxMove, ListboxMove> = mapOf(
    ListboxMove.Next to ListboxMove.Previous,
    ListboxMove.Previous to ListboxMove.Next,
)

internal fun listboxMoveOf(key: Key, isGrid: Boolean, isReversed: Boolean): ListboxMove? {
    val across = gridMoves[key]?.takeIf { isGrid }
    val mirrored = across?.let { move -> mirroredMoves[move]?.takeIf { isReversed } ?: move }
    return mirrored ?: listMoves[key]
}
