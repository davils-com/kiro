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

package com.davils.kiro.ui.ai.tool

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.RunState
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.reasoningTheme
import com.davils.kiro.ui.ai.fixture.reducedMotion
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
import com.davils.kiro.ui.components.codeblock.CodeBlockStyles
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Announcer
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.lucide.CircleX
import com.davils.kiro.ui.icons.lucide.LoaderCircle
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val NAME: String = "search_docs"
private const val INPUT: String = """{"query": "retry policy"}"""
private const val OUTPUT: String = "3 pages found"
private const val FAILURE: String = "Timeout after 30 s"
private const val PARAMETERS: String = "Parameters"

@OptIn(ExperimentalTestApi::class)
class ToolTest : FunSpec({
    val light = Theme.light()
    val styles = ToolStyles.Default

    context("styles") {
        test("take their card from the surfaces, the radii and the spacing of the theme") {
            val style = styles.resolve(light, RunState.Completed)

            style.container shouldBe light.colors.surface.raised
            style.border.color shouldBe light.colors.stroke.hairline
            style.padding shouldBe light.spacing(steps = 3f)
            style.iconSize shouldBe light.sizes.sm.icon
            style.labelGap shouldBe light.sizes.sm.gap
            val codes = CodeBlockStyles.Default
            style.code shouldBe codes.resolve(light, CodeBlockVariant.Default, CodeBlockSize.Sm)
            style.errorCode shouldBe codes.resolve(light, CodeBlockVariant.Destructive, CodeBlockSize.Sm)
        }

        test("show each state in its own color and turn only a running call") {
            val status = light.colors.status
            val labels = RunState.entries.map { state -> styles.resolve(light, state).stateLabel }

            labels.joinToString(separator = ", ") shouldBe "Pending, Running, Awaiting approval, Completed, Failed"
            styles.resolve(light, RunState.Completed).stateColor shouldBe status.success.content
            styles.resolve(light, RunState.AwaitingApproval).stateColor shouldBe status.warning.content
            styles.resolve(light, RunState.Failed).stateIcon shouldBe Lucide.CircleX
            styles.resolve(light, RunState.Running).stateIcon shouldBe Lucide.LoaderCircle
            styles.resolve(light, RunState.Running).stateSpin.shouldNotBeNull()
            styles.resolve(reducedMotion, RunState.Running).stateSpin.shouldBeNull()
            styles.resolve(light, RunState.Pending).stateSpin.shouldBeNull()
        }

        test("are named in the language of the theme") {
            val german = styles.resolve(reasoningTheme(tag = "de"), RunState.Failed)

            german.stateLabel shouldBe "Fehlgeschlagen"
            german.parametersLabel shouldBe "Parameter"
            german.errorLabel shouldBe "Fehler"
        }
    }

    context("tool") {
        test("shows the input and the output of the call once the header opened them") {
            var isExpanded by mutableStateOf(false)
            runComposeUiTest {
                setContent {
                    Themed {
                        Tool(
                            name = NAME,
                            state = RunState.Completed,
                            expanded = isExpanded,
                            onExpandedChange = { open -> isExpanded = open },
                            call = ToolCall(input = INPUT, output = OUTPUT),
                        )
                    }
                }

                onNodeWithText("Completed", useUnmergedTree = true).assertExists()
                onNodeWithText(PARAMETERS).assertDoesNotExist()
                onNodeWithText(NAME).performClick()
                waitForIdle()
                onNodeWithText(PARAMETERS).assertExists()
                onNodeWithText(INPUT, useUnmergedTree = true).assertExists()
                onNodeWithText(OUTPUT, useUnmergedTree = true).assertExists()
                onNodeWithText("Error").assertDoesNotExist()
            }

            isExpanded shouldBe true
        }

        test("shows the error of a failed call under a changed heading") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Tool(
                            name = NAME,
                            state = RunState.Failed,
                            expanded = true,
                            onExpandedChange = {},
                            call = ToolCall(error = FAILURE),
                            style = toolStyle(RunState.Failed).copy(errorLabel = "Problem"),
                        )
                    }
                }

                onNodeWithText("Problem").assertExists()
                onNodeWithText(FAILURE, useUnmergedTree = true).assertExists()
                onNodeWithText(PARAMETERS).assertDoesNotExist()
            }
        }

        test("says a new state") {
            var state by mutableStateOf(RunState.Running)
            val said = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides Announcer { text, _ -> record(text) }) {
                            Tool(name = NAME, state = state, expanded = false, onExpandedChange = {})
                        }
                    }
                }

                waitForIdle()
                state = RunState.Completed
                waitForIdle()
            }

            said shouldBe "Completed"
        }

        test("turns its icon while the call runs") {
            runComposeUiTest {
                mainClock.autoAdvance = false
                setContent {
                    Themed(theme = light) {
                        Tool(name = NAME, state = RunState.Running, expanded = false, onExpandedChange = {})
                    }
                }

                val spin = styles.resolve(light, RunState.Running).stateSpin
                mainClock.advanceTimeBy(spin?.inWholeMilliseconds ?: 0L)
                onNodeWithText(NAME).assertExists()
            }
        }
    }
})
