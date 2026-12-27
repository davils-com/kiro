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

package com.davils.kiro.ui.ai.speechinput

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.meterTheme
import com.davils.kiro.ui.ai.fixture.reducedMotion
import com.davils.kiro.ui.ai.fixture.rest
import com.davils.kiro.ui.ai.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Announcer
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

private const val START: String = "Start dictation"
private const val STOP: String = "Stop dictation"
private const val PROCESSING: String = "Processing speech"
private const val PERIODS: Int = 5

@OptIn(ExperimentalTestApi::class)
class SpeechInputTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their measures and colors from the theme") {
            val style = SpeechInputStyles.Default.resolve(light)

            style.idle.shape shouldBe CircleShape
            style.listening.shape shouldBe CircleShape
            style.idle.height shouldBe light.sizes.lg.height
            style.ringColor shouldBe light.colors.accent.solid
            style.ringWidth shouldBe light.borders.thick
            style.ringPeriod shouldBe light.motion.durations.long * PERIODS
            style.isAnimated shouldBe true
        }

        test("rest when the motion is reduced") {
            SpeechInputStyles.Default.resolve(reducedMotion).isAnimated shouldBe false
        }

        test("name the states in the language of the theme") {
            val english = SpeechInputStyles.Default.resolve(light)
            val german = SpeechInputStyles.Default.resolve(meterTheme(tag = "de"))

            english.startLabel shouldBe START
            english.stopLabel shouldBe STOP
            english.processingLabel shouldBe PROCESSING
            english.listeningText shouldBe "Listening"
            german.startLabel shouldBe "Diktat starten"
            german.listeningText shouldBe "Hört zu"
        }
    }

    context("speech input") {
        test("asks to start and, once listening, to stop") {
            val toggles = runCountingComposeUiTest { count ->
                var state by mutableStateOf(SpeechInputState.Idle)
                setContent {
                    Themed {
                        SpeechInput(
                            state = state,
                            onToggle = {
                                count()
                                state = SpeechInputState.Listening.takeIf { state == SpeechInputState.Idle }
                                    ?: SpeechInputState.Idle
                            },
                        )
                    }
                }

                onNodeWithContentDescription(START).performClick()
                rest()
                onNodeWithContentDescription(STOP).performClick()
                onNodeWithContentDescription(START).assertIsEnabled()
            }

            toggles shouldBe 2
        }

        test("waits while the caller processes") {
            val toggles = runCountingComposeUiTest { count ->
                setContent { Themed { SpeechInput(state = SpeechInputState.Processing, onToggle = count) } }

                onNodeWithContentDescription(PROCESSING).assertIsNotEnabled()
                onNodeWithContentDescription(PROCESSING).performClick()
            }

            toggles shouldBe 0
        }

        test("cannot be pressed when disabled") {
            runComposeUiTest {
                setContent { Themed { SpeechInput(state = SpeechInputState.Idle, onToggle = {}, enabled = false) } }

                onNodeWithContentDescription(START).assertIsNotEnabled()
            }
        }

        test("says when it starts to listen") {
            var state by mutableStateOf(SpeechInputState.Idle)
            val said = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides Announcer { text, _ -> record(text) }) {
                            SpeechInput(state = state, onToggle = { state = SpeechInputState.Listening })
                        }
                    }
                }

                onNodeWithContentDescription(START).performClick()
                waitForIdle()
            }

            said shouldBe "Listening"
        }

        test("draws a still ring in its color while it listens") {
            runComposeUiTest {
                var state by mutableStateOf(SpeechInputState.Idle)
                setContent {
                    Themed {
                        Box(modifier = Modifier.testTag(TAG).padding(reducedMotion.spacing(steps = 8f))) {
                            SpeechInput(
                                state = state,
                                onToggle = {},
                                style = speechInputStyle().copy(ringColor = Color.Red),
                            )
                        }
                    }
                }

                pixelsOf(onNodeWithTag(TAG).captureToImage()) shouldNotContain Color.Red
                state = SpeechInputState.Listening
                waitForIdle()
                pixelsOf(onNodeWithTag(TAG).captureToImage()) shouldContain Color.Red
            }
        }
    }
})

private fun pixelsOf(image: ImageBitmap): List<Color> {
    val pixels = image.toPixelMap()
    return (0 until pixels.width).flatMap { x -> (0 until pixels.height).map { y -> pixels[x, y] } }
}
