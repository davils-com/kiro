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

package com.davils.kiro.ui.components.numberinput

import androidx.compose.runtime.Immutable
import kotlin.math.pow
import kotlin.math.round

private const val MAX_DECIMALS: Int = 10
private const val TEN: Double = 10.0

/**
 * The numbers a [NumberInput] takes: a range and the step between two neighbors.
 *
 * A number is brought into [range] and onto the nearest step, counted from the start of the range, or from zero when
 * the range has no start.
 *
 * A range whose start lies above its end, or one with an end that is no number, holds no number at all: a [NumberInput]
 * with it shows its value and rests until the range holds one again.
 *
 * @property range the lowest and the highest number; open by default.
 * @property step how far a button or an arrow key changes the number, and the grid a typed number is brought onto.
 * @since 1.0.0
 */
@Immutable
public class NumberScale(
    public val range: ClosedFloatingPointRange<Double> = Double.NEGATIVE_INFINITY..Double.POSITIVE_INFINITY,
    public val step: Double = 1.0,
) {
    internal val isEmpty: Boolean get() = range.isEmpty()

    private val origin: Double get() = range.start.takeIf { start -> start.isFinite() } ?: 0.0

    private val decimals: Int get() = maxOf(a = decimalsOf(step), b = decimalsOf(origin))

    init {
        require(step > 0.0 && step.isFinite()) { "The step of a number scale must be positive and finite." }
    }

    /**
     * Returns a copy of this [NumberScale] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(range: ClosedFloatingPointRange<Double> = this.range, step: Double = this.step): NumberScale =
        NumberScale(range = range, step = step)

    internal fun settled(value: Double): Double {
        if (isEmpty || value.isNaN()) return value
        val steps = round((value - origin) / step)
        val scale = TEN.pow(decimals)
        val snapped = round((origin + steps * step) * scale) / scale
        val known = snapped.takeIf { number -> number.isFinite() } ?: value
        return known.coerceIn(minimumValue = range.start, maximumValue = range.endInclusive) + 0.0
    }

    internal fun stepped(value: Double?, count: Int): Double {
        val base = value?.takeUnless { number -> number.isNaN() } ?: settled(value = 0.0)
        return settled(base + step * count)
    }

    internal fun canStep(value: Double?, count: Int): Boolean =
        !isEmpty && (value == null || stepped(value = value, count = count) != value)

    override fun equals(other: Any?): Boolean = other is NumberScale && range == other.range && step == other.step

    override fun hashCode(): Int = listOf(range, step).hashCode()

    override fun toString(): String = "NumberScale(range=$range, step=$step)"

    private fun decimalsOf(number: Double): Int {
        val written = number.toString().lowercase()
        val exponent = written.substringAfter(delimiter = 'e', missingDelimiterValue = "0").toInt()
        val mantissa = written.substringBefore('e')
        val fraction = mantissa.substringAfter(delimiter = '.', missingDelimiterValue = "").trimEnd('0')
        return (fraction.length - exponent).coerceIn(minimumValue = 0, maximumValue = MAX_DECIMALS)
    }
}
