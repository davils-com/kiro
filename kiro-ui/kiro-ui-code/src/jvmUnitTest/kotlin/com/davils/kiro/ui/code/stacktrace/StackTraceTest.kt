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

package com.davils.kiro.ui.code.stacktrace

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.disclosure.DisclosureKeys
import com.davils.kiro.ui.code.disclosure.DisclosureState
import com.davils.kiro.ui.code.fixture.TAG
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.fixture.cornerOf
import com.davils.kiro.ui.code.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.code.fixture.themeOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val COPY: String = "Copy stack trace"
private const val TYPE: String = "IllegalStateException"
private const val MESSAGE: String = "The order 4711 was already shipped"
private const val PLACE: String = "OrderService.place"
private const val FRAMES_ROW: String = "Frames: 4"
private const val LIBRARY_ROW: String = "Library frames: 2"
private const val DISPATCH: String = "DispatchedTask.run"

private val frames: List<StackFrame> = listOf(
    StackFrame(function = PLACE, file = "OrderService.kt", line = 42, column = 13),
    StackFrame(function = "OrderRoutes.post", file = "OrderRoutes.kt", line = 18),
    StackFrame(function = DISPATCH, file = "DispatchedTask.kt", line = 108, isLibrary = true),
    StackFrame(function = "CoroutineScheduler.runSafely", isLibrary = true),
)

@OptIn(ExperimentalTestApi::class)
class StackTraceTest : FunSpec({
    val light = Theme.light()
    val styles = StackTraceStyles.Default

    context("styles") {
        test("derive the card, the type and the frames from the tokens of the theme") {
            val style = styles.resolve(light)

            style.container shouldBe light.colors.surface.raised
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.padding shouldBe light.spacing(steps = 4f)
            style.gap shouldBe light.spacing(steps = 3f)
            style.typeColor shouldBe light.colors.status.critical.content
            style.typeStyle.fontFamily shouldBe light.typography.families.mono
            style.functionStyle.fontSize shouldBe light.typography.scale.xs.fontSize
            style.libraryColor shouldBe light.colors.content.subtle
            style.locationColor shouldBe light.colors.content.subtle
            style.frame.minHeight shouldBe light.sizes.xs.height
            style.frame.hover shouldBe light.colors.fill.hover
            style.frameIndent shouldBe light.spacing(steps = 1.5f)
        }

        test("write their texts in the language of the theme") {
            val english = styles.resolve(light)
            val german = styles.resolve(themeOf("de"))

            english.framesLabel(2) shouldBe "Frames: 2"
            english.libraryLabel(2) shouldBe "Library frames: 2"
            english.copyButton.copyLabel shouldBe COPY
            german.framesLabel(2) shouldBe "Aufrufe: 2"
            german.copyButton.copyLabel shouldBe "Stacktrace kopieren"
        }
    }

    context("stack trace") {
        test("shows the error and its frames and copies the whole trace") {
            val clipboard = TransferClipboardMock()

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                            StackTrace(type = TYPE, message = MESSAGE, frames = frames)
                        }
                    }
                }

                onNodeWithText(TYPE).assertExists()
                onNodeWithText(MESSAGE).assertExists()
                onNodeWithText(FRAMES_ROW).assertExists()
                onNodeWithText(PLACE).assertHasNoClickAction()
                onNodeWithText("OrderService.kt:42:13").assertExists()
                onNodeWithText("OrderRoutes.kt:18").assertExists()
                onNodeWithContentDescription(COPY).performClick()
                waitForIdle()
            }

            clipboard.content?.text shouldBe traceTextOf(type = TYPE, message = MESSAGE, frames = frames)
        }

        test("follows a list of frames that changes") {
            val clipboard = TransferClipboardMock()
            val growing = mutableStateListOf<StackFrame>().apply { addAll(frames) }
            val added = StackFrame(function = "Main.main", file = "Main.kt", line = 3)
            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                            StackTrace(type = TYPE, message = MESSAGE, frames = growing)
                        }
                    }
                }
                growing.add(added)
                waitForIdle()
                onNodeWithText("Frames: 5").assertExists()
                onNodeWithText(added.function).assertExists()
                onNodeWithContentDescription(COPY).performClick()
                waitForIdle()
                growing.removeRange(fromIndex = 1, toIndex = growing.size)
                waitForIdle()
                onNodeWithText("Frames: 1").assertExists()
            }
            clipboard.content?.text shouldBe traceTextOf(type = TYPE, message = MESSAGE, frames = frames + added)
        }

        test("folds the frames of libraries until their row is pressed") {
            val keys = DisclosureKeys()

            runComposeUiTest {
                setContent {
                    Themed { StackTrace(type = TYPE, message = MESSAGE, frames = frames, libraryKeys = keys) }
                }

                onNodeWithText(DISPATCH).assertDoesNotExist()
                onNodeWithText(LIBRARY_ROW).performClick()
                waitForIdle()
                onNodeWithText(DISPATCH).assertExists()
                onNodeWithText("CoroutineScheduler.runSafely").assertExists()
            }

            keys.isExpanded("2") shouldBe true
        }

        test("hides the frames when their row is pressed") {
            val state = DisclosureState(isInitiallyExpanded = true)

            runComposeUiTest {
                setContent { Themed { StackTrace(type = TYPE, message = "", frames = frames, framesState = state) } }

                onNodeWithText(PLACE).assertExists()
                onNodeWithText(FRAMES_ROW).performClick()
                waitForIdle()
                onNodeWithText(PLACE).assertDoesNotExist()
            }

            state.isExpanded shouldBe false
        }

        test("calls back with the frame that was pressed") {
            val pressed = runRecordingComposeUiTest<StackFrame?>(initial = null) { record ->
                setContent {
                    Themed { StackTrace(type = TYPE, message = MESSAGE, frames = frames, onFrameClick = record) }
                }

                onNodeWithText(PLACE).assertHasClickAction()
                onNodeWithText(PLACE).performClick()
                waitForIdle()
            }

            pressed shouldBe frames.first()
        }

        test("leaves out the frames and the message it is not given") {
            runComposeUiTest {
                setContent { Themed { StackTrace(type = TYPE, message = "", frames = emptyList()) } }

                onNodeWithText(TYPE).assertExists()
                onNodeWithText("Frames: 0").assertDoesNotExist()
            }
        }

        test("shows a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = stackTraceStyle().copy(
                            shape = RectangleShape,
                            container = Color.Red,
                            border = Border(width = 0.dp, color = Color.Transparent),
                            framesLabel = { count -> "$count calls" },
                        )
                        StackTrace(
                            type = TYPE,
                            message = MESSAGE,
                            frames = frames,
                            modifier = Modifier.testTag(TAG),
                            style = changed,
                        )
                    }
                }

                cornerOf(TAG) shouldBe Color.Red
                onNodeWithText("4 calls").assertExists()
            }
        }
    }
})
