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

package com.davils.kiro.ui.media.videocaptions.internal

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.platform.video.caption.CaptionAlign
import com.davils.kiro.platform.video.caption.CaptionPlace

internal class CaptionPlaces private constructor(private val space: IntSize, private val gap: Int) {
    private val taken = mutableListOf<IntRect>()

    private fun wantedOf(place: CaptionPlace, size: IntSize): IntRect {
        val anchor = anchors.getValue(place.align)
        val start = (place.start ?: anchor) * space.width - anchor * size.width
        val lowest = space.height - size.height
        val top = place.top?.let { share -> (share * space.height).toInt() } ?: lowest
        val at = IntOffset(
            x = start.toInt().coerceIn(minimumValue = 0, maximumValue = maxOf(a = space.width - size.width, b = 0)),
            y = minOf(a = top, b = lowest).coerceAtLeast(0),
        )
        return IntRect(offset = at, size = size)
    }

    private fun isHigh(wanted: IntRect): Boolean = wanted.top + wanted.bottom < space.height

    private fun take(place: CaptionPlace, wanted: IntRect): IntOffset {
        val [first, second] = listOf(false, true).sortedBy { isDown -> isDown != isHigh(wanted) }
        val free = freeFrom(wanted = wanted, isDown = first) ?: freeFrom(wanted = wanted, isDown = second)
        val found = free ?: wanted
        val isStacked = place.top == null
        taken += found.takeUnless { isStacked } ?: found.copy(left = 0, right = maxOf(a = space.width, b = found.right))
        return found.topLeft
    }

    private fun freeFrom(wanted: IntRect, isDown: Boolean): IntRect? {
        val places = generateSequence(wanted) { place ->
            val other = taken.firstOrNull { used -> used.overlaps(place) }
            other?.let { used -> place.beside(other = used, isDown = isDown) }
        }
        val free = places.last()
        return free.takeIf { place -> place.top >= 0 && place.bottom <= space.height }
    }

    private fun IntRect.beside(other: IntRect, isDown: Boolean): IntRect {
        val below = (other.bottom + gap).takeIf { isDown }
        return IntRect(offset = IntOffset(x = left, y = below ?: (other.top - gap - height)), size = size)
    }

    companion object {
        private val anchors: Map<CaptionAlign, Float> = mapOf(
            CaptionAlign.Start to 0f,
            CaptionAlign.Center to 0.5f,
            CaptionAlign.End to 1f,
        )

        fun placesOf(captions: List<Pair<CaptionPlace, IntSize>>, space: IntSize, gap: Int): List<IntOffset> {
            val places = CaptionPlaces(space = space, gap = gap)
            val wanted = captions.map { [place, size] -> places.wantedOf(place = place, size = size) }
            val [placed, stacked] = captions.indices.partition { index -> captions[index].first.top != null }
            val [high, low] = placed.partition { index -> places.isHigh(wanted[index]) }
            val order = high + low.asReversed() + stacked.asReversed()
            val found = order.associateWith { index ->
                places.take(place = captions[index].first, wanted = wanted[index])
            }
            return captions.indices.map(found::getValue)
        }
    }
}
