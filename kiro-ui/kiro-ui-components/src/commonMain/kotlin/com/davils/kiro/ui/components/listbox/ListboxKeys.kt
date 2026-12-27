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
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import com.davils.kiro.ui.components.primitive.interaction.isChord

internal class ListboxKeys<T>(
    private val model: ListboxModel<T>,
    private val cursor: ListboxCursor,
    private val selected: Set<T>,
    private val isReversed: Boolean,
    private val onSelect: (Set<T>) -> Unit,
) {
    private val grid: ListboxGrid get() = model.grid

    private val selection: ListboxSelection<T> get() = model.selection

    fun handle(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        return selectAll(event) || move(event) || type(event)
    }

    private fun selectAll(event: KeyEvent): Boolean {
        val isCommand = event.isCtrlPressed || event.isMetaPressed
        val isAll = isCommand && event.key == Key.A && selection.isMultiple
        if (isAll && model.options.isNotEmpty()) onSelect(selection.all(selected))
        return isAll
    }

    private fun move(event: KeyEvent): Boolean {
        val wanted = listboxMoveOf(key = event.key, isGrid = grid.isGrid, isReversed = isReversed)
        val move = wanted?.takeUnless { event.isChord } ?: return false
        val target = grid.target(move = move, current = cursor.focused)
        target?.let { index -> moveTo(target = index, isExtending = event.isShiftPressed && selection.isMultiple) }
        return true
    }

    private fun moveTo(target: Int, isExtending: Boolean) {
        if (isExtending) {
            val anchor = cursor.anchor ?: cursor.focused.coerceAtLeast(minimumValue = 0)
            cursor.anchor = anchor
            onSelect(selection.range(anchor = anchor, target = target, selected = selected))
        }
        if (!isExtending) cursor.anchor = target
        cursor.focus(target)
    }

    private fun type(event: KeyEvent): Boolean {
        val char = event.utf16CodePoint.toChar().takeIf { typed -> typed.isLetterOrDigit() && !event.isChord }
            ?: return false
        cursor.typed += char
        val target = model.typeahead.target(typed = cursor.typed, current = cursor.focused)
        target?.let { index ->
            cursor.anchor = index
            cursor.focus(index)
        }
        return true
    }
}
