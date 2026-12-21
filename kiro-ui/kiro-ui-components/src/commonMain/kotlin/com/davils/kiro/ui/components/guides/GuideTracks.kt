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

package com.davils.kiro.ui.components.guides

internal class GuideTracks(length: Float, private val count: Int, private val gap: Float, private val margin: Float) {
    private val track: Float = (length - margin * 2 - gap * (count - 1)) / count.coerceAtLeast(1)

    val lines: List<Float>
        get() {
            val ends = edges().flatMap { edge -> listOf(edge.start, edge.endInclusive) }
            return ends.distinct()
        }

    val gutters: List<ClosedFloatingPointRange<Float>>
        get() {
            if (gap <= 0f) return emptyList()
            return edges().zipWithNext { before, after -> before.endInclusive..after.start }
        }

    private fun edges(): List<ClosedFloatingPointRange<Float>> = List(count.coerceAtLeast(0)) { index ->
        val start = margin + index * (track + gap)
        start..start + track
    }
}
