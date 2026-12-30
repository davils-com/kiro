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
package com.davils.kiro.ui.components.docking.drag

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import com.davils.kiro.ui.components.docking.DockItem
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockPlace
import com.davils.kiro.ui.components.docking.layout.DockTarget
import kotlin.math.roundToInt

@Stable
internal class DockDrag(
    private val isDetachable: Boolean,
    private val onMove: (view: String, target: DockTarget, isOpened: Boolean) -> Unit,
) {
    private val areas: MutableList<DropArea> = mutableListOf()

    var layout: DockLayout = DockLayout.EMPTY

    var held: HeldView? by mutableStateOf(null)
        private set

    var pointer: Offset by mutableStateOf(Offset.Unspecified)
        private set

    var drop: Drop? by mutableStateOf(null)
        private set

    fun add(area: DropArea) {
        areas += area
    }

    fun remove(area: DropArea) {
        areas -= area
    }

    fun raise(area: DropArea) {
        if (areas.remove(area)) areas.add(index = 0, element = area)
    }

    fun begin(view: String, item: DockItem) {
        held = HeldView(view = view, item = item)
    }

    fun moveTo(pointer: Offset) {
        val view = held?.view
        if (view == null || !pointer.isSpecified) return
        this.pointer = pointer
        drop = dropAt(pointer = pointer, view = view)?.takeIf { found -> isChange(view = view, drop = found) }
    }

    fun end(isDropped: Boolean) {
        val view = held?.view
        val found = drop
        cancel()
        if (isDropped && view != null && found != null) onMove(view, found.target, found.isOpened)
    }

    fun cancel(): Boolean {
        val isCancelled = held != null
        held = null
        drop = null
        pointer = Offset.Unspecified
        return isCancelled
    }

    override fun toString(): String = "DockDrag(areas=${areas.size}, isHeld=${held != null})"

    private fun areaAt(pointer: Offset): DropArea? {
        val top = areas.firstOrNull { found -> found.holds(pointer) } ?: return null
        val beside = areas.filter { found -> found.isBeside(top) }
        return beside.firstOrNull { found -> found.covers(pointer) } ?: top
    }

    private fun isChange(view: String, drop: Drop): Boolean {
        val moved = layout.move(view = view, target = drop.target)
        val isOpening = drop.isOpened && layout.panelOf(view)?.isOpen == false
        return isOpening || moved != layout
    }

    private fun dropAt(pointer: Offset, view: String): Drop? {
        val area = areaAt(pointer)?.takeIf { found -> found.window == null || layout.rules.isWindowShared }
        val spot = area?.spotAt(pointer = pointer, layout = layout, view = view)
        val outside = Drop(area = null, target = DockTarget.Window(placeOf(pointer)))
        return spot?.let { found -> Drop(area = area, target = found.target, spot = found) }
            ?: outside.takeIf { area == null && isDetachable }
    }

    private fun placeOf(pointer: Offset): DockPlace = DockPlace(x = pointer.x.roundToInt(), y = pointer.y.roundToInt())
}
