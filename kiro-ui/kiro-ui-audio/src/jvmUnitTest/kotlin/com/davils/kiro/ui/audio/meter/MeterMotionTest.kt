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

package com.davils.kiro.ui.audio.meter

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.audio.fixture.Themed
import com.davils.kiro.ui.audio.signal.AudioLevels
import com.davils.kiro.ui.audio.signal.ChannelLevel
import com.davils.kiro.ui.audio.signal.Decibels
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds

private const val FRAME: Long = 16L
private const val QUIET: Float = -60f
private const val SECOND: Long = 1_000L
private const val FEW: Int = 3
private const val MANY: Int = 12
private const val MOST: Float = 0.9f
private const val SMALL: Float = 0.001f

private val red: Color = Color.Red
private val blue: Color = Color.Blue

private fun levelsOf(peak: Float): AudioLevels =
    AudioLevels(listOf(ChannelLevel(peak = Decibels(peak), rms = Decibels(QUIET))))

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.countOf(description: String, color: Color): Int {
    val image = onNodeWithContentDescription(description).captureToImage()
    val pixels = IntArray(image.width * image.height)
    image.readPixels(pixels)
    return pixels.count { pixel -> pixel == color.toArgb() }
}

@OptIn(ExperimentalTestApi::class)
class MeterMotionTest : FunSpec({
    test("a short peak lifts the bar to its level, and the bar falls softly from it") {
        runComposeUiTest {
            var levels by mutableStateOf(levelsOf(QUIET))
            mainClock.autoAdvance = false
            setContent {
                Themed(theme = Theme.light()) {
                    val style = levelMeterStyle()
                    val plain = style.copy(safeColor = red, warningColor = red, dangerColor = red, peakAlpha = 1f)
                    LevelMeter(levels = levels, style = plain)
                }
            }

            fun shown(): Int = countOf(description = "Level meter", color = red)
            val peaks = listOf(-0.4f, -0.1f, -0.3f, 0f)
            val drawn = peaks.map { peak ->
                levels = levelsOf(peak)
                mainClock.advanceTimeBy(FRAME)
                shown()
            }
            levels = levelsOf(QUIET)
            repeat(FEW) { mainClock.advanceTimeBy(FRAME) }
            val falling = shown()
            falling shouldBeGreaterThan 0
            falling shouldBeLessThan drawn.last()
            mainClock.advanceTimeBy(SECOND)
            shown() shouldBe 0
            levels = levelsOf(0f)
            mainClock.advanceTimeBy(SECOND)
            drawn.last() shouldBe shown()
            drawn.first() shouldBeGreaterThan (drawn.last() * MOST).toInt()
        }
    }

    test("a correlation that changes with every frame is followed within the response of the style") {
        runComposeUiTest {
            var correlation by mutableStateOf(0f)
            mainClock.autoAdvance = false
            setContent {
                Themed(theme = Theme.light()) {
                    val style = correlationMeterStyle().copy(positiveColor = blue, response = 160.milliseconds)
                    CorrelationMeter(correlation = correlation, style = style)
                }
            }
            repeat(MANY) { step ->
                correlation = 1f - step * SMALL
                mainClock.advanceTimeBy(FRAME)
            }
            val streamed = countOf(description = "Phase correlation", color = blue)
            mainClock.advanceTimeBy(SECOND)
            val settled = countOf(description = "Phase correlation", color = blue)
            streamed shouldBeInRange (settled * MOST).toInt()..settled
        }
    }
})
