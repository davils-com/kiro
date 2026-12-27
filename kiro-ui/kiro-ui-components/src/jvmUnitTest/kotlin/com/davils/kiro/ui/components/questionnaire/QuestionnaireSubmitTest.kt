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

package com.davils.kiro.ui.components.questionnaire

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.menu.fixture.hold
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

private const val SHORTCUT: Char = '1'
private const val NEXT: String = "Next"
private const val SUBMIT: String = "Submit"
private const val PRESSES: Int = 5
private const val CHOICE: String = "first"
private val site = QuestionKey("site")
private val shift = QuestionKey("shift")
private val note = QuestionKey("note")

private fun report(keys: List<QuestionKey>, kind: QuestionKind = QuestionKind.Text): QuestionnaireState =
    QuestionnaireState(keys.map { key -> Question(key = key, kind = kind) })

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.show(state: QuestionnaireState): List<Map<QuestionKey, Answer>> {
    val sent = mutableListOf<Map<QuestionKey, Answer>>()
    setContent {
        Themed {
            Questionnaire(state = state, onSubmit = { answers -> sent += answers }) {
                state.questions.forEach { question ->
                    QuestionnaireItem(question.key) {
                        QuestionnaireTitle(question.key.value)
                        if (question.kind == QuestionKind.Text) QuestionnaireInput(modifier = Modifier.testTag(TAG))
                        if (question.kind != QuestionKind.Text) {
                            QuestionnaireChoices {
                                QuestionnaireChoice(value = CHOICE, shortcut = SHORTCUT) { Text(CHOICE) }
                            }
                        }
                    }
                }
                QuestionnaireActions {
                    QuestionnaireNext()
                    QuestionnaireSubmit()
                }
            }
        }
    }
    waitForIdle()
    return sent
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.clickTwice(label: String) {
    val place = onNodeWithText(label).fetchSemanticsNode().boundsInRoot.center
    onRoot().performMouseInput { doubleClick(place) }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class QuestionnaireSubmitTest : FunSpec({
    context("the submission") {
        test("comes once while Enter is held in the last field") {
            runComposeUiTest {
                val sent = show(report(listOf(note)))
                onNodeWithTag(TAG).requestFocus()

                hold(key = Key.Enter, repeats = PRESSES)
                waitForIdle()

                sent shouldHaveSize 1
            }
        }

        test("comes once for a double click") {
            runComposeUiTest {
                val sent = show(report(listOf(note)))

                clickTwice(SUBMIT)

                sent shouldHaveSize 1
                onNodeWithText(SUBMIT).assertIsNotEnabled()
            }
        }

        test("comes again after an answer changed") {
            runComposeUiTest {
                val state = report(listOf(note))
                val sent = show(state)
                onNodeWithText(SUBMIT).performClick()

                onNodeWithTag(TAG).performTextInput("Pump 4 leaks")
                onNodeWithText(SUBMIT).performClick()
                waitForIdle()

                sent shouldHaveSize 2
                sent.last()[note] shouldBe Answer.Text("Pump 4 leaks")
            }
        }
    }

    context("a double click on the button of a step") {
        test("moves on by one question") {
            runComposeUiTest {
                val state = report(listOf(site, shift, note))
                val _ = show(state)

                clickTwice(NEXT)

                state.index shouldBe 1
            }
        }

        test("does not submit when the last question takes the place") {
            runComposeUiTest {
                val state = report(listOf(site, note))
                val sent = show(state)

                clickTwice(NEXT)

                state.index shouldBe 1
                sent.shouldBeEmpty()
            }
        }
    }

    context("a held shortcut") {
        test("toggles its choice once") {
            runComposeUiTest {
                val state = report(listOf(shift), kind = QuestionKind.Multiple)
                val _ = show(state)
                onNodeWithText(CHOICE).requestFocus()

                hold(key = Key.One, repeats = 2, codePoint = SHORTCUT.code)
                waitForIdle()

                state.isSelected(CHOICE) shouldBe true
            }
        }
    }
})
