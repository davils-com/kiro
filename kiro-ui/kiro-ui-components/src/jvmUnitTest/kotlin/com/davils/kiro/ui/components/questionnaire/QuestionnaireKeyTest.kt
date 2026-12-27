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

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.menu.fixture.hold
import com.davils.kiro.ui.components.menu.fixture.press
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize

private const val REPEATS: Int = 20
private const val COUNT: Int = 3
private val questions = List(COUNT) { index ->
    Question(key = QuestionKey("note$index"), kind = QuestionKind.Text)
}

@OptIn(ExperimentalTestApi::class)
class QuestionnaireKeyTest : FunSpec({
    test("Enter that is held moves on by one question") {
        val submitted = mutableListOf<Map<QuestionKey, Answer>>()
        runComposeUiTest {
            setContent {
                Themed {
                    val state = rememberQuestionnaireState(questions[0], questions[1], questions[2])
                    Questionnaire(state = state, onSubmit = { answers -> submitted += answers }) {
                        QuestionnaireProgress()
                        QuestionnaireInput()
                    }
                }
            }

            onNode(hasSetTextAction()).requestFocus()
            hold(key = Key.Enter, repeats = REPEATS)
            onNodeWithText("Question 2 of 3").assertExists()
            submitted.shouldBeEmpty()
            press(key = Key.Enter, times = 2)
        }

        submitted shouldHaveSize 1
    }
})
