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

package com.davils.kiro.ui.diagram.view

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.ComponentStyles
import com.davils.kiro.ui.diagram.fixture.Dense
import com.davils.kiro.ui.diagram.fixture.Themed
import com.davils.kiro.ui.diagram.fixture.lines
import com.davils.kiro.ui.diagram.markdown.markdownDiagrams
import com.davils.kiro.ui.markdown.parser.MarkdownParser
import com.davils.kiro.ui.markdown.view.Markdown
import com.davils.kiro.ui.markdown.view.MarkdownState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

private const val UNKNOWN: String = "gantt"

private const val OPENING: String = "```mermaid"

private const val CLOSING: String = "```"

private const val FLOWCHART: String = "Flowchart"
private const val HEAD: String = "graph LR"
private const val DENSEST: Float = 4f
private const val ROW: Int = 190
private const val WORDS: Int = 20
private const val LONG: Int = 5_000

private val wide: String = List(12) { index -> "n$index" }.joinToString(separator = " --> ")

private fun stateOf(text: String): MarkdownState {
    val state = MarkdownState(MarkdownParser(listOf(markdownDiagrams())))
    state.update(text)
    return state
}

private fun ComposeUiTest.colorsOf(description: String): List<Color> {
    val image = onNodeWithContentDescription(description, substring = true).captureToImage()
    return image.toPixelMap().buffer.map(::Color)
}

private val everyShape: String = lines(
    "graph TD",
    "A[a] --> B(b) --x C([c]) --o D[[d]] <--> E[(e)] -.-> F((f)) ==> G(((g)))",
    """A --> H{h} --- I{{i}} --> J[/j/] --> K[\k\] --> L[/l\] --> M[\m/] --> N>n]""",
    "subgraph Group",
    "A",
    "end",
    "N -->|again| N",
)
private val everyState: String =
    lines("stateDiagram-v2", "[*] --> A", "state f <<fork>>", "A --> f", "f --> [*]", "note right of A : Look")
private val everyStep: String = lines(
    "sequenceDiagram",
    "actor A",
    "A-)+B: a",
    "loop often",
    "B--xA: b",
    "Note over A: c",
    "end",
)

private fun SemanticsNodeInteraction.shownText(): String {
    val texts = fetchSemanticsNode().config[SemanticsProperties.Text]
    return texts.joinToString(separator = "\n") { text -> text.text }
}

class DiagramTest : FunSpec({
    val kinds = mapOf(FLOWCHART to everyShape, "State diagram" to everyState, "Sequence diagram" to everyStep)
    kinds.forEach { [kind, source] ->
        test("a ${kind.lowercase()} is a picture that is said in words, drawn in the colors of its style") {
            val changed = DiagramStyles { theme ->
                val style = DiagramStyles.Default.resolve(theme)
                style.copy(line = style.line.copy(color = Color.Red), node = style.node.copy(fill = Color.Green))
            }
            val styles = ComponentStyles.Default.with(DiagramStyleKey) { _, _ -> changed }
            val theme = Theme.light().copy(components = styles)
            runComposeUiTest {
                setContent { Themed(theme) { Diagram(source) } }

                val node = onNodeWithContentDescription(kind, substring = true)
                node.assertIsDisplayed()
                node.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Image))
                val colors = colorsOf(kind)
                colors shouldContain Color.Red
                colors shouldContain Color.Green
            }
        }
    }

    test("a pie shows its title and is said slice by slice") {
        val slices = List(10) { index -> """"$index" : 1""" }
        val source = lines("pie title Alarms", slices.joinToString("\n"))
        runComposeUiTest {
            setContent { Themed { Diagram(source) } }
            onNodeWithContentDescription("Pie chart. Alarms. 0, 10%", substring = true).assertIsDisplayed()
        }
    }

    test("a pie of one slice is whole") {
        runComposeUiTest {
            setContent { Themed { Diagram(lines("pie", "\"a\" : 1")) } }
            onNodeWithContentDescription("Pie chart. a, 100%").assertIsDisplayed()
        }
    }

    context("a diagram that is larger than a window can hold") {
        val names = List(ROW) { index -> "n$index[${"wide ".repeat(WORDS)}]" }
        val row = lines(HEAD, names.zipWithNext { from, to -> "$from ---------> $to" }.joinToString("\n"))
        listOf(1f, 2f, DENSEST).forEach { density ->
            test("shows its source and is said in words at a density of $density") {
                runComposeUiTest {
                    setContent { Themed { Dense(density = density) { Diagram(row) } } }
                    val node = onNode(hasContentDescription(value = FLOWCHART, substring = true))
                    node.assertIsDisplayed()
                    if (density == DENSEST) node.shownText() shouldBe row
                }
            }
        }

        test("shows its source in Markdown") {
            runComposeUiTest {
                val state = stateOf(lines(OPENING, row, CLOSING))
                setContent { Themed { Dense(density = 4f) { Markdown(state) } } }
                val node = onNode(hasContentDescription(value = FLOWCHART, substring = true))
                node.shownText() shouldBe row
            }
        }

        test("may have a title, names and slices as long as its text") {
            val long = "wide".repeat(LONG)
            val sources = listOf(
                lines("pie title $long", "\"a\" : 1"),
                lines("pie", "\"$long\" : 1"),
                lines("graph TD", "a[$long]"),
                lines("sequenceDiagram", "participant $long", "Note over $long: b"),
            )
            sources.forEach { source ->
                runComposeUiTest {
                    setContent { Themed { Dense(density = 4f) { Markdown(stateOf(lines(OPENING, source, CLOSING))) } } }
                    onRoot().assertExists()
                }
            }
        }
    }

    test("a long text that is no diagram shows its source line by line, however long it is") {
        val source = UNKNOWN + "\n" + "a".repeat(LONG) + "\n" + "b".repeat(LONG)
        runComposeUiTest {
            setContent { Themed { Diagram(source) } }
            onNodeWithText(UNKNOWN).assertExists()
            onNodeWithText("a".repeat(LONG)).assertExists()
            onNodeWithText("b".repeat(LONG)).assertExists()
        }
    }

    test("a diagram that cannot be read shows its source") {
        runComposeUiTest {
            setContent { Themed { Diagram(UNKNOWN) } }
            onNodeWithText(UNKNOWN).assertIsDisplayed()
        }
    }

    test("in Markdown a block of code in the language mermaid is a diagram that scrolls") {
        runComposeUiTest {
            val state = stateOf(lines(OPENING, HEAD, wide, CLOSING, "", OPENING, UNKNOWN, CLOSING))
            setContent { Themed { Markdown(state = state, modifier = Modifier.width(300.dp)) } }

            onNodeWithContentDescription(FLOWCHART, substring = true).assertExists()
            onNodeWithText(UNKNOWN, substring = true).assertExists()
            val scrolling = onAllNodes(hasScrollAction())
            scrolling.onFirst().assertExists()
        }
    }

    test("in Markdown the keyboard stops at a diagram that is too wide") {
        runComposeUiTest {
            val state = stateOf(lines(OPENING, HEAD, wide, CLOSING))
            setContent { Themed { Markdown(state = state, modifier = Modifier.width(300.dp)) } }
            onRoot().performKeyInput { pressKey(Key.Tab) }

            onNodeWithContentDescription("Diagram").assertIsFocused()
        }
    }
})
