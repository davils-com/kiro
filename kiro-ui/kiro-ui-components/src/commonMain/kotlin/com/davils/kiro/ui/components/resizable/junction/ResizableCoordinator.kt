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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.LayoutCoordinates
import kotlin.math.abs

@Stable
internal class ResizableCoordinator {
    private var root: LayoutCoordinates? = null
    private val lines = mutableMapOf<HandleActions, Line>()
    private val placed = mutableStateMapOf<HandleActions, HandleSpot>()
    private var apart: Set<Set<HandleActions>> by mutableStateOf(emptySet())
    private var joined: Set<Set<HandleActions>> by mutableStateOf(emptySet())
    private var lead: Set<HandleActions> by mutableStateOf(emptySet())

    var ranges: JunctionRanges by mutableStateOf(JunctionRanges())

    var aimed: Set<HandleActions> by mutableStateOf(emptySet())

    val crossings: List<Crossing>
        get() = crossingsOf(spots = placed.values.toList(), tolerance = ranges.meeting)

    val junctions: List<Junction>
        get() = junctionsOf(crossings = crossings, joined = joined, lead = lead)

    val standing: Set<Set<HandleActions>>
        get() {
            val close = bondsOf(crossings).filter { bond -> abs(bond.distance) <= ranges.joining }
            val allowed = close.map { bond -> bond.lines }.toSet() - apart
            if (placed.keys.all { line -> line.isResting() }) return allowed
            return allowed intersect joined
        }

    fun settle(standing: Set<Set<HandleActions>>) {
        if (joined != standing) joined = standing
    }

    fun follow(junction: Junction) {
        lead = junction.key
    }

    fun free(moved: List<HandleActions>) {
        val others = lines.keys - moved.toSet()
        apart = apart + moved.flatMap { line -> parallelsOf(line = line, others = others) }
    }

    fun part(junction: Junction) {
        apart = apart + pairsOf(junction.columns) + pairsOf(junction.rows)
    }

    fun join(bond: Bond) {
        apart = apart.minusElement(bond.lines)
        bond.line.moveBy(bond.distance)
    }

    fun snapOf(crossing: Crossing, isReachable: (Bond) -> Boolean): Bond? {
        val range = ranges.snapping.takeIf { snapping -> snapping > 0f } ?: return null
        val bonds = crossings.mapNotNull { other -> bondOf(from = crossing, to = other) }
        val near = bonds.filter { bond -> abs(bond.distance) <= range && isReachable(bond) }
        return near.minByOrNull { bond -> abs(bond.distance) }
    }

    fun loosening(actions: HandleActions): HandleActions = actions.copy(
        begin = {
            free(listOf(actions))
            actions.begin()
        },
        nudge = { direction ->
            free(listOf(actions))
            actions.nudge(direction)
        },
    )

    fun anchor(coordinates: LayoutCoordinates) {
        root = coordinates
        refresh()
    }

    fun place(isVerticalLine: Boolean, coordinates: LayoutCoordinates, actions: HandleActions) {
        lines[actions] = Line(isVertical = isVerticalLine, coordinates = coordinates)
        refresh()
    }

    fun remove(actions: HandleActions) {
        lines.remove(actions)
        placed.remove(actions)
        apart = apart.filterNot { pair -> actions in pair }.toSet()
    }

    private fun parallelsOf(line: HandleActions, others: Set<HandleActions>): List<Set<HandleActions>> {
        val isVertical = lines[line]?.isVertical
        val parallels = others.filter { other -> lines[other]?.isVertical == isVertical }
        return parallels.map { other -> setOf(line, other) }
    }

    private fun pairsOf(parallels: List<HandleActions>): List<Set<HandleActions>> =
        parallels.zipWithNext { first, second -> setOf(first, second) }

    private fun refresh() {
        val origin = root?.takeIf { it.isAttached } ?: return
        lines.forEach { (actions, line) -> update(origin = origin, actions = actions, line = line) }
    }

    private fun update(origin: LayoutCoordinates, actions: HandleActions, line: Line) {
        if (!line.coordinates.isAttached) return
        val bounds = origin.localBoundingBoxOf(line.coordinates, clipBounds = false)
        val spot = HandleSpot(isVerticalLine = line.isVertical, bounds = bounds, actions = actions)
        if (placed[actions] != spot) placed[actions] = spot
    }
}
