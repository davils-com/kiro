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

package com.davils.kiro.ui.components.copyfield

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.announcing
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.fixture.spoken
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Copy
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X
import com.davils.kiro.ui.transfer.clipboard.ClipboardFailure
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val LABEL: String = "Token"
private const val TOKEN: String = "kiro-4f7a-91c2"
private const val COPY: String = "Copy"
private const val COPIED: String = "Copied"
private const val FAILED: String = "Copying failed"
private const val ANNOUNCED: String = "Copied to clipboard"
private const val BEFORE_RESET_MILLIS: Long = 2500
private const val AFTER_RESET_MILLIS: Long = 1000
private const val FEEDBACK_STEPS: Int = 20
private const val HELD_MILLIS: Int = 500
private const val PATIENCE_MILLIS: Long = 10_000

@OptIn(ExperimentalTestApi::class)
class CopyFieldTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their icons, texts and the time of the answer from the theme") {
            val style = CopyButtonStyles.Default.resolve(light)

            style.copyIcon shouldBe Lucide.Copy
            style.copiedIcon shouldBe Lucide.Check
            style.failedIcon shouldBe Lucide.X
            style.copiedColor shouldBe light.colors.status.success.content
            style.failedColor shouldBe light.colors.status.critical.content
            listOf(style.copyLabel, style.copiedLabel, style.failedLabel, style.copiedAnnouncement)
                .shouldContainExactly(COPY, COPIED, FAILED, ANNOUNCED)
            style.feedbackDuration shouldBe light.motion.durations.short * FEEDBACK_STEPS
            style.feedbackDuration.shouldBe(expected = 3.seconds)
        }

        test("build the field from the medium control and the tokens of the theme") {
            val style = CopyFieldStyles.Default.resolve(light)

            style.height shouldBe light.sizes.md.height
            style.borderWidth shouldBe light.borders.thin
            style.ringWidth shouldBe light.focusRing.width
            style.labelColor shouldBe light.colors.content.subtle
            style.disabledAlpha shouldBe light.disabledAlpha
            style.button.copyLabel shouldBe COPY
        }
    }

    context("a secret") {
        test("is marked for the clipboard and taken away again, also after the field has gone") {
            val clipboard = TransferClipboardMock()
            var isShown by mutableStateOf(true)

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                            if (isShown) CopyField(value = TOKEN, secretDuration = HELD_MILLIS.milliseconds)
                        }
                    }
                }
                onNodeWithContentDescription(COPY).performClick()
                waitForIdle()
                clipboard.isSensitive shouldBe true
                clipboard.content?.text shouldBe TOKEN
                isShown = false
                waitUntil(timeoutMillis = PATIENCE_MILLIS) { clipboard.content == null }
            }
        }
    }

    context("copy button") {
        test("copies its value, says so and comes back to rest after the time of its style") {
            val clipboard = TransferClipboardMock()

            announcing(
                content = {
                    CompositionLocalProvider(LocalTransferClipboard provides clipboard) { CopyButton(value = TOKEN) }
                },
            ) { announcer ->
                onNodeWithContentDescription(COPY).performClick()
                waitForIdle()
                onNodeWithContentDescription(COPIED).assertExists()
                announcer.announcements.map { said -> said.first } shouldContainExactly listOf(ANNOUNCED)
                mainClock.advanceTimeBy(BEFORE_RESET_MILLIS)
                waitForIdle()
                onNodeWithContentDescription(COPIED).assertExists()
                mainClock.advanceTimeBy(AFTER_RESET_MILLIS)
                waitForIdle()
                onNodeWithContentDescription(COPY).assertExists()
            }

            clipboard.content?.text shouldBe TOKEN
        }

        test("does not claim a copy the clipboard refused and says that it failed") {
            val clipboard = TransferClipboardMock(failure = ClipboardFailure.Busy)
            val results = mutableListOf<Boolean>()

            announcing(
                content = {
                    CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                        CopyButton(value = TOKEN, onResult = { isCopied -> results += isCopied })
                    }
                },
            ) { announcer ->
                onNodeWithContentDescription(COPY).performClick()
                waitForIdle()
                onNodeWithContentDescription(COPIED).assertDoesNotExist()
                onNodeWithContentDescription(FAILED).assertExists()
                announcer.announcements.map { said -> said.first } shouldContainExactly listOf(FAILED)
            }

            results shouldContainExactly listOf(false)
            clipboard.content shouldBe null
        }

        test("shows the texts of a changed style and tells the caller that the value was copied") {
            val clipboard = TransferClipboardMock()

            val results = runLoggingComposeUiTest<Boolean> { log ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                            CopyButton(
                                value = TOKEN,
                                style = copyButtonStyle().copy(copyLabel = "Take", copiedLabel = "Taken"),
                                onResult = log,
                            )
                        }
                    }
                }

                onNodeWithContentDescription("Take").performClick()
                waitForIdle()
                onNodeWithContentDescription("Taken").assertExists()
            }

            results shouldContainExactly listOf(true)
        }

        test("copies nothing while it is disabled") {
            runComposeUiTest {
                setContent {
                    Themed { CopyButton(value = TOKEN, enabled = false) }
                }

                onNodeWithContentDescription(COPY).assertIsNotEnabled()
            }
        }
    }

    context("copy field") {
        test("shows its label and its value, which can not be edited, and copies the value") {
            val clipboard = TransferClipboardMock()

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                            CopyField(value = TOKEN, label = LABEL)
                        }
                    }
                }

                onNodeWithText(LABEL).assertExists()
                onNodeWithText(TOKEN).assertExists()
                val editable = onAllNodes(hasSetTextAction()).fetchSemanticsNodes()
                editable.shouldBeEmpty()
                onNodeWithText(TOKEN).fetchSemanticsNode().spoken shouldBe LABEL
                onNodeWithContentDescription(COPY).performClick()
                waitForIdle()
                onNodeWithContentDescription(COPIED).assertExists()
            }

            clipboard.content?.text shouldBe TOKEN
        }

        test("is named by the label of the field around it") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Field {
                            FieldLabel("Invite link")
                            CopyField(value = TOKEN)
                        }
                    }
                }

                onNodeWithText(TOKEN).fetchSemanticsNode().spoken shouldBe "Invite link"
            }
        }

        test("does not copy while it is disabled") {
            runComposeUiTest {
                setContent {
                    Themed { CopyField(value = TOKEN, modifier = Modifier.testTag(TAG), enabled = false) }
                }

                onNodeWithContentDescription(COPY).assertIsNotEnabled()
                onNodeWithTag(TAG).assertIsNotEnabled()
            }
        }
    }
})
