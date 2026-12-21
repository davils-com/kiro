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

package com.davils.kiro.ui.components.timer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.announcing
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds

private const val OTHER: String = "other"
private const val HALFWAY: Long = 2_500L
private const val PAST_END: Long = 4_000L
private const val SECOND: Long = 1_000L
private const val MINUTES: Long = 5L

@OptIn(ExperimentalTestApi::class)
class TimerTest : FunSpec({
    val light = Theme.light()
    val styles = TimerStyles.Default

    context("styles") {
        test("derive the timer from the tokens of the theme") {
            val style = styles.resolve(light, TimerSize.Default)

            style.gap shouldBe light.spacing(steps = 5f)
            styles.resolve(light, TimerSize.Sm).gap shouldBe light.spacing(steps = 3f)
            styles.resolve(light, TimerSize.Lg).gap shouldBe light.spacing(steps = 8f)
            style.labelGap shouldBe light.spacing(steps = 0.5f)
            style.alignment shouldBe Alignment.Start
            style.valueStyle.fontSize shouldBe light.typography.scale.xl3.fontSize
            styles.resolve(light, TimerSize.Sm).valueStyle.fontSize shouldBe light.typography.scale.xl.fontSize
            styles.resolve(light, TimerSize.Lg).valueStyle.fontSize shouldBe light.typography.scale.xl5.fontSize
            style.valueColor shouldBe light.colors.content.strong
            style.labelStyle.fontSize shouldBe light.typography.scale.xs.fontSize
            style.labelColor shouldBe light.colors.content.subtle
        }

        test("write and label the units in English for a theme without a language") {
            val style = styles.resolve(light, TimerSize.Default)

            style.digits(TimerUnit.Minutes, MINUTES) shouldBe "05"
            style.label(TimerUnit.Seconds) shouldBe "Seconds"
            style.description(mapOf(TimerUnit.Minutes to MINUTES)) shouldBe "5 Minutes"
            style.completeText shouldBe "Time is up"
        }

        test("refuse a size without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown) }
        }
    }

    context("timer") {
        test("counts a countdown down with the frames, ticks every second and ends once") {
            val events = runLoggingComposeUiTest<String> { log ->
                mainClock.autoAdvance = false
                setContent {
                    Themed {
                        val state = rememberTimerState(
                            duration = 3.seconds,
                            isInitiallyRunning = true,
                            onTick = { time -> log("tick ${time.isPositive()}") },
                            onComplete = { log("complete") },
                        )
                        Timer(state = state, modifier = Modifier.testTag(TAG))
                    }
                }

                onNodeWithTag(TAG).assertContentDescriptionEquals("0 Hours, 0 Minutes, 3 Seconds")
                mainClock.advanceTimeBy(HALFWAY)
                onNodeWithTag(TAG).assertContentDescriptionEquals("0 Hours, 0 Minutes, 1 Seconds")
                mainClock.advanceTimeBy(PAST_END)
                onNodeWithTag(TAG).assertContentDescriptionEquals("0 Hours, 0 Minutes, 0 Seconds")
            }

            events.joinToString(separator = ", ") shouldBe "tick true, tick true, tick false, complete"
        }

        test("says the end of a countdown once and not the time while it runs") {
            announcing(
                content = {
                    val state = rememberTimerState(duration = 1.seconds, isInitiallyRunning = true)
                    Timer(state = state)
                },
            ) { announcer ->
                mainClock.autoAdvance = false
                mainClock.advanceTimeBy(HALFWAY)
                mainClock.advanceTimeBy(HALFWAY)

                announcer.announcements.map { said -> said.first } shouldBe listOf("Time is up")
            }
        }

        test("counts a stopwatch up, stands still while it is paused and starts anew after a reset") {
            runComposeUiTest {
                val holder = mutableListOf<TimerState>()
                mainClock.autoAdvance = false
                setContent {
                    Themed {
                        val state = rememberTimerState()
                        holder += state
                        Timer(
                            state = state,
                            modifier = Modifier.testTag(TAG),
                            units = listOf(TimerUnit.Seconds, TimerUnit.Minutes),
                        )
                    }
                }
                val state = holder.first()

                mainClock.advanceTimeBy(HALFWAY)
                onNodeWithTag(TAG).assertContentDescriptionEquals("0 Minutes, 0 Seconds")
                state.start()
                mainClock.advanceTimeBy(HALFWAY)
                onNodeWithTag(TAG).assertContentDescriptionEquals("0 Minutes, 2 Seconds")
                state.pause()
                mainClock.advanceTimeBy(PAST_END)
                onNodeWithTag(TAG).assertContentDescriptionEquals("0 Minutes, 2 Seconds")
                state.resume()
                mainClock.advanceTimeBy(SECOND)
                onNodeWithTag(TAG).assertContentDescriptionEquals("0 Minutes, 3 Seconds")
                state.reset()
                mainClock.advanceTimeBy(SECOND)
                onNodeWithTag(TAG).assertContentDescriptionEquals("0 Minutes, 0 Seconds")
            }
        }

        test("draws a changed style: the space between the units and their labels") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val state = rememberTimerState(duration = 90.seconds)
                        Column {
                            Timer(state = state, modifier = Modifier.testTag(TAG))
                            Timer(
                                state = state,
                                modifier = Modifier.testTag(OTHER),
                                style = timerStyle().copy(gap = 40.dp, completeText = "Done"),
                            )
                        }
                    }
                }

                val usual = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
                val wide = onNodeWithTag(OTHER).getUnclippedBoundsInRoot()
                val added = wide.width - usual.width
                added shouldBe 40.dp
                onNodeWithTag(TAG).assertContentDescriptionEquals("0 Hours, 1 Minutes, 30 Seconds")
            }
        }

        test("takes another segment") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Timer(
                            state = rememberTimerState(duration = 90.seconds),
                            modifier = Modifier.testTag(TAG),
                            segment = { _, _ -> Box(modifier = Modifier.size(10.dp)) },
                        )
                    }
                }

                onNodeWithTag(TAG).assertWidthIsEqualTo(70.dp)
                onNodeWithText("Seconds").assertDoesNotExist()
            }
        }
    }
})
