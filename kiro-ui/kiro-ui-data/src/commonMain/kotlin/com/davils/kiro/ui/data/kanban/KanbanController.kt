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

package com.davils.kiro.ui.data.kanban

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import com.davils.kiro.ui.data.FocusRequesters

@Stable
internal class KanbanController {
    val requesters: FocusRequesters = FocusRequesters()

    private val cards: MutableMap<String, LayoutCoordinates> = mutableMapOf()

    private val bodies: MutableMap<String, LayoutCoordinates> = mutableMapOf()

    private var pending: String? = null

    var board: LayoutCoordinates? = null

    var columns: List<KanbanColumn> = emptyList()

    var style: KanbanStyle? = null

    var onMove: (KanbanMove) -> Unit = {}

    var focused: String? by mutableStateOf(null)

    var refocus: String? by mutableStateOf(null)

    var picked: String? by mutableStateOf(null)

    private var aim: KanbanAim? by mutableStateOf(null)

    var target: KanbanTarget?
        get() = aim?.let { at -> targetOf(at) }
        set(value) {
            aim = value?.let(::aimOf)
        }

    val isAimLost: Boolean get() = aim != null && target == null

    var isDragging: Boolean by mutableStateOf(false)

    var drag: Offset by mutableStateOf(Offset.Zero)

    var message: String by mutableStateOf("")

    fun canFocus(id: String, stop: String?): Boolean = id == pending ?: stop

    fun settle() {
        pending = null
    }

    fun focus(id: String) {
        pending = id
        focused = id
        requesters.focus(id)
    }

    fun placeCard(id: String, coordinates: LayoutCoordinates) {
        cards[id] = coordinates
    }

    fun placeBody(id: String, coordinates: LayoutCoordinates) {
        bodies[id] = coordinates
    }

    fun leaveCard(id: String) {
        if (cards[id]?.isAttached != true) cards -= id
    }

    fun leaveBody(id: String) {
        if (bodies[id]?.isAttached != true) bodies -= id
    }

    fun pointOf(id: String, offset: Offset): Offset {
        val root = board?.takeIf(LayoutCoordinates::isAttached)
        val card = cards[id]?.takeIf(LayoutCoordinates::isAttached)
        val point = card?.let { child -> root?.localPositionOf(sourceCoordinates = child, relativeToSource = offset) }
        return point ?: offset
    }

    fun hits(): KanbanHits {
        val root = board?.takeIf(LayoutCoordinates::isAttached)
        val rects = columns.map { column -> boundsOf(root = root, coordinates = bodies[column.id]) }
        val shown = columns.map { column ->
            val left = column.cards.filter { card -> card.id != picked }
            left.map { card -> boundsOf(root = root, coordinates = cards[card.id]) }
        }
        return KanbanHits(columns = rects, cards = shown)
    }

    private fun aimOf(target: KanbanTarget): KanbanAim? {
        val column = columns.getOrNull(target.column)
        return column?.let { found -> KanbanAim(column = found.id, index = target.index) }
    }

    private fun targetOf(aim: KanbanAim): KanbanTarget? {
        val column = columns.indexOfFirst { candidate -> candidate.id == aim.column }
        return KanbanTarget(column = column, index = aim.index).takeIf { column >= 0 }
    }

    private fun boundsOf(root: LayoutCoordinates?, coordinates: LayoutCoordinates?): Rect {
        val attached = coordinates?.takeIf(LayoutCoordinates::isAttached)
        val bounds = attached?.let { child -> root?.localBoundingBoxOf(sourceCoordinates = child, clipBounds = false) }
        return bounds ?: Rect.Zero
    }
}
