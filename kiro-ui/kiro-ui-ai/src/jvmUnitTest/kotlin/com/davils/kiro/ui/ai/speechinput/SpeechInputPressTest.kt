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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.centerOf
import com.davils.kiro.ui.ai.fixture.doubleClickAt
import com.davils.kiro.ui.ai.fixture.pressAt
import com.davils.kiro.ui.ai.fixture.release
import com.davils.kiro.ui.ai.fixture.runCountingComposeUiTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val STOP: String = "Stop dictation"

@OptIn(ExperimentalTestApi::class)
class SpeechInputPressTest : FunSpec({
    test("a press on stop does not start listening again when it ends before the release") {
        val toggles = runCountingComposeUiTest { count ->
            var state by mutableStateOf(SpeechInputState.Listening)
            setContent { Themed { SpeechInput(state = state, onToggle = count) } }

            pressAt(centerOf(onNodeWithContentDescription(STOP)))
            state = SpeechInputState.Idle
            release()
        }

        toggles shouldBe 0
    }

    test("a second click right after stopping does not start listening again") {
        val toggles = runCountingComposeUiTest { count ->
            var state by mutableStateOf(SpeechInputState.Listening)
            setContent {
                Themed {
                    SpeechInput(
                        state = state,
                        onToggle = {
                            count()
                            state = SpeechInputState.Idle
                        },
                    )
                }
            }

            doubleClickAt(centerOf(onNodeWithContentDescription(STOP)))
        }

        toggles shouldBe 1
    }
})
