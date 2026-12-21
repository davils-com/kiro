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

package com.davils.kiro.ui.components.anatomy

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.toOffset
import kotlin.math.roundToInt

internal class AnatomyRegistry {
    private val parts = mutableMapOf<String, Pair<LayoutCoordinates, Alignment>>()
    private val markers = mutableMapOf<Int, LayoutCoordinates>()
    private var areas: List<LayoutCoordinates> = emptyList()
    private var root: LayoutCoordinates? = null

    var version: Int by mutableIntStateOf(0)
        private set

    fun root(coordinates: LayoutCoordinates) {
        root = coordinates
        version += 1
    }

    fun part(key: String, coordinates: LayoutCoordinates, anchor: Alignment) {
        parts[key] = coordinates to anchor
        version += 1
    }

    fun forget(key: String) {
        val _ = parts.remove(key)
        version += 1
    }

    fun marker(index: Int, coordinates: LayoutCoordinates) {
        markers[index] = coordinates
        version += 1
    }

    fun area(coordinates: LayoutCoordinates) {
        areas = areas.filter { area -> area.isAttached && area !== coordinates } + coordinates
        version += 1
    }

    fun anchorOf(key: String, direction: LayoutDirection): Offset? {
        val (coordinates, anchor) = parts[key] ?: return null
        return boundsOf(coordinates)?.let { bounds ->
            val space = IntSize(width = bounds.width.roundToInt(), height = bounds.height.roundToInt())
            val inside = anchor.align(size = IntSize.Zero, space = space, layoutDirection = direction)
            bounds.topLeft + inside.toOffset()
        }
    }

    fun markerOf(index: Int): Rect? = markers[index]?.let(::boundsOf)

    fun lane(): ClosedFloatingPointRange<Float>? {
        val bounds = areas.mapNotNull(::boundsOf)
        val start = bounds.minOfOrNull { area -> area.right } ?: return null
        val end = bounds.maxOf { area -> area.left }
        return start..maxOf(a = start, b = end)
    }

    private fun boundsOf(coordinates: LayoutCoordinates): Rect? {
        val origin = root?.takeIf { found -> found.isAttached && coordinates.isAttached } ?: return null
        return origin.localBoundingBoxOf(sourceCoordinates = coordinates, clipBounds = false)
    }
}
