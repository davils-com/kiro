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

package com.davils.kiro.ui.components.tagsinput

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.announcing
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.fixture.spoken
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val KOTLIN: String = "kotlin"
private const val REMOVE_KOTLIN: String = "Remove kotlin"
private const val WASM: String = "wasm"
private const val JS: String = "js"
private const val PLACEHOLDER: String = "Add a topic"
private const val CLEAR: String = "Remove all tags"

@Composable
private fun Subject(
    log: (List<String>) -> Unit = {},
    initial: List<String> = emptyList(),
    options: TagsInputOptions = TagsInputOptions(),
    enabled: Boolean = true,
) {
    var tags by remember { mutableStateOf(initial) }
    TagsInput(
        tags = tags,
        onTagsChange = { next ->
            tags = next
            log(next)
        },
        placeholder = PLACEHOLDER,
        options = options,
        enabled = enabled,
    )
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.type(text: String) {
    onNode(hasSetTextAction()).performTextInput(text)
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(keys: List<Key>) {
    keys.forEach { key ->
        onNode(hasSetTextAction()).performKeyInput { pressKey(key) }
        waitForIdle()
    }
}

@OptIn(ExperimentalTestApi::class)
class TagsInputTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("build the field from the medium control and the tags from the smallest one") {
            val style = TagsInputStyles.Default.resolve(light)

            style.height shouldBe light.sizes.md.height
            style.borderWidth shouldBe light.borders.thin
            style.ringWidth shouldBe light.focusRing.width
            style.disabledAlpha shouldBe light.disabledAlpha
            style.clearButton shouldBe ButtonStyles.Default.resolve(light, ButtonVariant.Ghost, ButtonSize.IconXs)
            style.clearIcon shouldBe Lucide.X
            style.tag.height shouldBe light.sizes.xs.height
            style.tag.container shouldBe light.colors.fill.soft
            style.tag.content shouldBe light.colors.content.strong
            style.tag.highlightContainer shouldBe light.colors.accent.solid
            style.tag.highlightContent shouldBe light.colors.accent.onSolid
            style.tag.removeIcon shouldBe Lucide.X
        }

        test("speak English by default") {
            val style = TagsInputStyles.Default.resolve(light)

            style.clearLabel shouldBe CLEAR
            style.cleared shouldBe "All tags removed"
            style.added(KOTLIN) shouldBe "Added: kotlin"
            style.removed(KOTLIN) shouldBe "Removed: kotlin"
            style.refused(KOTLIN) shouldBe "Not added: kotlin"
            style.tag.removeLabel(KOTLIN) shouldBe REMOVE_KOTLIN
        }
    }

    context("tags input") {
        test("turns what is typed into a tag on Enter and at the delimiter and empties the input") {
            val tags = runLoggingComposeUiTest<List<String>> { log ->
                setContent {
                    Themed { Subject(log = log) }
                }

                onNodeWithText(PLACEHOLDER).assertExists()
                type(KOTLIN)
                press(listOf(Key.Enter))
                onNode(hasSetTextAction()).assertTextEquals("")
                type(" wasm ,")
                onNode(hasSetTextAction()).assertTextEquals("")
                type(",")
                onNode(hasSetTextAction()).assertTextEquals("")
                onNodeWithText(KOTLIN).assertExists()
                onNodeWithText(WASM).assertExists()
                onNodeWithText(PLACEHOLDER).assertDoesNotExist()
            }

            tags shouldContainExactly listOf(listOf(KOTLIN), listOf(KOTLIN, WASM))
        }

        test("turns what is typed into a tag on the Enter key of the number pad") {
            val tags = runLoggingComposeUiTest<List<String>> { log ->
                setContent { Themed { Subject(log = log) } }

                type(KOTLIN)
                press(listOf(Key.NumPadEnter))
            }

            tags.single() shouldContainExactly listOf(KOTLIN)
        }

        test("splits a pasted text at the delimiter and at line breaks") {
            val tags = runLoggingComposeUiTest<List<String>> { log ->
                setContent {
                    Themed { Subject(log = log, options = TagsInputOptions(delimiter = ';')) }
                }

                type("kotlin; wasm\njs, ts")
                type(";")
            }

            tags.last() shouldContainExactly listOf(KOTLIN, WASM, "js, ts")
        }

        test("refuses a tag that is there, one too many and one the check does not take, and keeps it typed") {
            val options = TagsInputOptions(max = 2, validate = { tag -> tag.none(Char::isDigit) })

            val tags = runLoggingComposeUiTest<List<String>> { log ->
                setContent {
                    Themed { Subject(log = log, initial = listOf(KOTLIN), options = options) }
                }

                type(KOTLIN)
                press(listOf(Key.Enter))
                onNode(hasSetTextAction()).assertTextEquals(KOTLIN)
                type("2")
                press(listOf(Key.Enter))
                onNode(hasSetTextAction()).assertTextEquals("kotlin2")
                press(listOf(Key.Backspace, Key.Backspace, Key.Backspace, Key.Backspace, Key.Backspace, Key.Backspace))
                press(listOf(Key.Backspace))
                type("wasm,js,")
                onNode(hasSetTextAction()).assertTextEquals(JS)
            }

            tags shouldContainExactly listOf(listOf(KOTLIN, WASM))
        }

        test("highlights the last tag on Backspace in the empty input and removes it on the next one") {
            val tags = runLoggingComposeUiTest<List<String>> { log ->
                setContent {
                    Themed { Subject(log = log, initial = listOf(KOTLIN, WASM)) }
                }

                onNode(hasSetTextAction()).performClick()
                press(listOf(Key.Backspace))
                onNodeWithText(WASM).assertExists()
                press(listOf(Key.Backspace))
                onNodeWithText(WASM).assertDoesNotExist()
                onNode(hasSetTextAction()).assertIsFocused()
            }

            tags shouldContainExactly listOf(listOf(KOTLIN))
        }

        test("moves the highlight with the arrow keys, removes with Delete and lets go on Escape") {
            val tags = runLoggingComposeUiTest<List<String>> { log ->
                setContent {
                    Themed { Subject(log = log, initial = listOf(KOTLIN, WASM, JS)) }
                }

                onNode(hasSetTextAction()).performClick()
                press(listOf(Key.DirectionLeft, Key.DirectionLeft, Key.Delete))
                press(listOf(Key.DirectionRight, Key.Escape, Key.Delete))
                press(listOf(Key.DirectionLeft, Key.DirectionLeft, Key.DirectionLeft, Key.DirectionLeft, Key.Delete))
            }

            tags shouldContainExactly listOf(listOf(KOTLIN, JS), listOf(JS))
        }

        test("says which tag the keys highlight and which tags were added, refused and removed") {
            announcing(content = { Subject(initial = listOf(KOTLIN)) }) { announcer ->
                onNode(hasSetTextAction()).performClick()
                type("wasm,")
                type("wasm,")
                press(listOf(Key.Backspace, Key.Backspace, Key.Backspace, Key.Backspace))
                press(listOf(Key.Backspace, Key.Backspace))

                announcer.announcements.map { said -> said.first } shouldContainExactly listOf(
                    "Added: wasm",
                    "Not added: wasm",
                    WASM,
                    "Removed: wasm",
                )
            }
        }

        test("removes a tag with its button and all of them with the button at the end") {
            val tags = runLoggingComposeUiTest<List<String>> { log ->
                setContent {
                    Themed {
                        Subject(
                            log = log,
                            initial = listOf(KOTLIN, WASM, JS),
                            options = TagsInputOptions(isClearable = true),
                        )
                    }
                }

                onNodeWithContentDescription("Remove wasm").performClick()
                waitForIdle()
                onNodeWithText(WASM).assertDoesNotExist()
                onNodeWithContentDescription(CLEAR).performClick()
                waitForIdle()
                onNodeWithContentDescription(CLEAR).assertDoesNotExist()
            }

            tags shouldContainExactly listOf(listOf(KOTLIN, JS), emptyList())
        }

        test("shows no button for all tags unless the options ask for it") {
            runComposeUiTest {
                setContent {
                    Themed { Subject(initial = listOf(KOTLIN)) }
                }

                onNodeWithContentDescription(CLEAR).assertDoesNotExist()
            }
        }

        test("changes nothing while it is disabled") {
            val tags = runLoggingComposeUiTest<List<String>> { log ->
                setContent {
                    Themed {
                        Subject(
                            log = log,
                            initial = listOf(KOTLIN),
                            options = TagsInputOptions(isClearable = true),
                            enabled = false,
                        )
                    }
                }

                onNode(hasSetTextAction()).assertDoesNotExist()
                onNodeWithContentDescription(REMOVE_KOTLIN).assertIsNotEnabled()
                onNodeWithContentDescription(CLEAR).assertIsNotEnabled()
            }

            tags.shouldBeEmpty()
        }

        test("is named by its field, says its tags and reports the invalid state") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Field {
                            FieldLabel("Topics")
                            TagsInput(tags = listOf(KOTLIN, WASM), onTagsChange = {}, isInvalid = true)
                        }
                    }
                }

                val input = onNode(hasSetTextAction()).fetchSemanticsNode()
                input.spoken shouldBe "Topics, kotlin, wasm, invalid"
                input.config.getOrNull(SemanticsProperties.Error) shouldNotBe null
            }
        }

        test("is named by its placeholder outside of a field") {
            runComposeUiTest {
                setContent {
                    Themed { Subject() }
                }

                onNode(hasSetTextAction()).fetchSemanticsNode().spoken shouldBe PLACEHOLDER
            }
        }

        test("shows the texts of a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val style = tagsInputStyle()
                        TagsInput(
                            tags = listOf(KOTLIN),
                            onTagsChange = {},
                            options = TagsInputOptions(isClearable = true),
                            style = style.copy(
                                clearLabel = "Reset",
                                tag = style.tag.copy(container = Color.Red, removeLabel = { tag -> "Drop $tag" }),
                            ),
                        )
                    }
                }

                onNodeWithContentDescription("Reset").assertExists()
                onNodeWithContentDescription("Drop kotlin").assertExists()
            }
        }
    }

    context("tag") {
        test("shows its text and calls back when its button is pressed") {
            val removals = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed { TagsInputTag(text = KOTLIN, onRemove = { log(KOTLIN) }, isHighlighted = true) }
                }

                onNodeWithText(KOTLIN).assertExists()
                onNodeWithContentDescription(REMOVE_KOTLIN).performClick()
            }

            removals shouldContainExactly listOf(KOTLIN)
        }

        test("can not be removed while it is disabled") {
            runComposeUiTest {
                setContent {
                    Themed { TagsInputTag(text = KOTLIN, onRemove = {}, enabled = false) }
                }

                onNodeWithContentDescription(REMOVE_KOTLIN).assertIsNotEnabled()
            }
        }
    }
})
