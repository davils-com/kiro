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

package com.davils.kiro.ui.transfer.testing

import com.davils.kiro.ui.transfer.clipboard.ClipboardFailure
import com.davils.kiro.ui.transfer.clipboard.ClipboardReceipt
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.content.transferContent
import com.davils.kore.core.outcome.Outcome
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class TransferClipboardMockTest : FunSpec({
    context("the mock of a clipboard") {
        test("keeps its content in memory") {
            val clipboard = TransferClipboardMock()
            val content = transferContent { text("text") }

            clipboard.kinds() shouldBe Outcome.Success(emptySet())
            clipboard.write(content).isSuccess shouldBe true
            clipboard.isSensitive shouldBe false
            clipboard.kinds() shouldBe Outcome.Success(setOf(TransferKind.Text))
            clipboard.read() shouldBe Outcome.Success(content)
            clipboard.read(setOf(TransferKind.Image)) shouldBe Outcome.Success(null)
            clipboard.clear().isSuccess shouldBe true
            clipboard.read() shouldBe Outcome.Success(null)
        }

        test("answers every call with its failure") {
            val clipboard = TransferClipboardMock(failure = ClipboardFailure.Busy)

            clipboard.kinds() shouldBe Outcome.Failure(ClipboardFailure.Busy)
            clipboard.clear() shouldBe Outcome.Failure(ClipboardFailure.Busy)
        }
    }

    context("the receipt of a clipboard") {
        test("is equal by what it says") {
            val receipt = ClipboardReceipt(omitted = setOf(TransferKind.Files), isConcealed = true)
            val same = ClipboardReceipt(omitted = setOf(TransferKind.Files), isConcealed = true)

            receipt shouldBe same
            receipt.hashCode() shouldBe same.hashCode()
            receipt shouldNotBe ClipboardReceipt(omitted = emptySet(), isConcealed = true)
            "$receipt" shouldBe "ClipboardReceipt(omitted=[Files], isConcealed=true)"
        }
    }
})
