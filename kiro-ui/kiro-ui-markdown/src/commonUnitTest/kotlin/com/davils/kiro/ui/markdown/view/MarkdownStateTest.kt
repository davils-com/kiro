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

import com.davils.kiro.ui.markdown.Limits
import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.fixture.documentOf
import com.davils.kiro.ui.markdown.fixture.lines
import com.davils.kiro.ui.markdown.parser.MarkdownFailure
import com.davils.kore.core.outcome.Outcome
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs

private val tooLong: Outcome<Unit, MarkdownFailure> = Outcome.Failure(MarkdownFailure.TooLong)

class MarkdownStateTest : FunSpec({
    test("a text that grows reads only its last block again") {
        val state = MarkdownState()
        state.append("# One\n\nTw") shouldBe Outcome.Success(Unit)
        val first = state.document.blocks.first()
        state.update("# One\n\nTwo") shouldBe Outcome.Success(Unit)
        state.append("\n\nThree") shouldBe Outcome.Success(Unit)

        state.document.blocks.first() shouldBeSameInstanceAs first
        state.document shouldBe documentOf(lines("# One", "", "Two", "", "Three"))
        state.text shouldBe lines("# One", "", "Two", "", "Three")
    }

    test("another text takes the place of the one before") {
        val state = MarkdownState()
        state.update("One") shouldBe Outcome.Success(Unit)
        state.update("Two") shouldBe Outcome.Success(Unit)

        state.document shouldBe documentOf("Two")
    }

    test("a part that makes the text too long is left out, and the next one is read again") {
        val state = MarkdownState()
        state.append("One") shouldBe Outcome.Success(Unit)
        state.append("a".repeat(Limits.TEXT)) shouldBe tooLong

        state.failure shouldBe MarkdownFailure.TooLong
        state.document shouldBe documentOf("One")
        state.append(" more") shouldBe Outcome.Success(Unit)
        state.failure shouldBe null
        state.document shouldBe documentOf("One more")
    }

    test("a text can be read away from the user interface") {
        val state = MarkdownState()
        state.load("One") shouldBe Outcome.Success(Unit)
        state.document shouldBe documentOf("One")

        state.load("a".repeat(Limits.TEXT + 1)) shouldBe tooLong
        state.document shouldBe MarkdownDocument.Empty
        state.text shouldBe ""
    }
})
