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

package com.davils.kiro.ui.ai.chainofthought

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.reasoningTheme
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.badge.BadgeStyles
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Announcer
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Search
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val SEARCH: String = "Searched the web"
private const val READ: String = "Reading the results"
private const val WRITE: String = "Write the answer"
private const val HOST: String = "kotlinlang.org"

private fun stepsAt(active: Int): List<ThoughtStep> = listOf(SEARCH, READ, WRITE).mapIndexed { index, label ->
    val state = StepState.Done.takeIf { index < active } ?: StepState.Pending.takeIf { index > active }
    ThoughtStep(label = label, state = state ?: StepState.Active)
}

private fun stateOf(text: String): SemanticsMatcher = SemanticsMatcher.expectValue(
    SemanticsProperties.StateDescription,
    text,
)

@OptIn(ExperimentalTestApi::class)
class ChainOfThoughtTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their measures from the controls, the spacing and the borders of the theme") {
            val style = ChainOfThoughtStyles.Default.resolve(light)

            style.iconSize shouldBe light.sizes.sm.icon
            style.textGap shouldBe light.sizes.sm.gap
            style.stepGap shouldBe light.spacing(steps = 3f)
            style.resultGap shouldBe light.spacing(steps = 1.5f)
            style.connector.width shouldBe light.borders.thin
            style.connector.color shouldBe light.colors.stroke.default
            style.activeColor shouldBe light.colors.content.strong
            style.pendingColor shouldBe light.colors.content.subtle
            style.resultBadge shouldBe BadgeStyles.Default.resolve(light, BadgeVariant.Secondary)
        }

        test("are named in the language of the theme") {
            val style = ChainOfThoughtStyles.Default.resolve(light)

            style.title shouldBe "Chain of thought"
            val spoken = listOf(style.doneText, style.activeText, style.pendingText)
            spoken.joinToString(separator = ", ") shouldBe "Done, In progress, Not started"
            ChainOfThoughtStyles.Default.resolve(reasoningTheme(tag = "de")).title shouldBe "Gedankengang"
        }
    }

    context("chain of thought") {
        test("shows its steps with their states, descriptions and results once the header opened them") {
            var isExpanded by mutableStateOf(false)
            runComposeUiTest {
                setContent {
                    Themed {
                        ChainOfThought(
                            steps = listOf(
                                ThoughtStep(
                                    label = SEARCH,
                                    description = "Coroutines and flows",
                                    results = listOf(HOST),
                                    icon = Lucide.Search,
                                ),
                                ThoughtStep(label = READ, state = StepState.Active),
                                ThoughtStep(label = WRITE, state = StepState.Pending),
                            ),
                            expanded = isExpanded,
                            onExpandedChange = { open -> isExpanded = open },
                            picture = { index -> if (index == 1) Text("Chart", modifier = Modifier.testTag(TAG)) },
                        )
                    }
                }

                onNodeWithText("Chain of thought").performClick()
                waitForIdle()
                onNodeWithText(SEARCH).assert(stateOf("Done"))
                onNodeWithText(READ).assert(stateOf("In progress"))
                onNodeWithText(WRITE).assert(stateOf("Not started"))
                onNodeWithText(HOST, useUnmergedTree = true).assertExists()
                onNodeWithTag(TAG, useUnmergedTree = true).assertExists()
            }

            isExpanded shouldBe true
        }

        test("says the step that goes on when it changes") {
            var active by mutableStateOf(0)
            val said = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides Announcer { text, _ -> record(text) }) {
                            ChainOfThought(steps = stepsAt(active), expanded = false, onExpandedChange = {})
                        }
                    }
                }

                waitForIdle()
                active = 1
                waitForIdle()
            }

            said shouldBe READ
        }

        test("shows a changed title and color") {
            runComposeUiTest {
                setContent {
                    Themed {
                        ChainOfThought(
                            steps = stepsAt(active = 1),
                            expanded = true,
                            onExpandedChange = {},
                            style = chainOfThoughtStyle().copy(title = "Steps", doneColor = Color.Red),
                        )
                    }
                }

                onNodeWithText("Steps").assertExists()
                val image = onNodeWithText(SEARCH).captureToImage()
                val pixels = image.toPixelMap()
                val colors = (0 until pixels.width).flatMap { x -> (0 until pixels.height).map { y -> pixels[x, y] } }
                colors.contains(Color.Red) shouldBe true
            }
        }
    }
})
