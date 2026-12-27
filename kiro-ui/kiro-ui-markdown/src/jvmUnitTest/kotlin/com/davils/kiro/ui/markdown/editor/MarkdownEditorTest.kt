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

package com.davils.kiro.ui.markdown.editor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.KeyInjectionScope
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.ComponentStyles
import com.davils.kiro.ui.markdown.fixture.Themed
import com.davils.kiro.ui.markdown.fixture.lines
import com.davils.kiro.ui.markdown.parser.MarkdownDialect
import com.davils.kiro.ui.markdown.parser.MarkdownParser
import com.davils.kiro.ui.markdown.view.MarkdownActions
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val TEXT: String = "Markdown text"
private const val HINT: String = "The preview appears here."
private const val BOLD: String = "Bold"
private const val OPEN: String = "- [ ] first"
private const val POINT: String = "- one"
private const val WORD: String = "word"
private const val LINES: Int = 80
private const val MIDDLE: Int = 30
private const val EDITOR: String = "editor"
private const val SIDE: Int = 200
private val wide = Modifier.width(900.dp)
private val body = 300.dp
private val little = 200.dp

private fun stateOf(
    text: String,
    selection: TextRange = TextRange(text.length),
    view: MarkdownEditorView = MarkdownEditorView.Split,
): MarkdownEditorState =
    MarkdownEditorState(text = TextFieldState(initialText = text, initialSelection = selection), view = view)

private fun ComposeUiTest.press(keys: KeyInjectionScope.() -> Unit) {
    onNodeWithContentDescription(TEXT).requestFocus()
    onNodeWithContentDescription(TEXT).performKeyInput(keys)
    waitForIdle()
}

private fun ComposeUiTest.redPlacesOf(tag: String): List<Pair<Int, Int>> {
    val image = onNodeWithTag(tag).captureToImage()
    val pixels = image.toPixelMap()
    val places = (0 until pixels.height).flatMap { y -> (0 until pixels.width).map { x -> x to y } }
    return places.filter { [x, y] -> pixels[x, y] == Color.Red }
}

private fun lengthsOf(places: List<Int>): List<Int> {
    val counts = places.groupingBy { place -> place }.eachCount()
    return listOf(counts.keys.min(), counts.keys.max()).map(counts::getValue)
}

class MarkdownEditorTest : FunSpec({
    context("buttons") {
        test("format the text and give it the focus back") {
            val state = stateOf(text = WORD)
            runComposeUiTest {
                setContent { Themed { MarkdownEditor(state = state, modifier = wide) } }

                onNodeWithContentDescription(BOLD).performClick()
                waitForIdle()
                state.text.text.toString() shouldBe "**word**"

                onNodeWithContentDescription("Task list").performClick()
                waitForIdle()
                state.text.text.toString() shouldBe "- [ ] **word**"
            }
        }

        test("choose what is shown, and format nothing without the text") {
            val state = stateOf(text = "")
            runComposeUiTest {
                setContent { Themed { MarkdownEditor(state = state, modifier = wide) } }

                onNodeWithText(HINT).assertIsDisplayed()
                onNodeWithContentDescription(TEXT).assertIsDisplayed()

                onNodeWithContentDescription("Preview").performClick()
                waitForIdle()
                state.view shouldBe MarkdownEditorView.Preview
                onNodeWithContentDescription(TEXT).assertDoesNotExist()
                onNodeWithContentDescription(BOLD).assertIsNotEnabled()

                onNodeWithContentDescription("Text").performClick()
                waitForIdle()
                state.view shouldBe MarkdownEditorView.Write
                onNodeWithText(HINT).assertDoesNotExist()
            }
        }

        test("are left out while the text can only be read") {
            val state = stateOf(text = POINT)
            runComposeUiTest {
                setContent { Themed { MarkdownEditor(state = state, modifier = wide, isReadOnly = true) } }

                onNodeWithContentDescription(BOLD).assertDoesNotExist()
                press { pressKey(Key.Enter) }
                state.text.text.toString() shouldBe POINT
            }
        }

        test("can be replaced by a row of the application") {
            runComposeUiTest {
                setContent {
                    Themed { MarkdownEditor(state = stateOf(text = WORD), modifier = wide, toolbar = { Text("Mine") }) }
                }
                onNodeWithText("Mine").assertIsDisplayed()
                onNodeWithContentDescription(BOLD).assertDoesNotExist()
            }
        }
    }

    context("the place") {
        test("of a page that scrolls gives the text its whole height") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            MarkdownEditor(
                                state = stateOf(text = WORD),
                                modifier = wide.testTag(EDITOR),
                                style = markdownEditorStyle().copy(height = body),
                            )
                        }
                    }
                }
                onNodeWithContentDescription(TEXT).assertIsDisplayed()
                onNodeWithTag(EDITOR).assertHeightIsAtLeast(body)
            }
        }

        test("with little room keeps the buttons and shortens the text") {
            runComposeUiTest {
                setContent {
                    Themed {
                        MarkdownEditor(
                            state = stateOf(text = WORD),
                            modifier = wide.heightIn(max = little).testTag(EDITOR),
                            style = markdownEditorStyle().copy(height = body),
                        )
                    }
                }
                onNodeWithContentDescription(BOLD).assertIsDisplayed()
                onNodeWithContentDescription(TEXT).assertIsDisplayed()
                onNodeWithTag(EDITOR).assertHeightIsEqualTo(little)
            }
        }

        test("beside the document has room for the focus on every side of the text") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val style = markdownEditorStyle()
                        val block = style.editor.block.copy(ring = Border(width = 4.dp, color = Color.Red))
                        MarkdownEditor(
                            state = stateOf(text = WORD),
                            modifier = wide.testTag(EDITOR),
                            style = style.copy(editor = style.editor.copy(block = block), height = body),
                        )
                    }
                }
                press { pressKey(Key.DirectionRight) }

                val red = redPlacesOf(EDITOR)
                val upright = lengthsOf(red.map { [x, _] -> x })
                val level = lengthsOf(red.map { [_, y] -> y })
                (upright + level).min() shouldBeGreaterThan SIDE
            }
        }
    }

    context("keys") {
        test("format the text with Ctrl and with Ctrl and Shift") {
            val state = stateOf(text = WORD)
            runComposeUiTest {
                setContent { Themed { MarkdownEditor(state = state, modifier = wide) } }

                press { withKeyDown(Key.CtrlLeft) { pressKey(Key.I) } }
                state.text.text.toString() shouldBe "*word*"

                press { withKeyDown(Key.CtrlLeft) { withKeyDown(Key.ShiftLeft) { pressKey(Key.H) } } }
                state.text.text.toString() shouldBe "# *word*"
            }
        }

        test("continue a list with Enter and leave everything else to the text") {
            val state = stateOf(text = "1. one")
            runComposeUiTest {
                setContent { Themed { MarkdownEditor(state = state, modifier = wide) } }

                press { pressKey(Key.Enter) }
                state.text.text.toString() shouldBe "1. one\n2. "

                press { withKeyDown(Key.AltLeft) { pressKey(Key.B) } }
                state.text.text.toString() shouldBe "1. one\n2. "

                press { pressKey(Key.NumPadEnter) }
                state.text.text.toString() shouldBe "1. one\n"
            }
        }
    }

    context("document") {
        test("follows the text and checks its tasks in the text") {
            val state = stateOf(text = lines(OPEN, "- [ ] second"))
            runComposeUiTest {
                setContent { Themed { MarkdownEditor(state = state, modifier = wide) } }

                onNodeWithText("second").assertIsDisplayed()
                onNode(isToggleable().and(hasContentDescription("second"))).performClick()
                waitForIdle()
            }
            state.text.text.toString() shouldBe lines(OPEN, "- [x] second")
        }

        test("reports a task instead when the application asks for it") {
            val reported = mutableListOf<Boolean>()
            val state = stateOf(text = OPEN, view = MarkdownEditorView.Preview)
            val actions = MarkdownActions(onTask = { _, isChecked -> reported += isChecked })
            runComposeUiTest {
                setContent { Themed { MarkdownEditor(state = state, modifier = wide, actions = actions) } }

                onNode(isToggleable()).performClick()
                waitForIdle()
            }
            reported shouldContainExactly listOf(true)
            state.text.text.toString() shouldBe OPEN
        }

        test("scrolls along with the text to its end") {
            val text = (1..LINES).joinToString("\n\n") { number -> "Paragraph $number" }
            val state = stateOf(text = text)
            runComposeUiTest {
                setContent { Themed { MarkdownEditor(state = state, modifier = wide) } }
                waitForIdle()
                onNodeWithText("Paragraph $LINES").assertDoesNotExist()

                state.viewport.scrollTo(text.length)
                waitForIdle()
                onNodeWithText("Paragraph $LINES").assertIsDisplayed()

                state.viewport.scrollTo(text.indexOf("Paragraph $MIDDLE"))
                waitForIdle()
                onNodeWithText("Paragraph $MIDDLE").assertIsDisplayed()
            }
        }

        test("gives its place to the text where both have no room") {
            runComposeUiTest {
                setContent { Themed { MarkdownEditor(state = stateOf(text = ""), modifier = Modifier.width(400.dp)) } }

                onNodeWithContentDescription(TEXT).assertIsDisplayed()
                onNodeWithText(HINT).assertDoesNotExist()
            }
        }
    }

    test("a remembered editor keeps its text when the parser changes") {
        val parsers = listOf(MarkdownParser(), MarkdownParser(dialect = MarkdownDialect.CommonMark))
        val states = mutableListOf<MarkdownEditorState>()
        runComposeUiTest {
            val index = mutableIntStateOf(0)
            setContent {
                Themed { states += rememberMarkdownEditorState(text = WORD, parser = parsers[index.intValue]) }
            }
            waitForIdle()
            states.last().apply(MarkdownFormat.Bold)
            index.intValue = 1
            waitForIdle()
        }
        states.distinct().size shouldBe 1
        val state = states.last()
        state.text.text.toString() shouldBe "**word**"
        state.parser shouldBe parsers.last()
    }

    test("a changed style reaches every editor of a theme") {
        val styles = MarkdownEditorStyles { theme -> MarkdownEditorStyles.Default.resolve(theme).copy(gap = 7.dp) }
        val changed = Theme.light().copy(
            components = ComponentStyles.Default.with(MarkdownEditorStyleKey) { _, _ -> styles },
        )
        val gaps = mutableListOf<Dp>()
        runComposeUiTest {
            setContent { Themed(changed) { gaps += markdownEditorStyle().gap } }
            waitForIdle()
        }
        gaps shouldContainExactly listOf(7.dp)
    }
})
