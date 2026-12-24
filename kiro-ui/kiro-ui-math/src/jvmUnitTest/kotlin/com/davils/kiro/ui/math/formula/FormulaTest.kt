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

package com.davils.kiro.ui.math.formula

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.sp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.ComponentStyles
import com.davils.kiro.ui.markdown.parser.MarkdownParser
import com.davils.kiro.ui.markdown.view.Markdown
import com.davils.kiro.ui.markdown.view.MarkdownState
import com.davils.kiro.ui.math.fixture.TAG
import com.davils.kiro.ui.math.fixture.Themed
import com.davils.kiro.ui.math.fixture.lines
import com.davils.kiro.ui.math.markdown.markdownFormulas
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.comparables.shouldBeGreaterThan

private const val HALF: String = """\frac{1}{2}"""
private const val NOTHING: String = """\nothing"""
private const val SPOKEN: String = "1 over 2"

private fun stateOf(text: String): MarkdownState {
    val state = MarkdownState(MarkdownParser(listOf(markdownFormulas())))
    state.update(text)
    return state
}

class FormulaTest : FunSpec({
    test("a formula is a picture that is said in words, drawn in the color of its style") {
        val red = FormulaStyles { theme ->
            val style = FormulaStyles.Default.resolve(theme)
            style.copy(color = Color.Red, textStyle = style.textStyle.copy(fontSize = 40.sp))
        }
        val theme = Theme.light().copy(components = ComponentStyles.Default.with(FormulaStyleKey) { _, _ -> red })
        runComposeUiTest {
            setContent { Themed(theme) { Formula(source = """$HALF + \text{ab}""", isDisplay = true) } }

            val node = onNodeWithContentDescription("1 over 2 plus ab")
            node.assertIsDisplayed()
            node.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Image))
            val pixels = node.captureToImage().toPixelMap()
            pixels.buffer.map(::Color) shouldContain Color.Red
        }
    }

    test("a formula on its own is higher than one in a line") {
        runComposeUiTest {
            setContent {
                Themed {
                    Row {
                        Formula(source = HALF, modifier = Modifier.testTag("line"))
                        Formula(source = HALF, modifier = Modifier.testTag(TAG), isDisplay = true)
                    }
                }
            }
            val line = onNodeWithTag("line").getBoundsInRoot()
            onNodeWithTag(TAG).getBoundsInRoot().height shouldBeGreaterThan line.height
        }
    }

    test("a formula that cannot be read shows its source") {
        runComposeUiTest {
            setContent { Themed { Formula(NOTHING) } }
            onNodeWithText(NOTHING).assertIsDisplayed()
        }
    }

    context("in Markdown") {
        test("a formula stands in the text, on its own and in a block of code") {
            runComposeUiTest {
                val block = lines("$$", "y^2", "$$")
                val code = lines("```math", "x^2", "```")
                val text = lines("Half is $$HALF$.", "", block, "", code, "", "$$ z^2 $$")
                setContent { Themed { Markdown(stateOf(text)) } }

                onNodeWithContentDescription(SPOKEN).assertIsDisplayed()
                listOf("x", "y", "z").forEach { name ->
                    onNodeWithContentDescription("$name squared").assertIsDisplayed()
                }
            }
        }

        test("one that is too wide scrolls, and the keyboard stops at it") {
            val long = List(60) { "a" }.joinToString(separator = "+")
            runComposeUiTest {
                setContent { Themed { Markdown(state = stateOf("$$\n$long\n$$"), modifier = Modifier.width(200.dp)) } }
                onRoot().performKeyInput { pressKey(Key.Tab) }

                onNodeWithContentDescription("Formula").assertIsFocused()
            }
        }

        test("one that cannot be read shows its source") {
            runComposeUiTest {
                val line = "a $$NOTHING$ b"
                val block = lines("$$", NOTHING, "$$")
                setContent { Themed { Markdown(stateOf(lines(line, "", block))) } }
                onNodeWithText(line).assertIsDisplayed()
                onNodeWithText(block).assertIsDisplayed()
            }
        }
    }
})
