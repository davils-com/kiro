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

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import com.davils.kiro.ui.components.menu.intent.MenuPointer
import com.davils.kiro.ui.components.primitive.item.ItemKey
import com.davils.kiro.ui.components.primitive.item.ItemPlace
import com.davils.kiro.ui.components.primitive.item.KeyPress
import com.davils.kiro.ui.components.primitive.item.itemKeysOf

@Stable
internal class MenuController {
    private val marked = ItemPlace()
    private val opened = ItemPlace()
    private val wanted = ItemPlace()
    private val waiting = ItemPlace()
    private val hovered = ItemPlace()

    val pointer = MenuPointer()
    val press = KeyPress()

    var entries: List<MenuEntry> = emptyList()
        private set

    var keys: List<ItemKey> = emptyList()
        private set

    var isPointed: Boolean by mutableStateOf(false)
        private set

    var isSpent: Boolean by mutableStateOf(false)
        private set

    var isEntered: Boolean by mutableStateOf(false)
        private set

    var highlighted: Int?
        get() = marked.index
        set(value) {
            isPointed = false
            marked.index = value
            wanted.index = opened.index
            pointer.rest()
        }

    val highlightedKey: ItemKey? get() = marked.key

    val openSub: Int? get() = opened.index

    val wantedSub: Int? get() = wanted.index

    val deferred: Int? get() = waiting.index

    fun bind(entries: List<MenuEntry>) {
        val current = itemKeysOf(entries.map { entry -> entry.identity })
        if (keys.isNotEmpty() && current != keys) pointer.rest()
        this.entries = entries
        keys = current
        listOf(marked, waiting, hovered).forEach { place -> place.bind(current) }
        listOf(opened, wanted).forEach { place -> place.bind(keys = current, isKept = ::isOpenable) }
    }

    fun activate(index: Int, onCloseAll: () -> Unit) {
        val entry = entries.getOrNull(index) as? MenuEntry.Interactive ?: return
        if (!entry.isEnabled || isSpent) return
        when (entry) {
            is MenuEntry.Action -> {
                entry.onClick()
                finish(onCloseAll)
            }

            is MenuEntry.Check -> {
                entry.onCheckedChange(!entry.isChecked)
                if (entry.isClosing) finish(onCloseAll)
            }

            is MenuEntry.Radio -> {
                entry.onSelect()
                if (entry.isClosing) finish(onCloseAll)
            }

            is MenuEntry.Sub -> {
                open(index)
            }
        }
    }

    fun renew() {
        isSpent = false
    }

    fun startAt(index: Int?) {
        renew()
        highlighted = index
        pointer.awaitFirst()
    }

    fun hover(index: Int) {
        hovered.index = index
        if (pointer.isResting) return
        val isElsewhere = opened.index.let { sub -> sub != null && sub != index }
        if (isElsewhere && pointer.isHeadingForSub) {
            waiting.index = index
            return
        }
        waiting.index = null
        point(index)
    }

    fun leave(index: Int) {
        listOf(hovered, waiting).forEach { place -> place.take(index = index, isTaken = false) }
    }

    fun track(point: Offset) {
        val hasRested = pointer.isResting
        pointer.moveTo(point = point, isOverSub = highlighted != null && highlighted == openSub && deferred == null)
        val next = deferred.takeUnless { pointer.isHeadingForSub } ?: hovered.index.takeIf { hasRested }
        next?.let(::hover)
    }

    fun release() {
        val index = deferred ?: return
        pointer.turnAway()
        hover(index)
    }

    fun settle() {
        if (opened.index != wanted.index) isEntered = false
        opened.index = wanted.index
    }

    fun open(index: Int) {
        isEntered = false
        wanted.index = index
        opened.index = index
    }

    fun enter() {
        isEntered = opened.index != null
    }

    fun close() {
        isEntered = false
        listOf(wanted, opened, waiting).forEach { place -> place.index = null }
        pointer.subBounds = null
    }

    fun fold() {
        close()
        pointer.rest()
    }

    fun reset() {
        renew()
        close()
        highlighted = null
        press.clear()
        pointer.reset()
    }

    private fun finish(onCloseAll: () -> Unit) {
        isSpent = true
        onCloseAll()
    }

    private fun point(index: Int) {
        marked.index = index
        isPointed = true
        wanted.index = index.takeIf(::isOpenable)
    }

    private fun isOpenable(index: Int): Boolean {
        val entry = entries.getOrNull(index)
        return entry is MenuEntry.Sub && entry.isEnabled
    }
}
