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

package com.davils.kiro.ui.components.status

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.core.Theme
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds

private const val FRAME: String = "frame"
private const val HALF_PULSE: Long = 400L
private const val PULSE: Long = 800L
private const val PULSES: Int = 4
private const val SIXTH: Int = 6

@OptIn(ExperimentalTestApi::class)
class StatusTest : FunSpec({
    val light = Theme.light()
    val styles = StatusStyles.Default

    context("styles") {
        test("size the dot in steps of the spacing") {
            styles.resolve(light, StatusTone.Neutral, StatusSize.Sm).size shouldBe 8.dp
            styles.resolve(light, StatusTone.Neutral, StatusSize.Default).size shouldBe 10.dp
            styles.resolve(light, StatusTone.Neutral, StatusSize.Lg).size shouldBe 12.dp
        }

        test("color the dot by its tone") {
            val status = light.colors.status
            val expected = mapOf(
                StatusTone.Neutral to light.colors.content.subtle,
                StatusTone.Info to status.info.solid,
                StatusTone.Success to status.success.solid,
                StatusTone.Warning to status.warning.solid,
                StatusTone.Critical to status.critical.solid,
            )

            expected.forEach { (tone, color) ->
                styles.resolve(light, tone, StatusSize.Default).color shouldBe color
            }
        }

        test("pulse for four long durations and rest when the motion is reduced") {
            val style = styles.resolve(light, StatusTone.Success, StatusSize.Default)

            style.shape shouldBe CircleShape
            style.pulseDuration shouldBe light.motion.durations.long * PULSES
            style.isAnimated shouldBe true
            styles.resolve(reducedMotion, StatusTone.Success, StatusSize.Default).isAnimated shouldBe false
        }

        test("refuse a tone and a size without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown, StatusSize.Default) }
            shouldThrow<IllegalArgumentException> { styles.resolve(light, StatusTone.Info, Unknown) }
        }
    }

    context("status") {
        test("shows a changed size, shape and color") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = statusStyle(StatusTone.Info, StatusSize.Default)
                            .copy(size = 24.dp, shape = RectangleShape, color = Color.Red)
                        Status(modifier = Modifier.testTag(TAG), style = changed)
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertWidthIsEqualTo(24.dp)
                node.assertHeightIsEqualTo(24.dp)
                val pixels = node.captureToImage().toPixelMap()
                pixels[0, 0] shouldBe Color.Red
                pixels[pixels.width / 2, pixels.height / 2] shouldBe Color.Red
            }
        }

        test("sends a pulse out of the dot that fades as it grows") {
            runComposeUiTest {
                mainClock.autoAdvance = false
                setContent {
                    Themed {
                        val slow = statusStyle(StatusTone.Critical, StatusSize.Lg)
                            .copy(pulseDuration = PULSE.milliseconds, shape = RectangleShape, pulseScale = 3f)
                        Box(modifier = Modifier.size(60.dp).testTag(FRAME), contentAlignment = Alignment.Center) {
                            Status(modifier = Modifier.testTag(TAG), isPulsing = true, style = slow)
                        }
                    }
                }

                mainClock.advanceTimeBy(HALF_PULSE)
                val frameNode = onNodeWithTag(FRAME)
                val frame = frameNode.captureToImage().toPixelMap()
                val middle = frame.height / 2
                val beside = frame[frame.width / 2 - frame.width / SIXTH, middle]
                val far = frame[2, middle]

                onNodeWithTag(TAG).assertWidthIsEqualTo(12.dp)
                beside.alpha shouldBeGreaterThan 0f
                far.alpha.shouldBe(expected = 0f)
            }
        }

        test("rests when the motion is reduced or the status does not pulse") {
            runComposeUiTest {
                mainClock.autoAdvance = false
                setContent {
                    Themed(theme = reducedMotion) {
                        Box(modifier = Modifier.size(60.dp).testTag(FRAME), contentAlignment = Alignment.Center) {
                            Status(tone = StatusTone.Success, isPulsing = true)
                        }
                    }
                }

                mainClock.advanceTimeBy(HALF_PULSE)
                val frameNode = onNodeWithTag(FRAME)
                val frame = frameNode.captureToImage().toPixelMap()
                val beside = frame[frame.width / 2 - frame.width / SIXTH, frame.height / 2]

                beside.alpha.shouldBe(expected = 0f)
            }
        }
    }
})
