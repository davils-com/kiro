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

package com.davils.kiro.ui.ai.persona

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.meterTheme
import com.davils.kiro.ui.ai.fixture.reducedMotion
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Announcer
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

private const val NAME: String = "Assistant"
private const val BREATHS: Int = 8

@OptIn(ExperimentalTestApi::class)
class PersonaTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their measures and colors from the theme") {
            val style = PersonaStyles.Default.resolve(light)

            style.size shouldBe light.spacing(steps = 16f)
            style.ringWidth shouldBe light.borders.thick
            style.dotSize shouldBe light.spacing(steps = 1.5f)
            style.discColor shouldBe light.colors.accent.soft
            style.ringColor shouldBe light.colors.accent.solid
            style.asleepColor shouldBe light.colors.fill.hover
            style.breathPeriod shouldBe light.motion.durations.long * BREATHS
            style.isAnimated shouldBe true
            PersonaStyles.Default.resolve(reducedMotion).isAnimated shouldBe false
        }

        test("name the persona and its states in the language of the theme") {
            val english = PersonaStyles.Default.resolve(light)
            val german = PersonaStyles.Default.resolve(meterTheme(tag = "de"))

            english.name shouldBe NAME
            english.thinkingText shouldBe "Thinking"
            english.asleepText shouldBe "Asleep"
            german.speakingText shouldBe "Spricht"
        }
    }

    context("persona") {
        test("has the size of its style and says its name and state") {
            runComposeUiTest {
                setContent { Themed { Persona(state = PersonaState.Thinking) } }

                val node = onNodeWithContentDescription(NAME)
                node.assertWidthIsEqualTo(reducedMotion.spacing(steps = 16f))
                node.assertHeightIsEqualTo(reducedMotion.spacing(steps = 16f))
                node.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Thinking"))
            }
        }

        test("says when its state changes, not when it appears") {
            var state by mutableStateOf(PersonaState.Idle)
            val said = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides Announcer { text, _ -> record(text) }) {
                            Persona(state = state)
                        }
                    }
                }

                waitForIdle()
                state = PersonaState.Speaking
                waitForIdle()
            }

            said shouldBe "Speaking"
        }

        test("stays silent while its state stays") {
            val said = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides Announcer { text, _ -> record(text) }) {
                            Persona(state = PersonaState.Listening)
                        }
                    }
                }

                waitForIdle()
            }

            said shouldBe ""
        }

        test("draws its colors and turns quiet while it sleeps") {
            runComposeUiTest {
                var state by mutableStateOf(PersonaState.Idle)
                val style = PersonaStyles.Default.resolve(reducedMotion).copy(
                    discColor = Color.Red,
                    asleepColor = Color.Blue,
                )
                setContent {
                    Themed { Persona(state = state, modifier = Modifier.testTag(TAG), style = style) }
                }

                val awake = pixelsOf(onNodeWithTag(TAG).captureToImage())
                awake shouldContain Color.Red
                awake shouldNotContain Color.Blue
                state = PersonaState.Asleep
                waitForIdle()
                val asleep = pixelsOf(onNodeWithTag(TAG).captureToImage())
                asleep shouldContain Color.Blue
                asleep shouldNotContain Color.Red
            }
        }

        test("shows its dots while it thinks") {
            runComposeUiTest {
                val style = PersonaStyles.Default.resolve(reducedMotion).copy(dotColor = Color.Green)
                setContent {
                    Themed {
                        Persona(state = PersonaState.Thinking, modifier = Modifier.testTag(TAG), style = style)
                    }
                }

                pixelsOf(onNodeWithTag(TAG).captureToImage()) shouldContain Color.Green
            }
        }
    }
})

private fun pixelsOf(image: ImageBitmap): List<Color> {
    val pixels = image.toPixelMap()
    return (0 until pixels.width).flatMap { x -> (0 until pixels.height).map { y -> pixels[x, y] } }
}
