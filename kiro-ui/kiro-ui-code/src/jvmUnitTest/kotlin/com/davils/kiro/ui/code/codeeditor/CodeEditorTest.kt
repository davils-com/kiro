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

package com.davils.kiro.ui.code.codeeditor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.placeCursorAtEnd
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.fixture.TAG
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.fixture.pixelsOf
import com.davils.kiro.ui.code.fixture.themeOf
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
import com.davils.kiro.ui.components.codeblock.CodeBlockStyleKey
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.components.codeblock.CodeHighlighter
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val CODE: String = "Code"
private const val COPY: String = "Copy code"
private const val LINE: String = "val a = 1"
private const val MAIN: String = "fun main() {\n}"
private const val KEYWORD: Int = 3
private const val BEYOND: Int = 40

private val marked = CodeHighlighter { line ->
    AnnotatedString(
        text = line,
        spanStyles = listOf(
            AnnotatedString.Range(
                item = SpanStyle(color = Color.Red),
                start = 0,
                end = minOf(a = KEYWORD, b = line.length),
            ),
            AnnotatedString.Range(item = SpanStyle(color = Color.Blue), start = BEYOND, end = BEYOND),
        ),
    )
}

class CodeEditorTest : FunSpec({
    val light = Theme.light()
    val styles = CodeEditorStyles.Default

    context("styles") {
        test("derive the code block, the heights and the colors from the tokens of the theme") {
            val style = styles.resolve(light)
            val block = light.components.resolve(CodeBlockStyleKey, light)

            style.block shouldBe block.resolve(light, CodeBlockVariant.Default, CodeBlockSize.Default).copy(
                copyLabel = COPY,
            )
            style.minHeight shouldBe light.spacing(steps = 24f)
            style.maxHeight shouldBe light.spacing(steps = 96f)
            style.cursorColor shouldBe light.colors.content.strong
            style.selectionColors.handleColor shouldBe light.colors.accent.solid
            style.indent shouldBe "    "
        }

        test("write their texts in the language of the theme") {
            styles.resolve(light).block.copyLabel shouldBe COPY
            styles.resolve(themeOf("de")).block.copyLabel shouldBe "Code kopieren"
        }
    }

    context("code editor") {
        test("takes typed text, copies it and names itself after the language") {
            val state = TextFieldState()
            val clipboard = TransferClipboardMock()

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                            CodeEditor(state = state, language = "Kotlin", highlighter = marked)
                        }
                    }
                }

                onNodeWithText("Kotlin").assertExists()
                onNodeWithContentDescription(CODE).performTextInput(MAIN)
                waitForIdle()
                onNodeWithContentDescription(COPY).performClick()
                waitForIdle()
            }

            state.text.toString() shouldBe MAIN
            clipboard.content?.text shouldBe MAIN
        }

        test("indents with Tab, takes the indent away with Shift+Tab and lets Tab go after Escape") {
            val state = TextFieldState(initialText = LINE)

            runComposeUiTest {
                setContent { Themed { CodeEditor(state = state) } }

                onNodeWithContentDescription(CODE).requestFocus()
                state.edit { selection = TextRange(index = 0) }
                onNodeWithContentDescription(CODE).performKeyInput { pressKey(Key.Tab) }
                waitForIdle()
                state.text.toString() shouldBe "    $LINE"
                onNodeWithContentDescription(CODE).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
                waitForIdle()
                state.text.toString() shouldBe LINE
                onNodeWithContentDescription(CODE).performKeyInput {
                    pressKey(Key.Escape)
                    pressKey(Key.Tab)
                }
                waitForIdle()
            }

            state.text.toString() shouldBe LINE
        }

        test("takes the focus from a click below its text and goes on at the end") {
            val state = TextFieldState(LINE, initialSelection = TextRange.Zero)

            runComposeUiTest {
                setContent { Themed { CodeEditor(state = state) } }

                val editor = onNodeWithContentDescription(CODE)
                editor.performMouseInput { click(bottomRight - Offset(x = 2f, y = 2f)) }
                editor.assertIsFocused()
                editor.performTextInput("0")
            }

            state.text.toString() shouldBe LINE + "0"
        }

        test("shows the focus at the edge of the block, where it lies over no code") {
            val state = TextFieldState(initialText = LINE)

            runComposeUiTest {
                setContent {
                    Themed {
                        val style = codeEditorStyle()
                        val block = style.block.copy(
                            focusBorder = Color.Red,
                            ring = Border(width = 4.dp, color = Color.Red),
                        )
                        Box(Modifier.testTag(TAG).padding(20.dp)) {
                            CodeEditor(state = state, style = style.copy(block = block))
                        }
                    }
                }
                onNodeWithContentDescription(CODE).requestFocus()
                onNodeWithContentDescription(CODE).performKeyInput { pressKey(Key.DirectionRight) }
                waitForIdle()

                val whole = onNodeWithTag(TAG).fetchSemanticsNode()
                val field = onNodeWithContentDescription(CODE).fetchSemanticsNode()
                val padding = styles.resolve(light).block.padding
                val code = field.boundsInRoot.translate(-whole.boundsInRoot.topLeft).deflate(padding.value)
                val pixels = pixelsOf(TAG)
                val places = (0 until pixels.height).flatMap { y -> (0 until pixels.width).map { x -> x to y } }
                val marked = places.filter { [x, y] -> pixels[x, y] == Color.Red }
                marked.size shouldBeGreaterThan 0
                marked.count { [x, y] -> code.contains(Offset(x = x.toFloat(), y = y.toFloat())) } shouldBe 0
            }
        }

        test("keeps read-only code as it is and shows a changed style") {
            val state = TextFieldState(initialText = MAIN)

            runComposeUiTest {
                setContent {
                    Themed {
                        val style = codeEditorStyle()
                        val block = style.block.copy(
                            shape = RectangleShape,
                            container = Color.Red,
                            border = Border(width = 0.dp, color = Color.Transparent),
                        )
                        val changed = style.copy(block = block, indent = "\t")
                        CodeEditor(state = state, modifier = Modifier.testTag(TAG), isReadOnly = true, style = changed)
                    }
                }

                onNodeWithText(CODE).assertExists()
                state.edit { placeCursorAtEnd() }
                onNodeWithContentDescription(CODE).requestFocus()
                onNodeWithContentDescription(CODE).performKeyInput { pressKey(Key.Tab) }
                waitForIdle()
                val pixels = pixelsOf(TAG)
                val colors = (0 until pixels.height).flatMap { y -> (0 until pixels.width).map { x -> pixels[x, y] } }
                colors.count { color -> color == Color.Red } shouldBeGreaterThan 0
            }

            state.text.toString() shouldBe MAIN
        }
    }
})
