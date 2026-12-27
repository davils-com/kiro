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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.conversationThemeIn
import com.davils.kiro.ui.ai.fixture.rest
import com.davils.kiro.ui.ai.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.components.attachment.AttachmentSize
import com.davils.kiro.ui.components.attachment.AttachmentStyles
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.lucide.ArrowUp
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Paperclip
import com.davils.kiro.ui.icons.lucide.Square
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val SEND: String = "Send"
private const val LOG: String = "syslog.txt"
private const val RETRY: String = "Try again"
private const val STOP: String = "Stop the answer"
private const val PROMPT: String = "Check the disks"
private const val PASTES: Int = 3
private const val RING_WIDTH: Int = 4
private const val ROOM: Int = 8
private const val INSIDE_RING: Int = 6

@OptIn(ExperimentalTestApi::class)
class PromptInputTest : FunSpec({
    context("styles") {
        test("take the raised surface, the line of a field, the ring of the focus and the sizes of the theme") {
            val theme = Theme.light()
            val style = PromptInputStyles.Default.resolve(theme)

            style.container shouldBe theme.colors.surface.raised
            style.border shouldBe Border(width = theme.borders.thin, color = theme.colors.stroke.field)
            style.focusRing shouldBe Border(width = theme.focusRing.width, color = theme.colors.stroke.focus)
            style.padding shouldBe theme.sizes.sm.gap
            style.field.minHeight shouldBe theme.spacing(steps = 12f)
            style.field.maxHeight shouldBe theme.spacing(steps = 48f)
            style.field.borderWidth shouldBe 0.dp
            style.field.colors.container.default shouldBe Color.Transparent
            style.attachment shouldBe AttachmentStyles.Default.resolve(theme, AttachmentSize.Sm)
            style.tool shouldBe ButtonStyles.Default.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconSm)
            style.submit.shape shouldBe CircleShape
            style.submitIcon shouldBe Lucide.ArrowUp
            style.stopIcon shouldBe Lucide.Square
            style.attachIcon shouldBe Lucide.Paperclip
        }

        test("speak English without a language and German in German") {
            val english = PromptInputStyles.Default.resolve(Theme.light())
            val german = PromptInputStyles.Default.resolve(conversationThemeIn("de"))

            english.placeholder shouldBe "Write a message…"
            english.submitLabel shouldBe SEND
            english.retryLabel shouldBe RETRY
            english.removeLabel("report.pdf") shouldBe "Remove report.pdf"
            german.submitLabel shouldBe "Senden"
            german.removeLabel("report.pdf") shouldBe "report.pdf entfernen"
        }
    }

    context("keys") {
        test("send with enter, break the line with shift and enter, and never send while typing") {
            val sent = Sent()
            val state = PromptInputState()
            runComposeUiTest {
                setContent { Themed { PromptInput(state = state, onSubmit = sent::record) } }

                val field = onNode(hasSetTextAction())
                field.performTextInput("Check")
                sent.messages shouldBe emptyList()
                field.performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Enter) } }
                waitForIdle()
                state.text shouldBe "Check\n"
                field.performTextInput("the disks")
                field.performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
            }

            sent.messages shouldBe listOf("Check\nthe disks" to emptyList())
            state.text shouldBe "Check\nthe disks"
        }

        test("send nothing that is empty or while an answer arrives") {
            val sent = Sent()
            val status = mutableStateOf(PromptStatus.Ready)
            runComposeUiTest {
                val state = PromptInputState()
                setContent { Themed { PromptInput(state = state, onSubmit = sent::record, status = status.value) } }

                val field = onNode(hasSetTextAction())
                field.performKeyInput { pressKey(Key.Enter) }
                onNodeWithContentDescription(SEND).assertIsNotEnabled()
                field.performTextInput(PROMPT)
                status.value = PromptStatus.Streaming
                waitForIdle()
                field.performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
                state.text shouldBe PROMPT
                onNodeWithContentDescription(STOP).assertIsNotEnabled()
            }

            sent.messages shouldBe emptyList()
        }

        test("hand the paste keys over and still let the field take them") {
            val pasted = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        PromptInput(
                            state = PromptInputState(),
                            onSubmit = { _, _ -> },
                            handlers = PromptInputHandlers(onPaste = count),
                        )
                    }
                }

                val field = onNode(hasSetTextAction())
                field.performClick()
                field.performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.V) } }
                field.performKeyInput { withKeyDown(Key.MetaLeft) { pressKey(Key.V) } }
                field.performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Insert) } }
                field.performKeyInput { pressKey(Key.V) }
                field.performKeyInput {
                    withKeyDown(Key.CtrlLeft) { withKeyDown(Key.AltLeft) { pressKey(Key.V) } }
                }
                field.performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.C) } }
            }

            pasted shouldBe PASTES
        }
    }

    context("button") {
        test("stops the answer while it is sent or arrives and tries again after an error") {
            val sent = Sent()
            val status = mutableStateOf(PromptStatus.Submitted)
            val stopped = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        PromptInput(
                            state = PromptInputState(),
                            onSubmit = sent::record,
                            status = status.value,
                            handlers = PromptInputHandlers(onStop = count),
                        )
                    }
                }

                onNodeWithContentDescription(STOP).performClick()
                status.value = PromptStatus.Streaming
                rest()
                onNodeWithContentDescription(STOP).performClick()
                status.value = PromptStatus.Error
                rest()
                onNodeWithContentDescription(RETRY).performClick()
            }

            stopped shouldBe 2
            sent.messages shouldBe listOf("" to emptyList())
        }

        test("tries the failed message again through its own handler and leaves the draft in the field") {
            val sent = Sent()
            val state = PromptInputState(text = PROMPT)
            val retried = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        PromptInput(
                            state = state,
                            onSubmit = sent::record,
                            status = PromptStatus.Error,
                            handlers = PromptInputHandlers(onRetry = count),
                        )
                    }
                }

                onNodeWithContentDescription(RETRY).performClick()
                rest()
                val field = onNode(hasSetTextAction()).requestFocus()
                field.performKeyInput { pressKey(Key.Enter) }
            }

            retried shouldBe 1
            sent.messages shouldBe listOf(PROMPT to emptyList())
            state.text shouldBe PROMPT
        }

        test("is named after sending once something new was written after an error") {
            val sent = Sent()
            val status = mutableStateOf(PromptStatus.Ready)
            val state = PromptInputState(text = PROMPT)
            runComposeUiTest {
                setContent { Themed { PromptInput(state = state, onSubmit = sent::record, status = status.value) } }

                onNodeWithContentDescription(SEND).performClick()
                status.value = PromptStatus.Error
                rest()
                onNodeWithContentDescription(RETRY).performClick()
                state.text = "Something new"
                rest()
                onNodeWithContentDescription(RETRY).assertDoesNotExist()
                onNodeWithContentDescription(SEND).assertIsEnabled()
            }

            sent.messages shouldBe listOf(PROMPT to emptyList(), PROMPT to emptyList())
        }

        test("tells which attachment was removed") {
            val removed = mutableListOf<PromptAttachment>()
            val attachment = PromptAttachment(id = "log", name = LOG)
            runComposeUiTest {
                setContent {
                    Themed {
                        PromptInput(
                            state = PromptInputState(attachments = listOf(attachment)),
                            onSubmit = { _, _ -> },
                            handlers = PromptInputHandlers(onRemove = { gone -> removed += gone }),
                        )
                    }
                }

                onNodeWithContentDescription("Remove syslog.txt").performClick()
            }

            removed shouldBe listOf(attachment)
        }

        test("sends with the button, shows the tools and attaches through the attach button") {
            val sent = Sent()
            val attachment = PromptAttachment(id = "log", name = LOG, description = "14 KB")
            val attached = runCountingComposeUiTest { count ->
                val state = PromptInputState(text = PROMPT, attachments = listOf(attachment))
                setContent {
                    Themed {
                        PromptInput(
                            state = state,
                            onSubmit = sent::record,
                            handlers = PromptInputHandlers(onAttach = count),
                        ) { Text("Tools") }
                    }
                }

                onNodeWithText("Tools").assertExists()
                onNodeWithText("14 KB").assertExists()
                onNodeWithContentDescription("Attach files").performClick()
                val button = onNodeWithContentDescription(SEND).assertIsEnabled()
                button.performClick()
                onNodeWithContentDescription("Remove syslog.txt").performClick()
                waitForIdle()
                onNodeWithText(LOG).assertDoesNotExist()
            }

            attached shouldBe 1
            sent.messages shouldBe listOf(PROMPT to listOf(attachment))
        }
    }

    context("look") {
        test("draws its ring while the focus is in it and takes nothing while it is disabled") {
            runComposeUiTest {
                val enabled = mutableStateOf(true)
                setContent {
                    Themed {
                        val ring = Border(width = RING_WIDTH.dp, color = Color.Red)
                        val style = promptInputStyle().copy(focusRing = ring)
                        Box(modifier = Modifier.testTag(TAG).padding(ROOM.dp)) {
                            PromptInput(
                                state = PromptInputState(),
                                onSubmit = { _, _ -> },
                                enabled = enabled.value,
                                style = style,
                            )
                        }
                    }
                }

                onNode(hasSetTextAction()).performClick()
                waitForIdle()
                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                val inside = with(density) { INSIDE_RING.dp.roundToPx() }
                pixels[inside, pixels.height / 2] shouldBe Color.Red
                enabled.value = false
                waitForIdle()
                onNode(hasSetTextAction()).assertDoesNotExist()
                onNodeWithContentDescription(SEND).assertIsNotEnabled()
            }
        }
    }
})
