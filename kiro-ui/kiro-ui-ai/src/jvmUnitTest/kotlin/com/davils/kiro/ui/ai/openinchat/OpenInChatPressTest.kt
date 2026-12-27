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

package com.davils.kiro.ui.ai.openinchat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TRIGGER: String = "Open in chat"
private const val TEAM: String = "Team assistant"
private const val PUBLIC: String = "Public assistant"

@OptIn(ExperimentalTestApi::class)
class OpenInChatPressTest : FunSpec({
    fun targets(opened: MutableList<String>, vararg labels: String): List<OpenInChatTarget> =
        labels.map { label -> OpenInChatTarget(label = label, onOpen = { prompt -> opened += "$label: $prompt" }) }

    test("a press opens no chat that was put in front before the release") {
        val opened = mutableListOf<String>()
        runComposeUiTest {
            var targets by mutableStateOf(targets(opened, TEAM))
            setContent { Themed { OpenInChat(prompt = "Hi", targets = targets) } }

            onNodeWithText(TRIGGER).performClick()
            onNodeWithText(TEAM).performMouseInput {
                moveTo(center)
                press()
            }
            targets = targets(opened, PUBLIC, TEAM)
            waitForIdle()
            onNodeWithText(TEAM).performMouseInput { release() }
            waitForIdle()
        }

        opened shouldBe listOf("Team assistant: Hi")
    }

    test("a chat that is gone when it is chosen gets no prompt, and a changed prompt is the one that is opened") {
        val opened = mutableListOf<String>()
        runComposeUiTest {
            var targets by mutableStateOf(targets(opened, TEAM, PUBLIC))
            var prompt by mutableStateOf("Hi")
            setContent { Themed { OpenInChat(prompt = prompt, targets = targets) } }

            onNodeWithText(TRIGGER).performClick()
            waitForIdle()
            targets = targets(opened, TEAM)
            prompt = "Hello"
            waitForIdle()
            onNodeWithText(PUBLIC).performClick()
            waitForIdle()
            opened shouldBe emptyList()
            onNodeWithText(TRIGGER).performClick()
            onNodeWithText(PUBLIC).assertDoesNotExist()
            onNodeWithText(TEAM).performClick()
            waitForIdle()
        }

        opened shouldBe listOf("Team assistant: Hello")
    }
})
