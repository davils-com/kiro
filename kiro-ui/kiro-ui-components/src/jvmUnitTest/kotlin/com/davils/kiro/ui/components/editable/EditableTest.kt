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

package com.davils.kiro.ui.components.editable

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Pencil
import com.davils.kiro.ui.icons.lucide.X
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val TITLE: String = "Quarterly report"
private const val RENAMED: String = "Annual report"
private const val EDIT: String = "Edit"
private const val SAVE: String = "Save"
private const val CANCEL: String = "Cancel"
private const val OTHER: String = "other"

@Composable
private fun Subject(
    log: (String) -> Unit,
    options: EditableOptions = EditableOptions(),
    initial: String = TITLE,
    enabled: Boolean = true,
) {
    Themed {
        Column {
            var title by remember { mutableStateOf(initial) }
            Editable(
                value = title,
                onValueChange = { next ->
                    title = next
                    log(next)
                },
                modifier = Modifier.testTag(TAG),
                placeholder = "Untitled",
                options = options,
                enabled = enabled,
            )
            Box(modifier = Modifier.size(24.dp).testTag(OTHER).focusable())
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.type(text: String) {
    waitForIdle()
    onNode(hasSetTextAction()).performTextReplacement(text)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.inputs(): List<SemanticsNode> = onAllNodes(hasSetTextAction()).fetchSemanticsNodes()

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(key: Key) {
    onNode(hasSetTextAction()).performKeyInput { pressKey(key) }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class EditableTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take the control size, the text size and the buttons of their size from the theme") {
            val buttons = ButtonStyles.Default
            val default = EditableStyles.Default.resolve(light, EditableSize.Default)
            val small = EditableStyles.Default.resolve(light, EditableSize.Sm)
            val large = EditableStyles.Default.resolve(light, EditableSize.Lg)

            default.height shouldBe light.sizes.md.height
            small.height shouldBe light.sizes.sm.height
            large.height shouldBe light.sizes.lg.height
            default.text.textStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            small.text.textStyle.fontSize shouldBe light.typography.scale.xs.fontSize
            large.text.textStyle.fontSize shouldBe light.typography.scale.lg.fontSize
            default.button shouldBe buttons.resolve(light, ButtonVariant.Ghost, ButtonSize.IconSm)
            small.button shouldBe buttons.resolve(light, ButtonVariant.Ghost, ButtonSize.IconXs)
            large.button shouldBe buttons.resolve(light, ButtonVariant.Ghost, ButtonSize.Icon)
        }

        test("take pencil, check and cross and English labels") {
            val style = EditableStyles.Default.resolve(light, EditableSize.Default)

            style.editIcon shouldBe Lucide.Pencil
            style.submitIcon shouldBe Lucide.Check
            style.cancelIcon shouldBe Lucide.X
            listOf(style.editLabel, style.submitLabel, style.cancelLabel).shouldContainExactly(EDIT, SAVE, CANCEL)
            style.ringWidth shouldBe light.focusRing.width
            style.disabledAlpha shouldBe light.disabledAlpha
        }

        test("refuse a size they do not know") {
            shouldThrow<IllegalArgumentException> { EditableStyles.Default.resolve(light, Unknown) }
        }
    }

    context("editable") {
        test("becomes an input on a click, takes the text on Enter and gives the focus back to the text") {
            val titles = runLoggingComposeUiTest<String> { log ->
                setContent { Subject(log = log) }

                onNodeWithText(TITLE).performClick()
                waitForIdle()
                onNode(hasSetTextAction()).assertIsFocused()
                onNode(hasSetTextAction()).assertTextEquals(TITLE)
                type(RENAMED)
                press(Key.Enter)
                inputs().shouldBeEmpty()
                onNodeWithText(RENAMED).assertIsFocused()
            }

            titles shouldContainExactly listOf(RENAMED)
        }

        test("starts with Enter and F2 on the focused text and drops the draft on Escape") {
            val titles = runLoggingComposeUiTest<String> { log ->
                setContent { Subject(log = log) }

                onNodeWithText(TITLE).requestFocus()
                onNodeWithText(TITLE).performKeyInput { pressKey(Key.Enter) }
                type(RENAMED)
                press(Key.Escape)
                onNodeWithText(TITLE).assertIsFocused()
                onNodeWithText(TITLE).performKeyInput { pressKey(Key.F2) }
                waitForIdle()
                onNode(hasSetTextAction()).assertTextEquals(TITLE)
            }

            titles.shouldBeEmpty()
        }

        test("takes the draft when the focus leaves") {
            val titles = runLoggingComposeUiTest<String> { log ->
                setContent { Subject(log = log) }

                onNodeWithText(TITLE).performClick()
                type(RENAMED)
                onNodeWithTag(OTHER).requestFocus()
                waitForIdle()
                onNodeWithText(RENAMED).assertExists()
                onNodeWithTag(OTHER).assertIsFocused()
            }

            titles shouldContainExactly listOf(RENAMED)
        }

        test("drops the draft when the focus leaves and the options say so") {
            val titles = runLoggingComposeUiTest<String> { log ->
                setContent { Subject(log = log, options = EditableOptions(isSubmittedOnBlur = false)) }

                onNodeWithText(TITLE).performClick()
                type(RENAMED)
                onNodeWithTag(OTHER).requestFocus()
                waitForIdle()
                onNodeWithText(TITLE).assertExists()
            }

            titles.shouldBeEmpty()
        }

        test("waits for a double click when the options ask for one") {
            runComposeUiTest {
                setContent {
                    Subject(log = {}, options = EditableOptions(activation = EditableActivation.DoubleClick))
                }

                onNodeWithText(TITLE).performClick()
                waitForIdle()
                inputs().shouldBeEmpty()
                onNodeWithText(TITLE).performMouseInput { doubleClick() }
                waitForIdle()
                onNode(hasSetTextAction()).assertTextEquals(TITLE)
            }
        }

        test("starts, takes and drops the draft with its buttons, which leave the focus in the input") {
            val titles = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Subject(log = log, options = EditableOptions(isSubmittedOnBlur = false, hasControls = true))
                }

                onNodeWithContentDescription(EDIT).performClick()
                type(RENAMED)
                onNodeWithContentDescription(SAVE).performClick()
                waitForIdle()
                onNodeWithText(RENAMED).assertIsFocused()
                onNodeWithContentDescription(EDIT).performClick()
                type(TITLE)
                onNodeWithContentDescription(CANCEL).performClick()
                waitForIdle()
                onNodeWithText(RENAMED).assertExists()
                onNodeWithContentDescription(EDIT).assertExists()
            }

            titles shouldContainExactly listOf(RENAMED)
        }

        test("keeps its footprint when it becomes an input") {
            runComposeUiTest {
                setContent { Subject(log = {}) }

                val shown = onNodeWithTag(TAG).fetchSemanticsNode().size
                onNodeWithText(TITLE).performClick()
                waitForIdle()
                onNode(hasSetTextAction()).assertExists()

                onNodeWithTag(TAG).fetchSemanticsNode().size shouldBe shown
            }
        }

        test("shows its placeholder for an empty value and starts with an empty input") {
            runComposeUiTest {
                setContent { Subject(log = {}, initial = "") }

                onNodeWithText("Untitled").performClick()
                waitForIdle()
                onNode(hasSetTextAction()).assertIsFocused()
                onNodeWithText(TITLE).assertDoesNotExist()
            }
        }

        test("is named after what it does while it shows no text at all") {
            runComposeUiTest {
                setContent {
                    Themed { Editable(value = "", onValueChange = {}) }
                }

                onNodeWithContentDescription(EDIT).performClick()
                waitForIdle()
                onNode(hasSetTextAction()).assertIsFocused()
            }
        }

        test("stays a text while it is disabled") {
            runComposeUiTest {
                setContent {
                    Subject(log = {}, options = EditableOptions(hasControls = true), enabled = false)
                }

                onNodeWithText(TITLE).assertIsNotEnabled()
                onNodeWithContentDescription(EDIT).assertIsNotEnabled()
            }
        }

        test("shows the label of a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Editable(
                            value = TITLE,
                            onValueChange = {},
                            options = EditableOptions(hasControls = true),
                            style = editableStyle(EditableSize.Sm).copy(editLabel = "Rename"),
                        )
                    }
                }

                onNodeWithContentDescription("Rename").assertExists()
            }
        }
    }

    context("disabled field") {
        test("ends the editing and drops the draft") {
            var isEnabled by mutableStateOf(true)
            val titles = runLoggingComposeUiTest<String> { log ->
                setContent { Subject(log = log, enabled = isEnabled) }

                onNodeWithText(TITLE).performClick()
                type(RENAMED)
                isEnabled = false
                waitForIdle()
                onNode(hasSetTextAction()).assertDoesNotExist()
                onNodeWithText(TITLE).assertExists()
            }

            titles shouldBe emptyList()
        }

        test("follows a new text of the caller and reports nothing for what nobody typed") {
            var title by mutableStateOf(TITLE)
            val titles = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed {
                        Column {
                            Editable(value = title, onValueChange = log, modifier = Modifier.testTag(TAG))
                            Box(modifier = Modifier.size(24.dp).testTag(OTHER).focusable())
                        }
                    }
                }

                onNodeWithTag(TAG).performClick()
                waitForIdle()
                title = RENAMED
                waitForIdle()
                onNode(hasSetTextAction()).assertTextEquals(RENAMED)
                onNodeWithTag(OTHER).requestFocus()
                waitForIdle()
                onNodeWithTag(TAG).performClick()
                waitForIdle()
                title = TITLE
                waitForIdle()
                press(Key.Enter)
            }

            titles.shouldBeEmpty()
        }

        test("drops what was typed over another text") {
            var title by mutableStateOf(TITLE)
            val titles = runLoggingComposeUiTest<String> { log ->
                setContent { Themed { Editable(value = title, onValueChange = log, modifier = Modifier.testTag(TAG)) } }

                onNodeWithTag(TAG).performClick()
                type("Draft")
                title = RENAMED
                waitForIdle()
                onNode(hasSetTextAction()).assertTextEquals(RENAMED)
                press(Key.Enter)
            }

            titles.shouldBeEmpty()
        }
    }
})
