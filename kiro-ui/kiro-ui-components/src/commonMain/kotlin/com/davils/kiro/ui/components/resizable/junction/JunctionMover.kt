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

package com.davils.kiro.ui.components.resizable.junction

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.withSign

private const val SLACK: Float = 0.01f
private const val HALF_PIXEL: Float = 0.5f

@Stable
internal class JunctionMover(private val coordinator: ResizableCoordinator) {
    private var held: Junction? = null
    private var total: Offset = Offset.Zero

    fun begin(junction: Junction) {
        release()
        total = Offset.Zero
        held = junction
        coordinator.follow(junction)
        coordinator.free(junction.lines)
        junction.lines.forEach { line -> line.begin() }
    }

    fun drag(amount: Offset) {
        val junction = held ?: return
        total += amount
        dragAll(lines = junction.columns, pixels = total.x)
        dragAll(lines = junction.rows, pixels = total.y)
        val snap = snapOf(junction = junction, moved = total)
        coordinator.aimed = snap?.run { lines + junction.lines }.orEmpty()
    }

    fun end() {
        val snap = held?.let { junction -> snapOf(junction = junction, moved = total) }
        release()
        snap?.let(coordinator::join)
    }

    fun release() {
        val lines = held?.lines.orEmpty()
        lines.forEach { line -> line.end() }
        held = null
        coordinator.aimed = emptySet()
    }

    fun nudge(junction: Junction, direction: Offset) {
        coordinator.follow(junction)
        coordinator.free(junction.lines)
        nudgeAll(lines = junction.columns, direction = direction.x)
        nudgeAll(lines = junction.rows, direction = direction.y)
    }

    fun canToggle(junction: Junction): Boolean = junction.isJoined || snapOf(junction = junction) != null

    fun toggle(junction: Junction) {
        if (junction.isJoined) {
            part(junction)
            return
        }
        join(junction)
    }

    fun join(junction: Junction) {
        val snap = snapOf(junction = junction) ?: return
        coordinator.follow(junction)
        coordinator.join(snap)
    }

    fun part(junction: Junction) {
        coordinator.follow(junction)
        coordinator.part(junction)
    }

    private fun snapOf(junction: Junction, moved: Offset = Offset.Zero): Bond? {
        val candidates = coordinator.crossings.takeUnless { junction.isJoined }.orEmpty()
        val crossing = candidates.firstOrNull { candidate -> candidate.lines == junction.key } ?: return null
        val reached = Offset(
            x = crossing.column.actions.reachOf(moved.x),
            y = crossing.row.actions.reachOf(moved.y),
        )
        return coordinator.snapOf(crossing.copy(point = junction.point + reached)) { bond ->
            val start = reached.x.takeIf { bond.line == crossing.column.actions } ?: reached.y
            val target = start + bond.distance
            abs(bond.line.reachOf(target) - target) <= HALF_PIXEL
        }
    }

    private fun dragAll(lines: List<HandleActions>, pixels: Float) {
        val distance = pixels.takeIf { lines.size == 1 } ?: commonOf(lines = lines, pixels = pixels)
        lines.forEach { line -> line.dragTo(distance) }
    }

    private fun nudgeAll(lines: List<HandleActions>, direction: Float) {
        if (direction == 0f) return
        if (lines.size == 1) {
            lines.forEach { line -> line.nudge(direction) }
            return
        }
        val step = lines.minOf { line -> line.step() }
        val distance = commonOf(lines = lines, pixels = step * direction)
        lines.forEach { line -> line.moveBy(distance) }
    }

    private fun commonOf(lines: List<HandleActions>, pixels: Float): Float {
        val whole = pixels.roundToInt().toFloat()
        val least = lines.minOf { line -> abs(line.reachOf(whole)) }
        return floor(least + SLACK).withSign(whole)
    }
}
