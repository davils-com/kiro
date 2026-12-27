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

package com.davils.kiro.ui.components.dial

import androidx.compose.ui.input.key.Key
import com.davils.kiro.ui.components.primitive.number.fraction
import com.davils.kiro.ui.components.primitive.number.within
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val HALF: Float = 0.5f

private val stepKeys: Map<Key, Int> = mapOf(
    Key.DirectionUp to 1,
    Key.DirectionRight to 1,
    Key.DirectionDown to -1,
    Key.DirectionLeft to -1,
)

private val pageKeys: Map<Key, Int> = mapOf(Key.PageUp to 1, Key.PageDown to -1)

internal class DialScale(
    val range: ClosedFloatingPointRange<Float>,
    val step: Float,
    val isWrapping: Boolean = false,
) {
    private val span: Float get() = range.endInclusive - range.start

    val last: Float
        get() {
            if (!isWrapping) return range.endInclusive
            return range.start + (ceil(span / step) - 1f) * step
        }

    val steps: Int
        get() {
            val count = ((last - range.start) / step).roundToInt()
            return (count - 1).coerceAtLeast(minimumValue = 0)
        }

    init {
        require(step > 0f && step.isFinite()) { "The step of a dial must be positive and finite." }
        require(span > 0f && span.isFinite()) { "The range of a dial must not be empty." }
    }

    fun snapped(value: Float): Float {
        val known = value.takeIf { it.isFinite() } ?: value.within(range)
        val turned = (range.start + (known - range.start).mod(span)).takeIf { isWrapping } ?: known
        val count = ((turned - range.start) / step).roundToInt()
        val stepped = range.start + count * step
        val first = range.start.takeIf { isWrapping && stepped > last } ?: stepped
        return first.within(range.start..last)
    }

    fun fractionOf(value: Float): Float {
        val fraction = (value - range.start) / span
        return fraction.fraction()
    }

    fun valueAt(fraction: Float): Float = snapped(range.start + fraction * span)

    fun stepped(value: Float, count: Int): Float = snapped(snapped(value) + count * step)

    fun dragged(previous: Float, next: Float): Float {
        if (isWrapping || abs(next - previous) <= HALF) return next
        return 1f.takeIf { previous > HALF } ?: 0f
    }

    fun keyTarget(key: Key, value: Float, largeSteps: Int, isLarge: Boolean): Float? {
        val small = stepKeys[key]?.let { direction -> direction * (largeSteps.takeIf { isLarge } ?: 1) }
        val count = small ?: pageKeys[key]?.times(largeSteps)
        val ends = mapOf(Key.MoveHome to range.start, Key.MoveEnd to last)
        return count?.let { moved -> stepped(value = value, count = moved) } ?: ends[key]
    }

    override fun equals(other: Any?): Boolean = other is DialScale && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    private fun values(): List<Any?> = listOf(range, step, isWrapping)
}
