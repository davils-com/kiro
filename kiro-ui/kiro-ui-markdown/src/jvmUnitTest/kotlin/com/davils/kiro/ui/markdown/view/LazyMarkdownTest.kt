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

package com.davils.kiro.ui.markdown.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.markdown.fixture.Themed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe

private const val NAME: String = "Document"

private const val AFTER: String = "after"

private const val NOTES: Int = 400

private const val SEEN: Int = 40

private val paragraphs: String = List(60) { index -> "Paragraph $index" }.joinToString("\n\n")

private fun ComposeUiTest.press(key: Key) {
    onRoot().performKeyInput { pressKey(key) }
    waitForIdle()
}

private fun ComposeUiTest.document(): SemanticsNodeInteraction = onNodeWithContentDescription(NAME)

@Composable
private fun Page(text: String, list: LazyListState) {
    Themed {
        Column {
            LazyMarkdown(
                state = rememberMarkdownState(text),
                modifier = Modifier.width(300.dp).height(200.dp),
                listState = list,
            )
            Button(onClick = {}) { Text(AFTER) }
        }
    }
}

private fun LazyListState.isAtStart(): Boolean = !canScrollBackward

class LazyMarkdownTest : FunSpec({
    test("a long document is one stop of the Tab key, and its keys scroll it") {
        val list = LazyListState()
        runComposeUiTest {
            setContent { Page(text = paragraphs, list = list) }
            press(Key.Tab)
            document().assertIsFocused()

            press(Key.DirectionDown)
            list.isAtStart() shouldBe false
            press(Key.MoveEnd)
            list.canScrollForward shouldBe false
            press(Key.MoveHome)
            list.isAtStart() shouldBe true

            press(Key.Tab)
            onNodeWithText(AFTER).assertIsFocused()
        }
    }

    test("a document that fits is no stop") {
        runComposeUiTest {
            setContent { Page(text = "Short", list = LazyListState()) }
            press(Key.Tab)
            onNodeWithText(AFTER).assertIsFocused()
        }
    }

    test("Page Down turns the page while the focus is on a block of code or on a table in it") {
        val wide = "wide ".repeat(80)
        val blocks = mapOf("code" to "```\n$wide\n```", "table" to "| a | b |\n|---|---|\n| $wide | $wide |")
        blocks.forEach { [_, block] ->
            val list = LazyListState()
            runComposeUiTest {
                setContent { Page(text = "$block\n\n$paragraphs", list = list) }
                press(Key.Tab)
                press(Key.Tab)
                press(Key.PageDown)

                list.isAtStart() shouldBe false
                press(Key.PageUp)
                list.isAtStart() shouldBe true
            }
        }
    }

    test("only the footnotes in sight are laid out, and the last one is found") {
        val notes = List(NOTES) { index -> "[^$index]: Note $index" }.joinToString("\n\n")
        val state = MarkdownState()
        val list = LazyListState()
        var target by mutableStateOf("")
        state.update(List(NOTES) { index -> "[^$index]" }.joinToString(" ") + "\n\n" + notes)
        runComposeUiTest {
            setContent {
                Themed {
                    LaunchedEffect(target) { val _ = state.jumpTo(target) }
                    LazyMarkdown(state = state, modifier = Modifier.width(300.dp).height(200.dp), listState = list)
                }
            }
            target = "footnote:^${NOTES - 1}"
            waitForIdle()

            onNodeWithText("Note ${NOTES - 1}").assertIsDisplayed()
            onAllNodesWithText(text = "Note ", substring = true).fetchSemanticsNodes().size shouldBeLessThan SEEN
        }
    }

    test("the keys scroll a document after a click on its text") {
        val list = LazyListState()
        runComposeUiTest {
            setContent { Page(text = paragraphs, list = list) }
            onNodeWithText("Paragraph 1").performMouseInput { click() }
            press(Key.DirectionDown)

            list.isAtStart() shouldBe false
        }
    }
})
