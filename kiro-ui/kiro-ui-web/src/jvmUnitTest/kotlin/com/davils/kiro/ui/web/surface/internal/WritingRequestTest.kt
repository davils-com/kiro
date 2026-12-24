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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextRange
import com.davils.kiro.ui.web.fixture.FakeInput
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private const val DRAFT: String = "nihon"

class WritingRequestTest : FunSpec({
    test("a draft is shown, changed and thrown away") {
        val input = FakeInput()
        val request = WritingRequest(input = input, caret = { null })

        request.editText { setComposingText(DRAFT, 1) }
        request.value().text shouldBe DRAFT
        request.state.composition shouldBe TextRange(start = 0, end = DRAFT.length)
        request.editText { commitText("", 1) }

        request.state.composition shouldBe null
        input.calls shouldBe listOf("compose $DRAFT ${DRAFT.length}", "compose  0")
    }

    test("a draft that ends by itself is written") {
        val input = FakeInput()
        val request = WritingRequest(input = input, caret = { null })

        request.editText { setComposingText("a", 1) }
        request.editText { finishComposingText() }

        input.calls shouldBe listOf("compose a 1", "write a")
    }

    test("a text can be written while the next draft starts") {
        val input = FakeInput()
        val request = WritingRequest(input = input, caret = { null })

        request.editText {
            commitText("a", 1)
            setComposingText("b", 1)
        }
        request.state.toString() shouldBe "b"

        input.calls shouldBe listOf("write a", "compose b 1")
    }

    test("nothing the page keeps to itself can be changed") {
        val input = FakeInput()
        val caret = Rect(offset = Offset(x = 1f, y = 2f), size = Size.Zero)
        val request = WritingRequest(input = input, caret = { caret })

        request.editText {
            setSelection(start = 0, end = 1)
            setComposingRegion(start = 0, end = 1)
            deleteSurroundingTextInCodePoints(1, 1)
        }
        request.onEditCommand(emptyList())

        input.calls.shouldBeEmpty()
        request.textLayoutResult() shouldBe null
        request.onImeAction shouldBe null
        request.unclippedTextOffsetInRoot() shouldBe caret.topLeft
        request.textFieldRectInRoot() shouldBe request.textClippingRectInRoot()
    }
})
