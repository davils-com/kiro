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

package com.davils.kiro.ui.ai.subagent

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.RunState
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.reducedMotion
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Announcer
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlin.math.absoluteValue

private const val NAME: String = "Researcher"
private const val TASK: String = "Find the release notes of Ktor 4"
private const val WORK: String = "Read 6 pages"

@OptIn(ExperimentalTestApi::class)
class SubagentTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their card, their line and their state from the theme") {
            val style = SubagentStyles.Default.resolve(light, RunState.AwaitingApproval)
            val size = light.sizes.sm

            style.container shouldBe light.colors.surface.raised
            style.padding shouldBe light.spacing(steps = 3f)
            style.line.color shouldBe light.colors.stroke.default
            style.indent shouldBe (size.icon - light.borders.thin) / 2
            style.linePadding shouldBe size.icon / 2 + size.gap
            style.taskColor shouldBe light.colors.content.subtle
            style.stateLabel shouldBe "Awaiting approval"
            style.stateColor shouldBe light.colors.status.warning.content
            SubagentStyles.Default.resolve(reducedMotion, RunState.Running).stateSpin shouldBe null
        }
    }

    context("subagent") {
        test("shows its task at once and its work behind the line once the header opened it") {
            var isExpanded by mutableStateOf(false)
            runComposeUiTest {
                setContent {
                    Themed {
                        Subagent(
                            name = NAME,
                            task = TASK,
                            state = RunState.Completed,
                            expanded = isExpanded,
                            onExpandedChange = { open -> isExpanded = open },
                        ) {
                            Text(WORK, modifier = Modifier.testTag(TAG))
                        }
                    }
                }

                onNodeWithText(TASK, useUnmergedTree = true).assertExists()
                onNodeWithTag(TAG).assertDoesNotExist()
                onNodeWithText(NAME, useUnmergedTree = true).performClick()
                waitForIdle()
                val style = SubagentStyles.Default.resolve(reducedMotion, RunState.Completed)
                val start = style.padding + style.indent + style.line.width + style.linePadding
                val left = onNodeWithTag(TAG).getBoundsInRoot().left
                (left - start).value.absoluteValue shouldBeLessThan 1f
            }

            isExpanded shouldBe true
        }

        test("leaves out an empty task and says a new state") {
            var state by mutableStateOf(RunState.Running)
            val said = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides Announcer { text, _ -> record(text) }) {
                            Subagent(name = NAME, task = "", state = state, expanded = false, onExpandedChange = {}) {}
                        }
                    }
                }

                waitForIdle()
                state = RunState.Failed
                waitForIdle()
            }

            said shouldBe "Failed"
        }
    }
})
