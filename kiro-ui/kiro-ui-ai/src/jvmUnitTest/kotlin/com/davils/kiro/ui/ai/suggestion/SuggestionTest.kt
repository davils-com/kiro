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

package com.davils.kiro.ui.ai.suggestion

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FIRST: String = "Summarize this thread"
private const val SECOND: String = "Draft a reply"
private const val LAST: String = "Translate it into German"
private const val NARROW: Int = 160

private val button: SemanticsMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)

@OptIn(ExperimentalTestApi::class)
class SuggestionTest : FunSpec({
    context("styles") {
        test("take an outlined small button with round ends and gaps of the spacing") {
            val theme = Theme.light()
            val style = SuggestionStyles.Default.resolve(theme)
            val expected = ButtonStyles.Default.resolve(theme, ButtonVariant.Outline, ButtonSize.Sm)

            style.button shouldBe expected.copy(shape = CircleShape)
            style.gap shouldBe theme.spacing(steps = 2f)
            style.padding shouldBe theme.spacing(steps = 1f)
        }
    }

    context("suggestion") {
        test("hands its text back when it is pressed and is a named button") {
            val chosen = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed { Suggestion(suggestion = FIRST, onClick = record) }
                }

                onNodeWithText(FIRST).assert(button)
                onNodeWithText(FIRST).performClick()
            }

            chosen shouldBe FIRST
        }

        test("cannot be pressed while it is disabled") {
            val chosen = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed { Suggestion(suggestion = FIRST, onClick = record, enabled = false) }
                }

                onNodeWithText(FIRST).assertIsNotEnabled()
                onNodeWithText(FIRST).performClick()
            }

            chosen shouldBe ""
        }

        test("shows a content of its own") {
            runComposeUiTest {
                setContent {
                    Themed { Suggestion(suggestion = FIRST, onClick = {}) { Text("Summary") } }
                }

                onNodeWithText("Summary").assertExists()
                onNodeWithText(FIRST).assertDoesNotExist()
            }
        }
    }

    context("suggestions") {
        test("scroll sideways to a pill that does not fit") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Suggestions(modifier = Modifier.width(NARROW.dp)) {
                            listOf(FIRST, SECOND, LAST).forEach { text -> Suggestion(suggestion = text, onClick = {}) }
                        }
                    }
                }

                onNodeWithText(LAST).performScrollTo()
                onNodeWithText(LAST).assertIsDisplayed()
            }
        }

        test("show a changed gap between their pills") {
            val wanted = listOf(theme().spacing(steps = 2f), theme().spacing(steps = 6f))
            val gaps = wanted.map { gap ->
                runRecordingComposeUiTest(initial = 0f) { record ->
                    setContent {
                        Themed {
                            Suggestions(style = suggestionStyle().copy(gap = gap)) {
                                Suggestion(suggestion = FIRST, onClick = {}, modifier = Modifier.testTag(FIRST))
                                Suggestion(suggestion = SECOND, onClick = {}, modifier = Modifier.testTag(SECOND))
                            }
                        }
                    }

                    val first = onNodeWithTag(FIRST).getBoundsInRoot()
                    val second = onNodeWithTag(SECOND).getBoundsInRoot()
                    record((second.left - first.right).value)
                }
            }

            gaps shouldBe wanted.map { gap -> gap.value }
        }
    }
})

private fun theme(): Theme = Theme.light()
