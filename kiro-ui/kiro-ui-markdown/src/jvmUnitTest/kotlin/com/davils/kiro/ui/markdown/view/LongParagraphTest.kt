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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.markdown.fixture.Themed
import com.davils.kiro.ui.markdown.fixture.lines
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeLessThanOrEqualTo
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val LONG: Int = 12_000
private const val WORDS: Int = 2_500
private const val MOST: Int = 5_000

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.shownTexts(): List<String> {
    val laidOut = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)
    val nodes = onAllNodes(matcher = laidOut, useUnmergedTree = true).fetchSemanticsNodes()
    return nodes.flatMap { node -> node.config[SemanticsProperties.Text].map { text -> text.text } }
}

@OptIn(ExperimentalTestApi::class)
class LongParagraphTest : FunSpec({
    mapOf(
        "words" to "word ".repeat(WORDS).trim(),
        "one letter with many marks" to "a" + "\u0301".repeat(LONG),
        "joined letters" to "\u1100".repeat(LONG),
        "text in two directions" to "a\u0628".repeat(LONG),
    ).forEach { [name, text] ->
        listOf("" to text, "# " to text, "<a>" to "\n$text").forEach { [mark, content] ->
            test("is laid out piece by piece and complete: $name after '$mark'") {
                runComposeUiTest {
                    setContent {
                        Themed { Column(Modifier.verticalScroll(rememberScrollState())) { Markdown(mark + content) } }
                    }

                    val shown = shownTexts()
                    shown.size shouldBeGreaterThan 1
                    shown.forEach { piece -> piece.length shouldBeLessThanOrEqualTo MOST }
                    val letters = text.filterNot(Char::isWhitespace)
                    val whole = shown.joinToString("").filterNot(Char::isWhitespace)
                    whole.endsWith(letters) shouldBe true
                }
            }
        }
    }

    test("keeps its links, formats and line breaks in every piece") {
        val opened = mutableListOf<String>()
        val words = "word ".repeat(MOST)
        val text = lines("[first](https://a.b/1) $words **[last](https://a.b/2)**\\", "end")
        runComposeUiTest {
            setContent {
                Themed {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        Markdown(text = text, actions = MarkdownActions(onLink = { address -> opened += address }))
                    }
                }
            }

            shownTexts().size shouldBeGreaterThan 1
            listOf("first", "last").forEach { label ->
                onNodeWithContentDescription(label).performSemanticsAction(SemanticsActions.OnClick)
                waitForIdle()
            }
        }

        opened shouldBe listOf("https://a.b/1", "https://a.b/2")
    }
})
