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

package com.davils.kiro.ui.ai.reasoning

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.reasoningTheme
import com.davils.kiro.ui.ai.fixture.reducedMotion
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Announcer
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.time.Duration.Companion.milliseconds

private const val THINKING: String = "Thinking…"
private const val THOUGHT: String = "Compare the two plans first."
private const val SECONDS: Long = 3L
private const val ELAPSED: Long = 3200L
private const val DONE: String = "Thought for 4 s"

private fun darkestOf(map: PixelMap): Float {
    val opaque = (0 until map.width).flatMap { x -> (0 until map.height).map { y -> map[x, y] } }
    return opaque.filter { color -> color.alpha == 1f }.minOf { color -> color.red }
}

@OptIn(ExperimentalTestApi::class)
class ReasoningTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their measures from the controls and their shimmer from the motion of the theme") {
            val style = ReasoningStyles.Default.resolve(light)

            style.iconSize shouldBe light.sizes.sm.icon
            style.indent shouldBe light.sizes.sm.icon + light.sizes.sm.gap
            style.textColor shouldBe light.colors.content.subtle
            style.shimmerColor shouldBe light.colors.content.strong
            style.shimmerPeriod shouldBe light.motion.durations.long * SECONDS.toInt()
            style.isShimmering shouldBe true
            ReasoningStyles.Default.resolve(reducedMotion).isShimmering shouldBe false
        }

        test("say how long the assistant thought in the language of the theme") {
            val style = ReasoningStyles.Default.resolve(light)

            style.thinking shouldBe THINKING
            style.thoughtFor(SECONDS) shouldBe "Thought for 3 s"
            style.thoughtBriefly shouldBe "Thought for a few seconds"
            ReasoningStyles.Default.resolve(reasoningTheme(tag = "de")).thoughtFor(SECONDS) shouldBe "3 s nachgedacht"
        }
    }

    context("reasoning") {
        test("opens while the assistant thinks, closes when it is done and says how long it took") {
            var isStreaming by mutableStateOf(false)
            var isExpanded by mutableStateOf(false)
            val said = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides Announcer { text, _ -> record(text) }) {
                            Reasoning(
                                text = THOUGHT,
                                isStreaming = isStreaming,
                                expanded = isExpanded,
                                onExpandedChange = { open -> isExpanded = open },
                                duration = ELAPSED.milliseconds,
                            )
                        }
                    }
                }

                onNodeWithText(DONE).assertExists()
                isStreaming = true
                waitForIdle()
                isExpanded shouldBe true
                onNodeWithText(THINKING).assertExists()
                onNodeWithText(THOUGHT).assertExists()
                isStreaming = false
                waitForIdle()
                isExpanded shouldBe false
                onNodeWithText(DONE).assertExists()
            }

            said shouldBe DONE
        }

        test("stays closed when it comes back into view while the assistant still thinks") {
            var isShown by mutableStateOf(true)
            var isExpanded by mutableStateOf(false)
            runComposeUiTest {
                setContent {
                    val holder = rememberSaveableStateHolder()
                    Themed {
                        if (isShown) {
                            holder.SaveableStateProvider(THOUGHT) {
                                Reasoning(
                                    text = THOUGHT,
                                    isStreaming = true,
                                    expanded = isExpanded,
                                    onExpandedChange = { open -> isExpanded = open },
                                )
                            }
                        }
                    }
                }

                waitForIdle()
                isExpanded shouldBe true
                isExpanded = false
                isShown = false
                waitForIdle()
                isShown = true
                waitForIdle()
            }

            isExpanded shouldBe false
        }

        test("shows a changed text and opens from its header") {
            var isExpanded by mutableStateOf(false)
            runComposeUiTest {
                setContent {
                    Themed {
                        Reasoning(
                            text = THOUGHT,
                            isStreaming = false,
                            expanded = isExpanded,
                            onExpandedChange = { open -> isExpanded = open },
                            style = reasoningStyle().copy(thoughtBriefly = "Done"),
                        )
                    }
                }

                onNodeWithText("Done").performClick()
                waitForIdle()
                onNodeWithText(THOUGHT).assertExists()
            }

            isExpanded shouldBe true
        }

        test("turns the color of its header while the assistant thinks") {
            runComposeUiTest {
                mainClock.autoAdvance = false
                setContent {
                    Themed(theme = light) {
                        Reasoning(text = THOUGHT, isStreaming = true, expanded = true, onExpandedChange = {})
                    }
                }

                mainClock.advanceTimeByFrame()
                val label = onNodeWithText(THINKING, useUnmergedTree = true)
                val darkest = darkestOf(label.captureToImage().toPixelMap())
                val period = ReasoningStyles.Default.resolve(light).shimmerPeriod
                mainClock.advanceTimeBy(period.inWholeMilliseconds)
                val darker = darkestOf(label.captureToImage().toPixelMap())

                darker shouldNotBe darkest
            }
        }
    }
})
