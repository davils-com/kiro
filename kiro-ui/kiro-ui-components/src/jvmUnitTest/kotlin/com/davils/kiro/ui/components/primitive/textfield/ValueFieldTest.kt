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

package com.davils.kiro.ui.components.primitive.textfield

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.input.Textarea
import com.davils.kiro.ui.components.inputotp.InputOtp
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val CLEAR: String = "Clear"
private const val DOT: String = "\u2022"
private const val PASTED: String = "Plan"
private const val TITLE: String = "Report 2026"
private const val DRAFT: String = "draft"

private val shortcut: Key = Key.MetaLeft.takeIf { DesktopPlatform.current() == DesktopPlatform.MacOs } ?: Key.CtrlLeft

@Composable
private fun OwnedInput(initial: String, accept: (current: String, typed: String) -> String) {
    var value by remember { mutableStateOf(initial) }
    Input(value = value, onValueChange = { typed -> value = accept(value, typed) }, modifier = Modifier.testTag(TAG))
    Button(onClick = { value = "" }) { Text(CLEAR) }
}

private fun SemanticsNodeInteraction.assertShows(text: String, cursor: Int = text.length) {
    assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(text)))
    assert(SemanticsMatcher.expectValue(SemanticsProperties.TextSelectionRange, TextRange(cursor)))
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.field(): SemanticsNodeInteraction {
    val node = onNodeWithTag(TAG)
    node.performClick()
    waitForIdle()
    return node
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.replaceUndoAndRedo() {
    val node = field()
    node.performTextInputSelection(TextRange(start = 0, end = 11))
    node.performTextInput(PASTED)
    waitForIdle()
    node.performKeyInput { withKeyDown(shortcut) { pressKey(Key.Z) } }
    waitForIdle()
    node.assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(TITLE)))
    node.performKeyInput {
        withKeyDown(shortcut) { withKeyDown(Key.ShiftLeft) { pressKey(Key.Z) } }
    }
    waitForIdle()
    node.assertShows(PASTED)
}

private fun digitsOnly(current: String, typed: String): String {
    if (typed.all(Char::isDigit)) return typed
    return current
}

private fun lettersOnly(current: String, typed: String): String {
    if (typed.all(Char::isLetter)) return typed
    return current
}

@OptIn(ExperimentalTestApi::class)
class ValueFieldTest : FunSpec({
    context("value and onValueChange") {
        test("shows only the text its owner accepts and keeps typing after a rejected edit") {
            runComposeUiTest {
                setContent { Themed { OwnedInput(initial = "", accept = ::digitsOnly) } }

                val node = field()
                node.performTextInput("12")
                node.performTextInput("a")
                waitForIdle()
                node.assertShows("12")
                node.performTextInput("3")
                waitForIdle()
                node.assertShows("123")
            }
        }

        test("puts the cursor back where it was before an edit its owner rejects") {
            runComposeUiTest {
                setContent { Themed { OwnedInput(initial = "ac", accept = ::lettersOnly) } }

                val node = field()
                node.performTextInputSelection(TextRange(1))
                node.performTextInput("1")
                waitForIdle()
                node.assertShows("ac", cursor = 1)
                node.performTextInput("b")
                waitForIdle()
                node.assertShows("abc", cursor = 2)
            }
        }

        test("shows the text its owner turns the typed text into") {
            runComposeUiTest {
                setContent { Themed { OwnedInput(initial = "", accept = { _, typed -> typed.uppercase() }) } }

                val node = field()
                node.performTextInput("ab")
                waitForIdle()
                node.assertShows("AB")
                node.performTextInput("c")
                waitForIdle()
                node.assertShows("ABC")
            }
        }

        test("keeps the cursor of an accepted edit in the middle of the text") {
            runComposeUiTest {
                setContent { Themed { OwnedInput(initial = "ac", accept = { _, typed -> typed }) } }

                val node = field()
                node.performTextInputSelection(TextRange(1))
                node.performTextInput("b")
                waitForIdle()
                node.assertShows("abc", cursor = 2)
            }
        }

        test("follows a text its owner sets and goes on from there") {
            runComposeUiTest {
                setContent { Themed { OwnedInput(initial = DRAFT, accept = { _, typed -> typed }) } }

                onNodeWithTag(TAG).assertShows(DRAFT)
                onNodeWithText(CLEAR).performClick()
                waitForIdle()
                val node = field()
                node.assertShows("")
                node.performTextInput("new")
                waitForIdle()
                node.assertShows("new")
            }
        }
    }

    context("undo and redo") {
        test("tell the owner about the text they bring back") {
            val texts = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed {
                        var value by remember { mutableStateOf(TITLE) }
                        Input(
                            value = value,
                            onValueChange = { typed ->
                                value = typed
                                log(typed)
                            },
                            modifier = Modifier.testTag(TAG),
                        )
                    }
                }

                replaceUndoAndRedo()
            }

            texts shouldBe listOf(PASTED, TITLE, PASTED)
        }

        test("work in a field of several lines") {
            val texts = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed {
                        var value by remember { mutableStateOf(TITLE) }
                        Textarea(
                            value = value,
                            onValueChange = { typed ->
                                value = typed
                                log(typed)
                            },
                            modifier = Modifier.testTag(TAG),
                        )
                    }
                }

                replaceUndoAndRedo()
            }

            texts shouldBe listOf(PASTED, TITLE, PASTED)
        }

        test("show only what the owner accepts") {
            runComposeUiTest {
                setContent { Themed { OwnedInput(initial = "12", accept = { _, typed -> typed.ifEmpty { "0" } }) } }

                val node = field()
                node.performTextInputSelection(TextRange(start = 0, end = 2))
                node.performTextInput("7")
                waitForIdle()
                node.assertShows("7")
                node.performKeyInput { withKeyDown(shortcut) { pressKey(Key.Z) } }
                waitForIdle()
                node.assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("12")))
            }
        }

        test("do not bring back a text the owner replaced") {
            runComposeUiTest {
                setContent { Themed { OwnedInput(initial = DRAFT, accept = { _, typed -> typed }) } }

                onNodeWithText(CLEAR).performClick()
                waitForIdle()
                val node = field()
                node.performKeyInput { withKeyDown(shortcut) { pressKey(Key.Z) } }
                waitForIdle()
                node.assertShows("")
            }
        }
    }

    context("secure text") {
        test("hides every character of the value") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Input(
                            value = "secret",
                            onValueChange = {},
                            modifier = Modifier.testTag(TAG),
                            options = InputOptions(isSecure = true),
                        )
                    }
                }

                val node = onNodeWithTag(TAG).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
                val layout = node.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult]
                val layouts = mutableListOf<TextLayoutResult>()
                layout.action?.invoke(layouts) shouldBe true
                layouts.single().layoutInput.text shouldBe AnnotatedString(DOT.repeat(n = 6))
            }
        }
    }

    context("one-time password") {
        test("cuts the whole text to the length after typing in the middle") {
            runComposeUiTest {
                setContent {
                    Themed {
                        var value by remember { mutableStateOf("12345") }
                        InputOtp(
                            value = value,
                            onValueChange = { typed -> value = typed },
                            length = 6,
                            modifier = Modifier.testTag(TAG),
                        )
                    }
                }

                val node = field()
                node.performTextInputSelection(TextRange(0))
                node.performTextInput("ab")
                waitForIdle()
                node.assertShows("ab1234", cursor = 2)
            }
        }
    }
})
