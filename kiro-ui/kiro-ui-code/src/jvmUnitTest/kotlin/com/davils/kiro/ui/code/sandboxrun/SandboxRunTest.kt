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

package com.davils.kiro.ui.code.sandboxrun

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.console.ConsoleLevel
import com.davils.kiro.ui.code.console.ConsoleLine
import com.davils.kiro.ui.code.fixture.TAG
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.fixture.cornerOf
import com.davils.kiro.ui.code.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.code.fixture.themeOf
import com.davils.kiro.ui.code.sandbox.SandboxStatus
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds

private const val RUN: String = "Run"
private const val STOP: String = "Stop"
private const val CONSOLE: String = "Console"
private const val MANY: Int = 80
private const val TAKEN: Int = 1_500
private const val FAILED: Int = 3

private val messages = listOf(
    ConsoleLine(text = "compiling"),
    ConsoleLine(text = "deprecated call", level = ConsoleLevel.Warn),
    ConsoleLine(text = "division by zero", level = ConsoleLevel.Error),
)

@OptIn(ExperimentalTestApi::class)
class SandboxRunTest : FunSpec({
    val light = Theme.light()
    val styles = SandboxRunStyles.Default

    context("styles") {
        test("derive the card, the exit code colors and the console from the tokens of the theme") {
            val style = styles.resolve(light)
            val console = style.console

            style.container shouldBe light.colors.surface.raised
            style.padding shouldBe light.spacing(steps = 3f)
            style.successColor shouldBe light.colors.status.success.content
            style.failureColor shouldBe light.colors.status.critical.content
            style.metaStyle.fontFamily shouldBe light.typography.families.mono
            console.container shouldBe light.colors.surface.sunken
            console.warnColor shouldBe light.colors.status.warning.content
            console.errorContainer shouldBe light.colors.status.critical.soft
            console.height shouldBe light.spacing(steps = 48f)
            console.iconSize shouldBe light.sizes.xs.icon
        }

        test("write their texts in the language of the theme") {
            val english = styles.resolve(light)
            val german = styles.resolve(themeOf("de"))

            english.exitCodeLabel(1) shouldBe "Exit code 1"
            german.exitCodeLabel(0) shouldBe "Exit-Code 0"
            german.runLabel shouldBe "Ausführen"
            german.console.errorLabel shouldBe "Fehler"
            english.console.emptyLabel shouldBe "No messages"
        }
    }

    context("sandbox run") {
        test("starts a run that is not going on") {
            val count = runCountingComposeUiTest { count ->
                setContent { Themed { SandboxRun(status = SandboxStatus.Pending, lines = emptyList(), onRun = count) } }

                onNodeWithText("No messages").assertExists()
                onNodeWithText(STOP).assertDoesNotExist()
                onNodeWithText(RUN).performClick()
                waitForIdle()
            }

            count shouldBe 1
        }

        test("stops a run that goes on") {
            val count = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        SandboxRun(status = SandboxStatus.Running, lines = messages, onRun = {}, onStop = count)
                    }
                }

                onNodeWithText(RUN).assertDoesNotExist()
                onNodeWithText(STOP).performClick()
                waitForIdle()
            }

            count shouldBe 1
        }

        test("shows its messages by level, its duration and its exit code") {
            runComposeUiTest {
                setContent {
                    Themed {
                        SandboxRun(
                            status = SandboxStatus.Failed,
                            lines = messages,
                            duration = TAKEN.milliseconds,
                            exitCode = FAILED,
                        )
                    }
                }

                onNodeWithText("Failed").assertExists()
                onNodeWithText("1.5 s").assertExists()
                onNodeWithText("Exit code 3").assertExists()
                onNodeWithText("division by zero").assertExists()
                onNodeWithContentDescription("Warning").assertExists()
                onNodeWithContentDescription("Error").assertExists()
                onNodeWithText(RUN).assertDoesNotExist()
            }
        }

        test("scrolls its messages with the keyboard") {
            val lines = (1..MANY).map { number -> ConsoleLine(text = "message $number") }

            runComposeUiTest {
                setContent {
                    Themed { SandboxRun(status = SandboxStatus.Completed, lines = lines, exitCode = 0) }
                }

                waitForIdle()
                onNodeWithText("message $MANY").assertExists()
                onNodeWithContentDescription(CONSOLE).requestFocus()
                onNodeWithContentDescription(CONSOLE).performKeyInput { pressKey(Key.MoveHome) }
                waitForIdle()
                onNodeWithText("message 1").assertExists()
                onNodeWithContentDescription(CONSOLE).performKeyInput {
                    pressKey(Key.PageDown)
                    pressKey(Key.DirectionDown)
                    pressKey(Key.DirectionUp)
                    pressKey(Key.PageUp)
                    pressKey(Key.A)
                    pressKey(Key.MoveEnd)
                }
                waitForIdle()
                onNodeWithText("message $MANY").assertExists()
            }
        }

        test("shows a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = sandboxRunStyle().copy(
                            shape = RectangleShape,
                            container = Color.Red,
                            border = Border(width = 0.dp, color = Color.Transparent),
                            runLabel = "Go",
                            exitCodeLabel = { code -> "code $code" },
                        )
                        SandboxRun(
                            status = SandboxStatus.Completed,
                            lines = emptyList(),
                            modifier = Modifier.testTag(TAG),
                            onRun = {},
                            exitCode = 0,
                            style = changed,
                        )
                    }
                }

                onNodeWithText("Go").assertExists()
                onNodeWithText("code 0").assertExists()
                cornerOf(TAG) shouldBe Color.Red
            }
        }
    }
})
