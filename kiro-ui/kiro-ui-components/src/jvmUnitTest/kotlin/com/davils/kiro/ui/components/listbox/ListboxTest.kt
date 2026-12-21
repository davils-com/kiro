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

package com.davils.kiro.ui.components.listbox

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.formatsOf
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val APPLE: String = "Apple"
private const val APRICOT: String = "Apricot"
private const val BANANA: String = "Banana"
private const val CHERRY: String = "Cherry"
private const val MARK: String = "mark"
private const val TYPING_PAUSE_MILLIS: Long = 5_000

@Composable
private fun Fruits(
    log: (Set<String>) -> Unit,
    isMultiple: Boolean = false,
    columns: Int = 1,
    enabled: Boolean = true,
) {
    var selected by remember { mutableStateOf(emptySet<String>()) }
    Listbox(
        selected = selected,
        onSelectedChange = { next ->
            selected = next
            log(next)
        },
        modifier = Modifier.testTag(TAG),
        isMultiple = isMultiple,
        columns = columns,
        enabled = enabled,
    ) {
        option(value = APPLE, label = APPLE)
        option(value = APRICOT, label = APRICOT)
        option(value = BANANA, label = BANANA, enabled = false)
        option(value = CHERRY, label = CHERRY)
    }
}

private fun List<Set<String>>.written(): String =
    joinToString(separator = " | ") { chosen -> chosen.sorted().joinToString(separator = ",") }

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(key: Key) {
    onNode(isFocused()).performKeyInput { pressKey(key) }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.focusedText(): String? {
    val node = onNode(isFocused()).fetchSemanticsNode()
    val texts = node.config.getOrNull(SemanticsProperties.Text)
    return texts?.firstOrNull()?.text
}

@OptIn(ExperimentalTestApi::class)
class ListboxTest : FunSpec({
    val light = Theme.light()
    val styles = ListboxStyles.Default

    context("styles") {
        test("take the sizes, the colors and the icon from the theme") {
            val style = styles.resolve(light, ListboxSize.Default)
            val small = styles.resolve(light, ListboxSize.Sm)

            style.optionHeight shouldBe light.sizes.md.height
            small.optionHeight shouldBe light.sizes.sm.height
            style.optionPadding shouldBe light.sizes.md.padding
            style.iconSize shouldBe light.sizes.md.icon
            style.containerColor shouldBe light.colors.surface.canvas
            style.border.color shouldBe light.colors.stroke.default
            style.border.width shouldBe light.borders.thin
            style.optionColor.selected shouldBe light.colors.fill.soft
            style.outline.color shouldBe light.colors.stroke.focus
            style.indicatorIcon shouldBe Lucide.Check
            style.disabledAlpha shouldBe light.disabledAlpha
        }

        test("speak the language of the theme") {
            styles.resolve(light, ListboxSize.Default).emptyText shouldBe "No options"
            val german = light.copy(formats = formatsOf("de"))
            styles.resolve(german, ListboxSize.Default).emptyText shouldBe "Keine Optionen"
        }

        test("refuse a size without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown) }
                .message shouldBe "No default style for the listbox size $Unknown."
        }
    }

    context("choosing") {
        test("keeps exactly the option that is pressed") {
            val chosen = runLoggingComposeUiTest<Set<String>> { log ->
                setContent { Themed { Fruits(log = log) } }

                onNodeWithText(APRICOT).performClick()
                onNodeWithText(APRICOT).assertIsSelected()
                onNodeWithText(CHERRY).performClick()
                onNodeWithText(CHERRY).performClick()
                onNodeWithText(CHERRY).assertIsSelected()
            }

            chosen.written() shouldBe "Apricot | Cherry | Cherry"
        }

        test("toggles every option that is pressed where several can be chosen") {
            val chosen = runLoggingComposeUiTest<Set<String>> { log ->
                setContent { Themed { Fruits(log = log, isMultiple = true) } }

                onNodeWithText(APPLE).performClick()
                onNodeWithText(CHERRY).performClick()
                onNodeWithText(APPLE).assertIsOn()
                onNodeWithText(APPLE).performClick()
                onNodeWithText(APPLE).assertIsOff()
                onNodeWithText(CHERRY).assertIsOn()
            }

            chosen.written() shouldBe "Apple | Apple,Cherry | Cherry"
        }

        test("leaves a disabled option and a disabled listbox alone") {
            val chosen = runLoggingComposeUiTest<Set<String>> { log ->
                setContent { Themed { Fruits(log = log) } }

                onNodeWithText(BANANA).assertIsNotEnabled()
                onNodeWithText(BANANA).performClick()
            }
            val closed = runLoggingComposeUiTest<Set<String>> { log ->
                setContent { Themed { Fruits(log = log, enabled = false) } }

                onNodeWithText(APPLE).assertIsNotEnabled()
                onNodeWithText(APPLE).performClick()
            }

            chosen shouldBe emptyList()
            closed shouldBe emptyList()
        }
    }

    context("keys") {
        test("move through the options, pass a disabled one and choose with Enter and Space") {
            val chosen = runLoggingComposeUiTest<Set<String>> { log ->
                setContent { Themed { Fruits(log = log) } }

                onNodeWithText(APPLE).requestFocus()
                press(Key.DirectionDown)
                focusedText() shouldBe APRICOT
                press(Key.DirectionDown)
                focusedText() shouldBe CHERRY
                press(Key.DirectionDown)
                focusedText() shouldBe CHERRY
                press(Key.Enter)
                press(Key.MoveHome)
                focusedText() shouldBe APPLE
                press(Key.Spacebar)
                press(Key.MoveEnd)
                focusedText() shouldBe CHERRY
                press(Key.DirectionUp)
                focusedText() shouldBe APRICOT
            }

            chosen.written() shouldBe "Cherry | Apple"
        }

        test("go to the option that starts with the typed letters") {
            runComposeUiTest {
                setContent { Themed { Fruits(log = {}) } }

                onNodeWithText(APPLE).requestFocus()
                press(Key.A)
                focusedText() shouldBe APRICOT
                press(Key.A)
                focusedText() shouldBe APPLE
                mainClock.advanceTimeBy(TYPING_PAUSE_MILLIS)
                press(Key.C)
                press(Key.H)
                focusedText() shouldBe CHERRY
                mainClock.advanceTimeBy(TYPING_PAUSE_MILLIS)
                press(Key.B)
                focusedText() shouldBe CHERRY
            }
        }

        test("choose a range with Shift and every option with Ctrl and A where several can be chosen") {
            val chosen = runLoggingComposeUiTest<Set<String>> { log ->
                setContent { Themed { Fruits(log = log, isMultiple = true) } }

                onNodeWithText(APPLE).requestFocus()
                onNode(isFocused()).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.DirectionDown) } }
                onNode(isFocused()).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.DirectionDown) } }
                focusedText() shouldBe CHERRY
                onNode(isFocused()).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.DirectionUp) } }
                onNode(isFocused()).performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.A) } }
            }

            chosen.written() shouldBe "Apple,Apricot | Apple,Apricot,Cherry | Apple,Apricot | Apple,Apricot,Cherry"
        }

        test("keep the selection of a single listbox when Ctrl and A are pressed") {
            val chosen = runLoggingComposeUiTest<Set<String>> { log ->
                setContent { Themed { Fruits(log = log) } }

                onNodeWithText(APPLE).requestFocus()
                onNode(isFocused()).performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.A) } }
            }

            chosen shouldBe emptyList()
        }

        test("move along the rows and the columns of a grid") {
            runComposeUiTest {
                setContent { Themed { Fruits(log = {}, columns = 2) } }

                val apple = onNodeWithText(APPLE).getUnclippedBoundsInRoot()
                val apricot = onNodeWithText(APRICOT).getUnclippedBoundsInRoot()
                apricot.top shouldBe apple.top
                (apricot.left > apple.right) shouldBe true
                onNodeWithText(APPLE).requestFocus()
                press(Key.DirectionRight)
                focusedText() shouldBe APRICOT
                press(Key.DirectionDown)
                focusedText() shouldBe CHERRY
                press(Key.DirectionLeft)
                focusedText() shouldBe APRICOT
                press(Key.DirectionLeft)
                focusedText() shouldBe APPLE
            }
        }
    }

    context("parts") {
        test("shows labels, descriptions and shortcuts, and counts its rows for a screen reader") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Listbox(selected = setOf(APPLE), onSelectedChange = {}, modifier = Modifier.testTag(TAG)) {
                            group(label = "Sweet") {
                                option(value = APPLE, label = APPLE, description = "Crisp", shortcut = "A")
                            }
                            group(label = "Sour") { option(value = CHERRY, label = CHERRY) }
                        }
                    }
                }

                onNodeWithText("Sweet").assertExists()
                onNodeWithText("Sour").assertExists()
                onNodeWithText(APPLE).assertIsSelected()
                val texts = onNodeWithText(APPLE).fetchSemanticsNode().config[SemanticsProperties.Text]
                texts.map { text -> text.text } shouldBe listOf(APPLE, "Crisp", "A")
                val info = onNodeWithTag(TAG).fetchSemanticsNode().config[SemanticsProperties.CollectionInfo]
                info.rowCount.shouldBe(expected = 2)
                info.columnCount.shouldBe(expected = 1)
                findings() shouldBe emptyList()
            }
        }

        test("shows its text while it has no options, or the slot that replaces it") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Listbox(selected = emptySet<String>(), onSelectedChange = {}) {}
                        Listbox(selected = emptySet<String>(), onSelectedChange = {}) {
                            empty { Text(text = "Nothing matches") }
                        }
                    }
                }

                onNodeWithText("No options").assertExists()
                onNodeWithText("Nothing matches").assertExists()
            }
        }

        test("marks the chosen option with the slot that replaces the check") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Listbox(selected = setOf(CHERRY), onSelectedChange = {}) {
                            indicator { Box(modifier = Modifier.size(4.dp).testTag(MARK)) }
                            option(value = APPLE, label = APPLE)
                            option(value = CHERRY, label = CHERRY)
                        }
                    }
                }

                val mark = onNodeWithTag(MARK, useUnmergedTree = true).getUnclippedBoundsInRoot()
                val cherry = onNodeWithText(CHERRY).getUnclippedBoundsInRoot()
                (mark.top >= cherry.top && mark.bottom <= cherry.bottom) shouldBe true
            }
        }

        test("shows a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val style = listboxStyle().copy(optionHeight = 60.dp, emptyText = "Empty")
                        Listbox(selected = emptySet(), onSelectedChange = {}, style = style) {
                            option(value = APPLE, label = APPLE)
                        }
                        Listbox(selected = emptySet<String>(), onSelectedChange = {}, style = style) {}
                    }
                }

                onNodeWithText(APPLE).assertHeightIsEqualTo(60.dp)
                onNodeWithText("Empty").assertExists()
            }
        }
    }
})
