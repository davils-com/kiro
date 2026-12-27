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
package com.davils.kiro.ui.ai.promptinput

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kiro.ui.ai.fixture.Themed

@OptIn(ExperimentalTestApi::class)
internal class Composer(text: String, status: PromptStatus) {
    val state: PromptInputState = PromptInputState(text = text)
    var status: PromptStatus by mutableStateOf(status)
    val calls: MutableList<String> = mutableListOf()
    var onSend: () -> Unit = { this.status = PromptStatus.Submitted }

    fun showIn(test: ComposeUiTest) {
        test.setContent {
            Themed {
                PromptInput(
                    state = state,
                    onSubmit = { text, _ ->
                        calls += "send $text"
                        onSend()
                    },
                    status = status,
                    handlers = PromptInputHandlers(
                        onStop = {
                            calls += "stop"
                            status = PromptStatus.Ready
                        },
                    ),
                )
            }
        }
    }
}
