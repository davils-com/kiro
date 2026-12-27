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

package com.davils.kiro.ui.code.terminal

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.fixture.TAG
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.fixture.cornerOf
import com.davils.kiro.ui.code.fixture.pixelsOf
import com.davils.kiro.ui.code.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.code.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.code.fixture.themeOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe

private const val BUILD: String = "\u001B[32m✓\u001B[0m build finished"
private const val SHOWN: String = "✓ build finished"
private const val OUTPUT: String = "Output"
private const val END: String = "Scroll to the end"
private const val CLEAR: String = "Clear output"
private const val COMMAND: String = "Command"
private const val COPY: String = "Copy output"
private const val NEXT: String = "line next"
private const val LIST: String = "ls -la"
private const val MANY: Int = 60
private const val WIDTH: Int = 240
private const val ROW: Int = 100
private const val LONG: Int = 250
private const val COPIED: Long = 10_000

private fun linesOf(count: Int): List<String> = (1..count).map { number -> "line $number" }

@OptIn(ExperimentalTestApi::class)
class TerminalTest : FunSpec({
    val light = Theme.light()
    val styles = TerminalStyles.Default

    context("styles") {
        test("derive the surface, the type and the palette from the tokens of the theme") {
            val style = styles.resolve(light)

            style.container shouldBe light.colors.surface.sunken
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.lineStyle.fontFamily shouldBe light.typography.families.mono
            style.lineStyle.fontSize shouldBe light.typography.scale.xs.fontSize
            style.palette.colors[1] shouldBe light.colors.status.critical.content
            style.outputHeight shouldBe light.spacing(steps = 80f)
            style.cursorHeight shouldBe light.sizes.xs.icon
            style.focusColor shouldBe light.colors.stroke.focus
            style.iconSize shouldBe light.sizes.sm.icon
        }

        test("write their texts in the language of the theme") {
            val english = styles.resolve(light)
            val german = styles.resolve(themeOf("de"))

            english.copyButton.copyLabel shouldBe COPY
            english.clearLabel shouldBe CLEAR
            english.prompt shouldBe "$"
            german.inputLabel shouldBe "Befehl"
            german.endLabel shouldBe "Zum Ende scrollen"
        }
    }

    context("terminal") {
        test("shows its lines without escape codes and copies them") {
            val clipboard = TransferClipboardMock()

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                            Terminal(lines = listOf("$ gradle build", BUILD))
                        }
                    }
                }

                onNodeWithText("Terminal").assertExists()
                onNodeWithText(SHOWN).assertExists()
                onNodeWithContentDescription(CLEAR).assertDoesNotExist()
                onNodeWithContentDescription(COMMAND).assertDoesNotExist()
                onNodeWithContentDescription(COPY).performClick()
                waitForIdle()
            }

            clipboard.content?.text shouldBe "$ gradle build\n$SHOWN"
        }

        test("reports a typed command when Enter is pressed and empties the input") {
            val typed = runRecordingComposeUiTest(initial = "") { record ->
                setContent { Themed { Terminal(lines = emptyList(), onInput = record) } }

                onNodeWithContentDescription(COMMAND).performTextInput(LIST)
                onNodeWithContentDescription(COMMAND).performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
                onNodeWithText(LIST).assertDoesNotExist()
            }

            typed shouldBe LIST
        }

        test("clears through its button") {
            val count = runCountingComposeUiTest { count ->
                setContent { Themed { Terminal(lines = linesOf(count = 2), onClear = count) } }

                onNodeWithContentDescription(CLEAR).performClick()
                waitForIdle()
            }

            count shouldBe 1
        }

        test("follows new lines until the user scrolls away and returns at the button") {
            val lines = mutableStateListOf<String>().apply { addAll(linesOf(count = MANY)) }
            val state = runRecordingComposeUiTest<TerminalState?>(initial = null) { record ->
                setContent {
                    Themed {
                        val terminal = rememberTerminalState()
                        record(terminal)
                        Terminal(lines = lines, state = terminal)
                    }
                }

                waitForIdle()
                onNodeWithText("line $MANY").assertExists()
                lines.add(NEXT)
                waitForIdle()
                onNodeWithText(NEXT).assertExists()
                onNodeWithContentDescription(OUTPUT).requestFocus()
                onNodeWithContentDescription(OUTPUT).performKeyInput { pressKey(Key.MoveHome) }
                waitForIdle()
                onNodeWithText("line 1").assertExists()
                onNodeWithContentDescription(END).assertExists()
                onNodeWithContentDescription(OUTPUT).performKeyInput {
                    pressKey(Key.PageDown)
                    pressKey(Key.DirectionDown)
                    pressKey(Key.DirectionUp)
                    pressKey(Key.PageUp)
                    pressKey(Key.A)
                }
                waitForIdle()
                onNodeWithContentDescription(END).performClick()
                waitForIdle()
                onNodeWithText(NEXT).assertExists()
                onNodeWithContentDescription(OUTPUT).performKeyInput { pressKey(Key.MoveEnd) }
                waitForIdle()
            }

            state?.isFollowing shouldBe true
            state?.toString() shouldBe "TerminalState(isFollowing=true)"
        }

        test("copies the lines that came last, also from a list that changes") {
            val clipboard = TransferClipboardMock()
            val lines = mutableStateListOf(BUILD)
            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalTransferClipboard provides clipboard) { Terminal(lines = lines) }
                    }
                }
                waitForIdle()
                lines.add(NEXT)
                waitForIdle()
                onNodeWithContentDescription(COPY).performClick()
                waitForIdle()
                clipboard.content?.text shouldBe "$SHOWN\n$NEXT"
                lines.clear()
                mainClock.advanceTimeBy(COPIED)
                waitForIdle()
                onNodeWithContentDescription(COPY).performClick()
                waitForIdle()
            }
            clipboard.content?.text shouldBe ""
        }

        test("continues a very long line in the next rows, in its colors, and copies it whole") {
            val clipboard = TransferClipboardMock()
            val long = "x".repeat(LONG)
            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                            val look = terminalStyle()
                            Terminal(
                                lines = listOf("first", "\u001B[31m$long\u001B[0m", NEXT),
                                style = look.copy(copyButton = look.copyButton.copy(rowLength = ROW)),
                            )
                        }
                    }
                }
                val texts = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text)).fetchSemanticsNodes()
                val shown = texts.flatMap { node -> node.config[SemanticsProperties.Text] }
                val rows = shown.filter { text -> text.startsWith("xx") }

                rows.maxOf { row -> row.length } shouldBeLessThanOrEqual ROW
                rows.joinToString(separator = "") shouldBe long
                rows.forEach { row -> row.spanStyles.single().end shouldBe row.length }
                onNodeWithText(NEXT).assertExists()
                onNodeWithContentDescription(COPY).performClick()
                waitForIdle()
            }
            clipboard.content?.text shouldBe "first\n$long\n$NEXT"
        }

        test("shows a block while output streams and a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = terminalStyle().copy(
                            shape = RectangleShape,
                            container = Color.Red,
                            border = Border(width = 0.dp, color = Color.Transparent),
                            cursorColor = Color.Blue,
                            prompt = ">",
                        )
                        Terminal(
                            lines = listOf("waiting"),
                            modifier = Modifier.width(WIDTH.dp).testTag(TAG),
                            title = "Deploy",
                            isStreaming = true,
                            onInput = {},
                            style = changed,
                        )
                    }
                }

                onNodeWithText("Deploy").assertExists()
                cornerOf(TAG) shouldBe Color.Red
                val pixels = pixelsOf(TAG)
                val colors = (0 until pixels.height).flatMap { y -> (0 until pixels.width).map { x -> pixels[x, y] } }
                colors.count { color -> color == Color.Blue } shouldBeGreaterThan 0
            }
        }
    }
})
