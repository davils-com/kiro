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

package com.davils.kiro.ui.components.menu

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.roving.RovingMove
import com.davils.kiro.ui.components.primitive.roving.rovingMoveOf

private val confirmKeys: Set<Key> = setOf(Key.Enter, Key.NumPadEnter, Key.Spacebar)
private val caretKeys: Set<Key> = setOf(Key.MoveHome, Key.MoveEnd)

internal class MenuKeys(
    private val controller: MenuController,
    isReversed: Boolean,
    private val onCloseAll: () -> Unit,
    private val onCloseSelf: (() -> Unit)?,
    private val isTextInput: Boolean = false,
    private val isLooping: Boolean = true,
) {
    private val openKey: Key = Key.DirectionLeft.takeIf { isReversed } ?: Key.DirectionRight
    private val closeKey: Key = Key.DirectionRight.takeIf { isReversed } ?: Key.DirectionLeft
    private val entries: List<MenuEntry> get() = controller.entries

    fun handle(event: KeyEvent): Boolean {
        val isUp = event.type == KeyEventType.KeyUp
        if (event.type != KeyEventType.KeyDown) return isUp && release(event.key)
        return !event.isChord && isUsed(event)
    }

    private fun isUsed(event: KeyEvent): Boolean =
        move(event.key) || press(event.key) || nest(event.key) || typeahead(event)

    private fun move(key: Key): Boolean {
        val isCaret = isTextInput && key in caretKeys
        val candidate = rovingMoveOf(key = key, orientation = Orientation.Vertical, isReversed = false)
        val move = candidate?.takeUnless { isCaret } ?: return false
        val current = controller.highlighted
        val target = highlightAfter(entries = entries, current = current, move = move)
        controller.highlighted = current.takeIf { isTurning(move = move, from = current, to = target) } ?: target
        return true
    }

    private fun isTurning(move: RovingMove, from: Int?, to: Int?): Boolean {
        if (isLooping || from == null || to == null) return false
        return (move == RovingMove.Next && to <= from) || (move == RovingMove.Previous && to >= from)
    }

    private fun press(key: Key): Boolean {
        val isConfirming = key in confirmKeys && !(isTextInput && key == Key.Spacebar)
        if (!isConfirming) return false
        controller.press.press(key = key, target = controller.highlightedKey)
        return controller.highlighted != null
    }

    private fun release(key: Key): Boolean {
        val target = controller.press.release(key) ?: return false
        val index = controller.highlighted?.takeIf { target == controller.highlightedKey }
        index?.let { pressed -> controller.activate(index = pressed, onCloseAll = onCloseAll) }
        controller.enter()
        return true
    }

    private fun nest(key: Key): Boolean {
        val close = onCloseSelf?.takeIf { key == closeKey }
        close?.invoke()
        val sub = controller.highlighted?.takeIf { key == openKey && entries.getOrNull(it) is MenuEntry.Sub }
        sub?.let { index ->
            controller.open(index)
            controller.enter()
        }
        return close != null || sub != null
    }

    private fun typeahead(event: KeyEvent): Boolean {
        val char =
            event.utf16CodePoint.toChar().takeIf { typed -> !isTextInput && typed.isLetterOrDigit() } ?: return false
        val target = typeaheadTarget(entries = entries, current = controller.highlighted, char = char)
        target?.let { index -> controller.highlighted = index }
        return target != null
    }
}
