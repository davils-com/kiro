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
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.centerOf
import com.davils.kiro.ui.ai.fixture.clickAt
import com.davils.kiro.ui.ai.fixture.doubleClickAt
import com.davils.kiro.ui.ai.fixture.pressAt
import com.davils.kiro.ui.ai.fixture.release
import com.davils.kiro.ui.ai.fixture.rest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val SEND: String = "Send"
private const val STOP: String = "Stop the answer"
private const val DRAFT: String = "Half a question"
private const val SENT: String = "send $DRAFT"
private const val STOPPED: String = "stop"
private const val HELD: Long = 2_000L

@OptIn(ExperimentalTestApi::class)
class PromptInputPressTest : FunSpec({
    context("button") {
        test("a second click right after sending does not stop the answer") {
            val composer = Composer(text = DRAFT, status = PromptStatus.Ready)
            runComposeUiTest {
                composer.showIn(this)
                doubleClickAt(centerOf(onNodeWithContentDescription(SEND)))
            }

            composer.calls shouldBe listOf(SENT)
        }

        test("a second click right after stopping does not send the draft") {
            val composer = Composer(text = DRAFT, status = PromptStatus.Streaming)
            runComposeUiTest {
                composer.showIn(this)
                doubleClickAt(centerOf(onNodeWithContentDescription(STOP)))
            }

            composer.calls shouldBe listOf(STOPPED)
        }

        test("a press on stop sends nothing when the answer ends before the release") {
            val composer = Composer(text = DRAFT, status = PromptStatus.Streaming)
            runComposeUiTest {
                composer.showIn(this)
                pressAt(centerOf(onNodeWithContentDescription(STOP)))
                composer.status = PromptStatus.Ready
                release()
            }

            composer.calls shouldBe emptyList()
        }

        test("a key held on stop sends nothing when the answer ends before it is released") {
            val composer = Composer(text = DRAFT, status = PromptStatus.Streaming)
            runComposeUiTest {
                composer.showIn(this)
                onNodeWithContentDescription(STOP).requestFocus()
                onNodeWithContentDescription(STOP).performKeyInput { keyDown(Key.Enter) }
                composer.status = PromptStatus.Ready
                rest()
                onNodeWithContentDescription(SEND).performKeyInput { keyUp(Key.Enter) }
                waitForIdle()
            }

            composer.calls shouldBe emptyList()
        }

        test("acts again once the change of its action was there to see") {
            val composer = Composer(text = DRAFT, status = PromptStatus.Ready)
            runComposeUiTest {
                composer.showIn(this)
                val button = centerOf(onNodeWithContentDescription(SEND))
                clickAt(button)
                rest()
                clickAt(button)
                rest()
                clickAt(button)
            }

            composer.calls shouldBe listOf(SENT, STOPPED, SENT)
        }

        test("two clicks within one frame send once") {
            val composer = Composer(text = DRAFT, status = PromptStatus.Ready)
            runComposeUiTest {
                composer.showIn(this)
                val button = centerOf(onNodeWithContentDescription(SEND))
                mainClock.autoAdvance = false
                clickAt(button)
                clickAt(button)
            }

            composer.calls shouldBe listOf(SENT)
        }
    }

    context("enter") {
        test("sends once when it is pressed twice within one frame") {
            val composer = Composer(text = DRAFT, status = PromptStatus.Ready)
            runComposeUiTest {
                composer.showIn(this)
                val field = onNode(hasSetTextAction())
                field.requestFocus()
                mainClock.autoAdvance = false
                field.performKeyInput {
                    repeat(2) {
                        keyDown(Key.Enter)
                        keyUp(Key.Enter)
                    }
                }
            }

            composer.calls shouldBe listOf(SENT)
        }

        test("sends once while it is held, also when sending fails at once") {
            val composer = Composer(text = DRAFT, status = PromptStatus.Ready)
            composer.onSend = { composer.status = PromptStatus.Error }
            runComposeUiTest {
                composer.showIn(this)
                val field = onNode(hasSetTextAction())
                field.requestFocus()
                field.performKeyInput {
                    keyDown(Key.Enter)
                    advanceEventTime(HELD)
                    keyUp(Key.Enter)
                }
                waitForIdle()
                composer.calls shouldBe listOf(SENT)
                rest()
                field.performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
            }

            composer.calls shouldBe listOf(SENT, SENT)
        }

        test("sends the next message at once when the field was emptied") {
            val composer = Composer(text = DRAFT, status = PromptStatus.Ready)
            composer.onSend = { composer.state.clear() }
            runComposeUiTest {
                composer.showIn(this)
                val field = onNode(hasSetTextAction())
                field.requestFocus()
                field.performKeyInput { pressKey(Key.Enter) }
                field.performTextInput("y")
                field.performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
            }

            composer.calls shouldBe listOf(SENT, "send y")
        }
    }

    context("attachments") {
        val files = listOf("a", "b", "c").map { id -> PromptAttachment(id = id, name = "$id.pdf") }

        test("a second click on the cross removes no attachment that moved under the pointer") {
            val state = PromptInputState(attachments = files)
            runComposeUiTest {
                setContent { Themed { PromptInput(state = state, onSubmit = { _, _ -> }) } }

                doubleClickAt(centerOf(onNodeWithContentDescription("Remove a.pdf")))
            }

            state.attachments shouldBe files.drop(1)
        }

        test("a press on the cross removes no attachment that was put in front meanwhile") {
            val state = PromptInputState(attachments = files.drop(1))
            runComposeUiTest {
                setContent { Themed { PromptInput(state = state, onSubmit = { _, _ -> }) } }

                pressAt(centerOf(onNodeWithContentDescription("Remove b.pdf")))
                state.clear()
                files.forEach(state::attach)
                release()
            }

            state.attachments.contains(files.first()) shouldBe true
        }
    }
})
