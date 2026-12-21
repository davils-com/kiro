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

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.conversationThemeIn
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.menu.MenuStyles
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Bot
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Copy
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith

private const val PROMPT: String = "Explain the failed deployment"
private const val TRIGGER: String = "Open in chat"
private const val COPY: String = "Copy prompt"
private const val ASSISTANT: String = "Team assistant"

@OptIn(ExperimentalTestApi::class)
class OpenInChatTest : FunSpec({
    context("styles") {
        test("take a small outlined button, the menu of the theme and the icons of Lucide") {
            val theme = Theme.light()
            val style = OpenInChatStyles.Default.resolve(theme)

            style.trigger shouldBe ButtonStyles.Default.resolve(theme, ButtonVariant.Outline, ButtonSize.Sm)
            style.menu shouldBe MenuStyles.Default.resolve(theme)
            style.triggerIcon shouldBe Lucide.ChevronDown
            style.copyIcon shouldBe Lucide.Copy
        }

        test("speak English without a language and German in German") {
            val english = OpenInChatStyles.Default.resolve(Theme.light())
            val german = OpenInChatStyles.Default.resolve(conversationThemeIn("de"))

            english.triggerLabel shouldBe TRIGGER
            english.heading shouldBe "Open in"
            english.copyLabel shouldBe COPY
            german.triggerLabel shouldBe "Im Chat öffnen"
        }
    }

    context("target") {
        test("equals its copy, differs when a value changes and names its label") {
            val target = OpenInChatTarget(label = ASSISTANT, onOpen = {}, icon = Lucide.Bot)

            target.copy() shouldBe target
            target.copy().hashCode() shouldBe target.hashCode()
            (target.copy(label = "Other") == target) shouldBe false
            target.toString() shouldStartWith "OpenInChatTarget(label=$ASSISTANT"
        }
    }

    context("open in chat") {
        test("opens the prompt in the chosen chat") {
            val opened = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        OpenInChat(
                            prompt = PROMPT,
                            targets = listOf(OpenInChatTarget(label = ASSISTANT, onOpen = record, icon = Lucide.Bot)),
                        )
                    }
                }

                onNodeWithText(TRIGGER).performClick()
                onNodeWithText("Open in").assertExists()
                onNodeWithText(COPY).assertDoesNotExist()
                onNodeWithText(ASSISTANT).performClick()
            }

            opened shouldBe PROMPT
        }

        test("copies the prompt through the entry it offers when it is asked to") {
            val copied = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed { OpenInChat(prompt = PROMPT, targets = emptyList(), onCopy = record) }
                }

                onNodeWithText(TRIGGER).performClick()
                onNodeWithText(COPY).performClick()
            }

            copied shouldBe PROMPT
        }

        test("cannot be opened while it is disabled") {
            runComposeUiTest {
                setContent {
                    Themed { OpenInChat(prompt = PROMPT, targets = emptyList(), enabled = false) }
                }

                onNodeWithText(TRIGGER).assertIsNotEnabled()
            }
        }

        test("shows a changed style and a button of its own") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = openInChatStyle().copy(heading = "Send to")
                        OpenInChat(prompt = PROMPT, targets = emptyList(), style = changed) { open ->
                            Button(onClick = open) { Text("Share") }
                        }
                    }
                }

                onNodeWithText(TRIGGER).assertDoesNotExist()
                onNodeWithText("Share").performClick()
                onNodeWithText("Send to").assertExists()
            }
        }
    }
})
