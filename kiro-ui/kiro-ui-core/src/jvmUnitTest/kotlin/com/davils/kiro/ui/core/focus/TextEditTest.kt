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

package com.davils.kiro.ui.core.focus

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextRange
import com.davils.kiro.ui.core.focus.fixture.EditStage
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private const val TEXT: String = "one two"
private val first: TextRange = TextRange(start = 0, end = 3)

@OptIn(ExperimentalTestApi::class)
private fun staged(block: EditStage.() -> Unit) {
    runComposeUiTest {
        val stage = EditStage(this)
        stage.show()
        stage.block()
    }
}

@OptIn(ExperimentalTestApi::class)
private fun EditStage.typed(selection: TextRange) {
    focus(EditStage.FIELD)
    onNodeWithTag(EditStage.FIELD).performTextInput(TEXT)
    onNodeWithTag(EditStage.FIELD).performTextInputSelection(selection)
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class TextEditTest : FunSpec({
    context("the text field that held the focus last") {
        test("is cut, pasted into and undone from a menu that took the focus, and gets it back") {
            staged {
                typed(first)
                focus(EditStage.MENU)
                possible shouldBe
                    setOf(TextEdit.Undo, TextEdit.Cut, TextEdit.Copy, TextEdit.Paste, TextEdit.SelectAll)
                edit(TextEdit.Cut) shouldBe true
                onNodeWithTag(EditStage.FIELD).assertIsFocused()
                field.text.toString() shouldBe " two"
                clipboard.text shouldBe "one"
                focus(EditStage.MENU)
                edit(TextEdit.Undo) shouldBe true
                field.text.toString() shouldBe TEXT
                focus(EditStage.MENU)
                edit(TextEdit.Redo) shouldBe true
                field.text.toString() shouldBe " two"
                clipboard.put("three")
                focus(EditStage.MENU)
                edit(TextEdit.Paste) shouldBe true
                field.text.toString() shouldBe "three two"
            }
        }

        test("copies and selects without a change") {
            staged {
                typed(TextRange(start = 4, end = 7))
                focus(EditStage.MENU)
                edit(TextEdit.Copy) shouldBe true
                clipboard.text shouldBe "two"
                focus(EditStage.MENU)
                edit(TextEdit.SelectAll) shouldBe true
                field.selection shouldBe TextRange(start = 0, end = TEXT.length)
                field.text.toString() shouldBe TEXT
            }
        }

        test("offers no copy without a selection, and no undo before a change") {
            staged {
                focus(EditStage.FIELD)
                possible shouldBe setOf(TextEdit.Paste)
                edit(TextEdit.Copy) shouldBe false
            }
        }

        test("never gives away what it hides") {
            staged {
                focus(EditStage.SECRET)
                edit(TextEdit.SelectAll) shouldBe true
                focus(EditStage.MENU)
                listOf(TextEdit.Cut, TextEdit.Copy).map(::edit) shouldBe listOf(false, false)
                clipboard.text shouldBe null
            }
        }

        test("changes nothing when it is only read, but copies") {
            staged {
                focus(EditStage.FIXED)
                edit(TextEdit.SelectAll) shouldBe true
                possible shouldBe setOf(TextEdit.Copy, TextEdit.SelectAll)
                edit(TextEdit.Copy) shouldBe true
                clipboard.text shouldBe "fixed"
            }
        }

        test("is out of reach once another element takes the focus, or once it is gone") {
            staged {
                typed(first)
                focus(EditStage.OTHER)
                possible.shouldBeEmpty()
                edit(TextEdit.Cut) shouldBe false
                focus(EditStage.FIELD)
                (TextEdit.Paste in possible) shouldBe true
                isFieldShown = false
                waitForIdle()
                possible.shouldBeEmpty()
                focus(EditStage.FIXED)
                scope.forget()
                possible.shouldBeEmpty()
            }
        }
    }
})
