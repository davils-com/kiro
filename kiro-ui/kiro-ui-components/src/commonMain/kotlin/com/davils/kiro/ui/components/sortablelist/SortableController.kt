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

package com.davils.kiro.ui.components.sortablelist

import androidx.compose.ui.input.key.Key
import com.davils.kiro.ui.components.primitive.layout.GlideSlot
import com.davils.kiro.ui.components.primitive.layout.GlideState

private val steps: Map<Key, Int> = mapOf(Key.DirectionUp to -1, Key.DirectionDown to 1)

internal class SortableController(
    private val entries: List<SortableEntry>,
    private val grab: SortableGrab,
    private val glide: GlideState,
    private val style: SortableListStyle,
    private val onMove: (from: Int, to: Int) -> Unit,
) {
    private val order: SortableOrder = SortableOrder(groups = entries.map { entry -> entry.group })

    fun activate(key: Any) {
        val index = indexOf(key)
        val from = indexOf(grab.key)
        val isPlaced = from >= 0 && from != index && order.isShared(first = from, second = index)
        if (isPlaced) return place(from = from, to = index)
        if (from == index) drop()
        if (from != index) pickUp(index)
    }

    fun key(key: Key, row: Any): Boolean {
        val step = steps[key]?.takeIf { row == grab.key }
        step?.let { amount -> step(index = indexOf(row), step = amount) }
        val isCancelled = key == Key.Escape && cancel()
        return step != null || isCancelled
    }

    fun dragStart(key: Any) {
        val index = indexOf(key)
        if (index < 0) return
        grab.isDragged = true
        glide.hold(key)
        pickUp(index)
    }

    fun dragBy(delta: Float) {
        val index = indexOf(grab.key)
        val held = slotOf(index) ?: return
        val bounds = order.bounds(index)
        val first = slotOf(bounds.first) ?: held
        val last = slotOf(bounds.last) ?: held
        glide.drag(delta = delta, range = first.top.toFloat()..(last.bottom - held.height).toFloat())
        val center = glide.heldTop + held.height / 2f
        val isBelow = slotOf(order.stepped(index = index, step = 1))?.let { slot -> center > slot.center } == true
        val isAbove = slotOf(order.stepped(index = index, step = -1))?.let { slot -> center < slot.center } == true
        if (grab.awaited != index && isBelow) follow(index = index, step = 1)
        if (grab.awaited != index && isAbove) follow(index = index, step = -1)
    }

    fun dragEnd() {
        if (!grab.isDragged) return
        grab.isDragged = false
        glide.release(style.glide)
        drop()
    }

    private fun follow(index: Int, step: Int) {
        grab.awaited = index
        step(index = index, step = step)
    }

    private fun pickUp(index: Int) {
        val entry = entries[index]
        val previous = entries.getOrNull(index - 1)?.takeIf { index > order.bounds(index).first }
        grab.take(key = entry.key, origin = index, previous = previous?.key)
        grab.spoken = style.grabbedText(entry.label, order.position(index), order.count(index))
    }

    private fun drop() {
        val index = indexOf(grab.key)
        if (index >= 0) {
            grab.spoken = style.droppedText(entries[index].label, order.position(index), order.count(index))
        }
        grab.clear()
    }

    private fun place(from: Int, to: Int) {
        onMove(from, to)
        grab.spoken = style.droppedText(entries[from].label, order.position(to), order.count(to))
        grab.clear()
    }

    private fun step(index: Int, step: Int) {
        val target = order.stepped(index = index, step = step) ?: return
        onMove(index, target)
        grab.spoken = style.movedText(entries[index].label, order.position(target), order.count(target))
    }

    private fun cancel(): Boolean {
        val index = indexOf(grab.key)
        if (index < 0) return false
        val origin = originOf(index)
        if (origin != index) onMove(index, origin)
        grab.spoken = style.cancelledText(entries[index].label, order.position(origin), order.count(origin))
        grab.clear()
        return true
    }

    private fun originOf(index: Int): Int {
        val bounds = order.bounds(index)
        val before = indexOf(grab.previous)
        val known = (before + 1).takeIf { before < index } ?: before
        val counted = grab.origin.takeIf { grab.previous != null } ?: bounds.first
        val place = known.takeIf { before in bounds } ?: counted
        return place.coerceIn(bounds)
    }

    private fun indexOf(key: Any?): Int = entries.indexOfFirst { entry -> entry.key == key }

    private fun slotOf(index: Int?): GlideSlot? {
        val entry = index?.let(entries::getOrNull) ?: return null
        return glide.slotOf(entry.key)
    }
}
