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

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.ComponentStyles
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.plainText
import com.davils.kiro.ui.markdown.extension.BlockSyntax
import com.davils.kiro.ui.markdown.extension.InlineDrawing
import com.davils.kiro.ui.markdown.extension.markdownExtension
import com.davils.kiro.ui.markdown.fixture.Formula
import com.davils.kiro.ui.markdown.fixture.FormulaReader
import com.davils.kiro.ui.markdown.fixture.Mention
import com.davils.kiro.ui.markdown.fixture.MentionSyntax
import com.davils.kiro.ui.markdown.fixture.TAG
import com.davils.kiro.ui.markdown.fixture.Themed
import com.davils.kiro.ui.markdown.fixture.lines
import com.davils.kiro.ui.markdown.parser.MarkdownParser
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly

private const val FORMULA: String = "$$\nx\n$$"
private val formulas = BlockSyntax { line -> FormulaReader().takeIf { line == "$$" } }

class ExtensionViewTest : FunSpec({
    context("blocks") {
        test("of an extension are drawn by it, with the parts of the document") {
            val extension = markdownExtension("formula") {
                block(formulas)
                showBlock { block ->
                    val formula = block as? Formula
                    formula?.let { found -> { Text("${document.blocks.size} blocks: ${found.source.length}") } }
                }
            }
            runComposeUiTest {
                val state = MarkdownState(MarkdownParser(listOf(extension)))
                state.update("Text\n\n$FORMULA")
                setContent { Themed { Markdown(state) } }

                onNodeWithText("2 blocks: 7").assertIsDisplayed()
                onNodeWithText(FORMULA).assertDoesNotExist()
            }
        }

        test("without a view, or whose view breaks, show their source") {
            val extension = markdownExtension("formula") {
                block(formulas)
                showBlock { _ -> error("This view breaks on purpose.") }
            }
            runComposeUiTest {
                val state = MarkdownState(MarkdownParser(listOf(extension)))
                state.update(FORMULA)
                setContent { Themed { Markdown(state) } }

                onNodeWithText(FORMULA).assertIsDisplayed()
            }
        }

        test("of Markdown can be drawn anew, such as code of one language") {
            val extension = markdownExtension("chart") {
                showBlock { block ->
                    val chart = (block as? MarkdownBlock.Code)?.takeIf { code -> code.language == "chart" }
                    chart?.let { code -> { Text("Chart of ${code.code}") } }
                }
            }
            runComposeUiTest {
                val state = MarkdownState(MarkdownParser(listOf(extension)))
                state.update(lines("```chart", "1,2", "```", "", "```", "plain", "```"))
                setContent { Themed { Markdown(state) } }

                onNodeWithText("Chart of 1,2").assertIsDisplayed()
                onNodeWithText("plain").assertIsDisplayed()
            }
        }
    }

    context("parts of a text") {
        test("are drawn as text or as a box, and show their source otherwise") {
            val room = Placeholder(
                width = 2.em,
                height = 1.em,
                placeholderVerticalAlign = PlaceholderVerticalAlign.Center,
            )
            val drawings = mapOf(
                "text" to InlineDrawing.Text(AnnotatedString("Person")),
                "box" to InlineDrawing.Box(placeholder = room, description = "Box") {
                    Text(text = "", modifier = Modifier.fillMaxSize().testTag(TAG))
                },
            )
            val extension = markdownExtension("mention") {
                inline(MentionSyntax)
                showInline { inline ->
                    val drawing = (inline as? Mention)?.let { mention -> drawings[mention.name] }
                    drawing?.let { found -> { found } }
                }
            }
            runComposeUiTest {
                val state = MarkdownState(MarkdownParser(listOf(extension)))
                state.update("A @text, @other\n\n@box")
                setContent { Themed { Markdown(state) } }

                onNodeWithText("A Person, @other").assertIsDisplayed()
                onNodeWithTag(TAG).assertIsDisplayed()
            }
        }
    }

    test("a text that grows draws the finished blocks once") {
        val drawn = mutableListOf<String>()
        val extension = markdownExtension("count") {
            showBlock { block ->
                val heading = block as? MarkdownBlock.Heading
                heading?.let { shown ->
                    {
                        SideEffect { drawn += shown.content.plainText() }
                        Inlines(shown.content)
                    }
                }
            }
        }
        runComposeUiTest {
            val state = MarkdownState(MarkdownParser(listOf(extension)))
            state.update("# Title\n\nText")
            setContent { Themed { Markdown(state) } }
            waitForIdle()

            listOf(" and", " more", "\n\nEnd").forEach { more ->
                state.append(more)
                waitForIdle()
            }
            onNodeWithText("End").assertIsDisplayed()
        }
        drawn shouldContainExactly listOf("Title")
    }

    test("a changed style reaches every document of a theme") {
        val styles = MarkdownStyles { theme -> MarkdownStyles.Default.resolve(theme).copy(imageGap = 7.dp) }
        val changed = Theme.light().copy(
            components = ComponentStyles.Default.with(MarkdownStyleKey) { _, _ -> styles },
        )
        val gaps = mutableListOf<Dp>()
        runComposeUiTest {
            setContent { Themed(changed) { gaps += markdownStyle().imageGap } }
            waitForIdle()
        }
        gaps shouldContainExactly listOf(7.dp)
    }
})
