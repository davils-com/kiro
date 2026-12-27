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

package com.davils.kiro.ui.components.chart.cartesian

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private const val LAST: Int = 4

private fun span(isKnown: Boolean): ChartSpan = ChartSpan(start = 0.0, end = 1.0, isKnown = isKnown)

private fun places(vararg known: Boolean): List<List<Int>> {
    val runs = known.map(::span).runs()
    return runs.map { run -> run.map { [index, _] -> index } }
}

class ChartSpanTest : FunSpec({
    context("the runs of a series") {
        test("are its stretches of known values with their places") {
            places(true, true, false, false, true) shouldBe listOf(listOf(0, 1), listOf(LAST))
            places(false, true) shouldBe listOf(listOf(1))
            places(true, true) shouldBe listOf(listOf(0, 1))
        }

        test("are none without a known value") {
            places().shouldBeEmpty()
            places(false, false).shouldBeEmpty()
        }
    }
})
