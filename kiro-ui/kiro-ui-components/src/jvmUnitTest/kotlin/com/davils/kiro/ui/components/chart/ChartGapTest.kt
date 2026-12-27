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

package com.davils.kiro.ui.components.chart

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.pixelsOf
import com.davils.kiro.ui.components.fixture.reducedMotion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe

private const val DESKTOP: String = "Desktop"
private const val TOLERANCE: Float = 0.02f
private const val TOP: Double = 100.0
private const val LARGE: Double = 100_000_000.0
private const val RING: Float = 60f

private val desktop = ChartKey("desktop")
private val config = ChartConfig(listOf(ChartSeries(desktop, DESKTOP)))

private fun series(vararg values: Double): List<ChartPoint> =
    values.mapIndexed { index, value -> ChartPoint(label = "Hour $index", values = mapOf(desktop to value)) }

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.draw(content: @Composable () -> Unit) {
    setContent {
        Themed(reducedMotion) {
            Box(modifier = Modifier.size(width = 300.dp, height = 200.dp)) {
                ChartContainer(config = config, modifier = Modifier.testTag(TAG)) { content() }
            }
        }
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.colored(): Int {
    val map = pixelsOf(TAG)
    val background = map[0, 0]
    val places = List(map.width * map.height) { index -> map[index % map.width, index / map.width] }
    return places.count { color -> color != background }
}

@OptIn(ExperimentalTestApi::class)
private fun colored(content: @Composable () -> Unit): Int {
    var count = 0
    runComposeUiTest {
        draw(content)
        count = colored()
    }
    return count
}

private val kinds: Map<String, @Composable (List<ChartPoint>) -> Unit> = mapOf(
    "a line chart" to { data -> LineChart(data = data) { line(desktop, isDotShown = true) } },
    "an area chart" to { data -> AreaChart(data = data) { area(desktop) } },
    "a bar chart" to { data -> BarChart(data = data) { bar(desktop) } },
    "a stacked bar chart" to { data -> BarChart(data = data, isStacked = true) { bar(desktop) } },
    "a radar chart" to { data -> RadarChart(data = data) { radar(desktop, isDotShown = true) } },
    "a pie chart" to { data -> PieChart(data = data, key = desktop, isLabelShown = true) },
    "a radial chart" to { data -> RadialBarChart(data = data) { radialBar(desktop) } },
)

@OptIn(ExperimentalTestApi::class)
class ChartGapTest : FunSpec({
    context("a value that is not known") {
        kinds.forEach { [name, chart] ->
            test("leaves the rest of $name as it is") {
                colored { chart(series(TOP, Double.NaN, TOP, TOP)) } shouldBeGreaterThan 0
                colored { chart(series(TOP, Double.POSITIVE_INFINITY, TOP, TOP)) } shouldBeGreaterThan 0
            }

            test("is drawn like any other when nothing in $name is known") {
                colored { chart(series(Double.NaN)) } shouldBe colored { chart(series(Double.NEGATIVE_INFINITY)) }
            }
        }

        test("is a gap in a line and not a fall to zero") {
            val falling = colored { LineChart(data = series(TOP, 0.0, TOP)) { line(desktop) } }
            val gapped = colored { LineChart(data = series(TOP, Double.NaN, TOP)) { line(desktop) } }

            gapped shouldBeLessThan falling / 2
        }

        test("shows a dash in the tooltip and in the table") {
            runComposeUiTest {
                draw {
                    BarChart(data = series(Double.NaN)) {
                        tooltip()
                        bar(desktop)
                    }
                }
                onNodeWithTag(TAG).performMouseInput { moveTo(center) }
                waitForIdle()

                onNodeWithText("–").assertExists()
            }
            runComposeUiTest {
                setContent { Themed { ChartTable(config = config, data = series(Double.NaN), label = "Hour") } }

                onNodeWithText("–").assertExists()
            }
        }
    }

    context("a huge value") {
        kinds.forEach { [name, chart] ->
            test("is drawn by $name") {
                colored { chart(series(Double.MAX_VALUE, 1.0)) } shouldBeGreaterThan 0
                colored { chart(series(-Double.MAX_VALUE, Double.MAX_VALUE)) } shouldBeGreaterThan -1
            }
        }
    }

    context("a pie") {
        test("is a full circle for a single value") {
            val halves = colored { PieChart(data = series(1.0, 1.0), key = desktop) }.toFloat()

            listOf(series(TOP), series(TOP, 0.0), series(LARGE, 1.0)).forEach { data ->
                val whole = colored { PieChart(data = data, key = desktop) }
                whole.toFloat() shouldBe (halves plusOrMinus halves * TOLERANCE)
            }
        }

        test("is a full ring with an inner radius") {
            val halves = colored { PieChart(data = series(1.0, 1.0), key = desktop, innerRadius = RING.dp) }.toFloat()
            val whole = colored { PieChart(data = series(TOP), key = desktop, innerRadius = RING.dp) }.toFloat()

            whole shouldBe (halves plusOrMinus halves * TOLERANCE)
            whole.toInt() shouldBeLessThan colored { PieChart(data = series(TOP), key = desktop) }
        }
    }
})
