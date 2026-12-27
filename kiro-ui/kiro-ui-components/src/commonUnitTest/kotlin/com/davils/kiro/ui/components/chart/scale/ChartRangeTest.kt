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

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.doubles.shouldBeGreaterThanOrEqual
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe

private const val COUNT: Int = 5
private const val LIMIT: Int = 102

private val rows: List<Pair<Double, Double>> = listOf(
    0.0 to Double.NaN,
    Double.NaN to Double.NaN,
    0.0 to Double.POSITIVE_INFINITY,
    Double.NEGATIVE_INFINITY to 1.0,
    -Double.MAX_VALUE to Double.MAX_VALUE,
    0.0 to Double.MAX_VALUE,
    0.0 to Double.MIN_VALUE,
    0.0 to 1e17,
    -1e17 to 1e-3,
    0.0 to 9_007_199_254_740_993.0,
)

private val highs: List<Double> = listOf(1e17, 305.0, 0.07, 1e-200)

private val written: Map<Double, String> = mapOf(
    1e15 to "1000000000000000",
    -1.5e17 to "-150000000000000000",
    1.5e30 to "1.5E30",
    1e300 to "1E300",
)

class ChartRangeTest : FunSpec({
    context("the ticks of an axis") {
        rows.forEach { [low, high] ->
            test("are few, finite and rising from $low to $high") {
                val ticks = ChartTicks.nice(min = low, max = high, count = COUNT)

                ticks.size shouldBeInRange 2..LIMIT
                ticks.all { tick -> tick.isFinite() } shouldBe true
                ticks.zipWithNext().all { [one, next] -> one < next } shouldBe true
            }
        }

        test("reach over the largest value") {
            highs.forEach { high ->
                ChartTicks.nice(min = 0.0, max = high, count = COUNT).last() shouldBeGreaterThanOrEqual high
            }
        }

        test("stay few when many are asked for") {
            ChartTicks.nice(min = 0.0, max = 1.0, count = Int.MAX_VALUE).size shouldBeInRange 2..LIMIT
        }
    }

    context("a number on an axis") {
        test("is written in full while it is short, and with an exponent beyond") {
            written.forEach { [value, text] -> ChartFormat.number(value) shouldBe text }
        }

        test("is a dash when it is not known") {
            listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).forEach { value ->
                ChartFormat.number(value) shouldBe "–"
            }
        }
    }
})
