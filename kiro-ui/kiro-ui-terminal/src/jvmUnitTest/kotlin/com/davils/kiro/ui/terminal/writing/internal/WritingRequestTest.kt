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

@file:OptIn(ExperimentalComposeUiApi::class)

package com.davils.kiro.ui.terminal.writing.internal

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextRange
import com.davils.kiro.ui.terminal.view.TerminalViewState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private const val DRAFT: String = "nihon"

class WritingRequestTest : FunSpec({
    test("a draft stays in the view until it is committed") {
        val state = TerminalViewState()
        val written = mutableListOf<String>()
        val request = WritingRequest(terminal = state, onText = written::add, caret = { null })

        request.editText { setComposingText(DRAFT, 1) }
        state.draft shouldBe DRAFT
        request.value().text shouldBe DRAFT
        request.state.composition shouldBe TextRange(start = 0, end = DRAFT.length)
        request.state.text shouldBe DRAFT
        request.state.toString() shouldBe DRAFT
        request.state[0] shouldBe DRAFT[0]
        request.state.subSequence(startIndex = 0, endIndex = 2) shouldBe DRAFT.take(2)
        written.shouldBeEmpty()

        request.editText { commitText("日本", 1) }
        state.draft shouldBe ""
        request.state.composition shouldBe null
        written shouldBe listOf("日本")
    }

    test("a draft that ends by itself is written, and the next one may start at once") {
        val state = TerminalViewState()
        val written = mutableListOf<String>()
        val request = WritingRequest(terminal = state, onText = written::add, caret = { null })

        request.editText { setComposingText("a", 1) }
        request.editText { finishComposingText() }
        request.editText {
            commitText("b", 1)
            setComposingText("c", 1)
        }

        written shouldBe listOf("a", "b")
        state.draft shouldBe "c"
    }

    test("what the program shows cannot be changed by an input method") {
        val written = mutableListOf<String>()
        val caret = Rect(offset = Offset(x = 1f, y = 2f), size = Size.Zero)
        val request = WritingRequest(terminal = TerminalViewState(), onText = written::add, caret = { caret })

        request.editText {
            setSelection(start = 0, end = 1)
            setComposingRegion(start = 0, end = 1)
            deleteSurroundingTextInCodePoints(1, 1)
        }
        request.onEditCommand(emptyList())

        written.shouldBeEmpty()
        request.textLayoutResult() shouldBe null
        request.onImeAction shouldBe null
        request.unclippedTextOffsetInRoot() shouldBe caret.topLeft
        request.textFieldRectInRoot() shouldBe request.textClippingRectInRoot()
    }
})
