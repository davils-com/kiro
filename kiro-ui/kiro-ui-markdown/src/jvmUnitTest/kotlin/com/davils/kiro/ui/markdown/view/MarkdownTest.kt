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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.markdown.Limits
import com.davils.kiro.ui.markdown.document.withTask
import com.davils.kiro.ui.markdown.fixture.Swatch
import com.davils.kiro.ui.markdown.fixture.Themed
import com.davils.kiro.ui.markdown.fixture.emptyTable
import com.davils.kiro.ui.markdown.fixture.isLink
import com.davils.kiro.ui.markdown.fixture.lines
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val LEVELS: Int = 6
private const val FILLED: Int = 4
private const val TABLES: Int = 20
private const val PICTURE: String = "Picture"
private const val MIDDLE: String = "Middle"
private val page: String = "Text\n\n".repeat(60)

class MarkdownTest : FunSpec({
    context("blocks") {
        test("show every kind of block with its text, and headings as headings") {
            val levels = (1..LEVELS).joinToString("\n") { level -> "${"#".repeat(level)} Level $level" }
            val inside = lines("Text", "", "> Quote", "", "- Point", "", "4. Number", "", "---")
            val text = lines(levels, inside, "```", "code", "```", "<div>html</div>")
            runComposeUiTest {
                setContent { Themed { Column(Modifier.verticalScroll(rememberScrollState())) { Markdown(text) } } }

                onAllNodes(isHeading()).assertCountEquals(LEVELS)
                listOf("Text", "Quote", "Point", "4.", "Number", "code", "<div>html</div>").forEach { shown ->
                    onNodeWithText(shown).assertExists()
                }
            }
        }

        test("name a callout in the language of the theme") {
            runComposeUiTest {
                setContent { Themed { Markdown("> [!TIP]\n> Read this") } }

                onNodeWithText("Tip").assertIsDisplayed()
                onNodeWithText("Read this").assertIsDisplayed()
            }
        }

        test("show a table whose cells name their column") {
            runComposeUiTest {
                setContent { Themed { Markdown("| Name |\n|---|\n| **Kiro** |") } }

                onNode(hasText("Name").and(hasText("Kiro"))).assertIsDisplayed()
            }
        }

        test("show many wide tables without content, on their own, in a quote and as a long text") {
            val tables = emptyTable.repeat(TABLES) + "End"
            val quoted = tables.lines().joinToString("\n") { line -> "> $line" }
            listOf(tables, quoted).forEach { text ->
                val state = MarkdownState().apply { update(text) }
                runComposeUiTest {
                    setContent {
                        Themed {
                            Column {
                                Box(Modifier.size(300.dp).verticalScroll(rememberScrollState())) { Markdown(text) }
                                Box(Modifier.size(300.dp)) { LazyMarkdown(state) }
                            }
                        }
                    }

                    onAllNodesWithText("End")[0].assertExists()
                }
            }
        }

        test("lay out no text for cells that are empty or missing") {
            val layouts = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)
            runComposeUiTest {
                val table = lines("| a | b | c |", "|---|---|---|", "| |", "| d | |", "|")
                setContent { Themed { Markdown(table) } }

                onAllNodes(matcher = layouts, useUnmergedTree = true).assertCountEquals(FILLED)
                onNode(hasText("a").and(hasText("d"))).assertIsDisplayed()
            }
        }
    }

    context("links") {
        test("are reached with the keyboard and hand over their address") {
            val opened = mutableListOf<String>()
            runComposeUiTest {
                val actions = MarkdownActions(onLink = { destination -> opened += destination })
                setContent { Themed { Markdown(text = "Read [the *guide*](https://kiro.dev).", actions = actions) } }

                val link = onNode(isLink("the guide"))
                link.requestFocus().performKeyInput { pressKey(Key.Enter) }
                link.performClick()
            }
            opened shouldContainExactly listOf("https://kiro.dev", "https://kiro.dev")
        }

        test("open with the system on their own, also when the system refuses") {
            val opened = mutableListOf<String>()
            val system = object : UriHandler {
                override fun openUri(uri: String) {
                    opened += uri
                    error("There is no browser.")
                }
            }
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalUriHandler provides system) { Themed { Markdown("<https://a.b>") } }
                }

                onNode(isLink("https://a.b")).performClick()
                waitForIdle()
            }
            opened shouldContainExactly listOf("https://a.b")
        }

        test("are text when their address is not allowed") {
            runComposeUiTest {
                setContent { Themed { Markdown("[run](javascript:alert(1)) [file](file:///etc/passwd)") } }

                onNodeWithText("run file").assertIsDisplayed()
                onNode(isLink("run")).assertDoesNotExist()
                onNode(isLink("file")).assertDoesNotExist()
            }
        }

        test("lead to a heading of the document") {
            val text = "[Down](#the-end)\n\n$page## The end"
            runComposeUiTest {
                setContent {
                    Themed { Box(Modifier.height(200.dp).verticalScroll(rememberScrollState())) { Markdown(text) } }
                }

                onNodeWithText("The end").assertIsNotDisplayed()
                onNode(isLink("Down")).performClick()
                onNodeWithText("The end").assertIsDisplayed()
            }
        }
    }

    context("footnotes") {
        test("are reached from the text and lead back to it") {
            val text = "Start[^a]\n\n$page[^a]: The note"
            runComposeUiTest {
                setContent {
                    Themed { Box(Modifier.height(200.dp).verticalScroll(rememberScrollState())) { Markdown(text) } }
                }

                onNode(isLink("Footnote 1")).performClick()
                onNodeWithText("The note").assertIsDisplayed()
                onNodeWithContentDescription("Back to the text").performClick()
                onNodeWithText("Start1").assertIsDisplayed()
            }
        }
    }

    context("tasks") {
        test("can only be read without an action") {
            runComposeUiTest {
                setContent { Themed { Markdown("- [x] Done") } }

                onNode(isToggleable()).assertIsNotEnabled()
            }
        }

        test("change the text they come from") {
            var text by mutableStateOf("- [x] Done\n- [ ] Open")
            runComposeUiTest {
                val actions = MarkdownActions(onTask = { item, isChecked -> text = text.withTask(item, isChecked) })
                setContent { Themed { Markdown(text = text, actions = actions) } }

                onNode(isToggleable().and(hasContentDescription("Open"))).performClick()
                onNode(isToggleable().and(hasContentDescription("Done"))).performClick()
            }
            text shouldBe "- [ ] Done\n- [x] Open"
        }
    }

    context("images") {
        test("show their description until the application gives them") {
            var painter by mutableStateOf<Painter?>(null)
            runComposeUiTest {
                val images = ImageSource { image -> painter.takeIf { image.destination == "a.png" } }
                val text = "![$PICTURE](a.png)\n\nIn ![Icon](a.png) text"
                setContent { Themed { Markdown(text = text, images = images) } }

                onNodeWithText(PICTURE).assertIsDisplayed()
                onNodeWithText("In Icon text").assertIsDisplayed()

                painter = Swatch(Size(width = 40f, height = 20f))
                waitForIdle()

                onNodeWithText(PICTURE).assertDoesNotExist()
                onNodeWithContentDescription(PICTURE).assertIsDisplayed()
            }
        }

        test("without a size show their description") {
            runComposeUiTest {
                val images = ImageSource { _ -> Swatch(Size.Unspecified) }
                setContent { Themed { Markdown(text = "![$PICTURE](a.png)", images = images) } }

                onNodeWithText(PICTURE).assertIsDisplayed()
            }
        }
    }

    context("states") {
        test("say that a text is too long") {
            runComposeUiTest {
                val state = MarkdownState()
                setContent { Themed { Markdown(state) } }

                state.append("a".repeat(Limits.TEXT + 1))
                onNodeWithText("This text is too long to be shown.").assertIsDisplayed()
            }
        }

        test("read a long text beside the user interface") {
            runComposeUiTest {
                val text = "x\n\n" + "<!-- a -->".repeat(6_000)
                setContent { Themed { Box(Modifier.size(100.dp)) { LazyMarkdown(rememberMarkdownState(text)) } } }

                waitUntilExactlyOneExists(matcher = hasText("x"), timeoutMillis = 10_000)
            }
        }
    }

    context("a lazy document") {
        val text = lines("# Start", "", "$page## $MIDDLE", "", "${page}End[^a]", "", "[^a]: Note")

        test("scrolls to a heading and to a footnote and back") {
            runComposeUiTest {
                val state = MarkdownState()
                val jumps = mutableListOf<Boolean>()
                var target by mutableStateOf("start")
                state.update(text)
                setContent {
                    Themed {
                        LaunchedEffect(target) { jumps += state.jumpTo(target) }
                        Column {
                            MarkdownContents(state)
                            LazyMarkdown(state = state, modifier = Modifier.height(200.dp))
                        }
                    }
                }
                onAllNodesWithText(MIDDLE).assertCountEquals(1)
                onNodeWithText(MIDDLE).performClick()
                onAllNodesWithText(MIDDLE).assertCountEquals(2)
                target = "footnote:^A"
                onNodeWithText("Note").assertIsDisplayed()
                onNodeWithContentDescription("Back to the text").performClick()
                onNodeWithText("End1").assertIsDisplayed()
                target = "nowhere"
                waitForIdle()
                jumps shouldContainExactly listOf(true, true, false)
            }
        }
    }
})
