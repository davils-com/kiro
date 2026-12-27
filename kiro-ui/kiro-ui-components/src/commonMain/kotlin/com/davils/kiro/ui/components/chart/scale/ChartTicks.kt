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

package com.davils.kiro.ui.components.chart.scale

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

private const val LARGEST: Double = 1e306
private const val SMALLEST: Double = 1e-300
private const val MAX_INTERVALS: Int = 100

private val steps: List<Double> = listOf(1.0, 2.0, 2.5, 5.0, 10.0)

internal object ChartTicks {
    fun nice(min: Double, max: Double, count: Int): List<Double> {
        val low = minOf(a = finite(min), b = 0.0)
        val high = maxOf(a = finite(max), b = 0.0)
        if (high - low <= SMALLEST) return listOf(0.0, 1.0)
        val rough = (high - low) / (count - 1).coerceIn(minimumValue = 1, maximumValue = MAX_INTERVALS)
        val magnitude = 10.0.pow(floor(log10(rough)))
        val factor = steps.firstOrNull { candidate -> candidate * magnitude >= rough } ?: steps.last()
        val step = factor * magnitude
        val first = floor(low / step).toInt()
        val last = ceil(high / step).toInt()
        return (first..last).map { index ->
            val tick = index * step
            tick.takeIf { index < last } ?: maxOf(a = tick, b = high)
        }
    }

    private fun finite(value: Double): Double {
        val known = value.takeUnless { reading -> reading.isNaN() } ?: 0.0
        return known.coerceIn(minimumValue = -LARGEST, maximumValue = LARGEST)
    }
}
