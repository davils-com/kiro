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

package com.davils.kiro.ui.transfer.clipboard.internal

import com.davils.kiro.ui.transfer.Limits
import com.davils.kiro.ui.transfer.clipboard.ClipboardFailure
import com.davils.kiro.ui.transfer.clipboard.ClipboardReceipt
import com.davils.kiro.ui.transfer.content.MemoryTransferFile
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.content.transferContent
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TEXT: String = "text/plain"

private const val HTML: String = "text/html"

private const val IMAGE: String = "image/png"

private const val MARKUP: String = "<b>text</b>"

class WebTransferClipboardTest : FunSpec({
    context("writing in a browser") {
        test("takes texts and images and says what it left out") {
            val port = MemoryClipboardPort()
            val content = transferContent {
                text("text")
                html(MARKUP)
                image(port.image)
                file(MemoryTransferFile("a.txt"))
            }

            val written = WebTransferClipboard(port).write(content = content, isSensitive = true)

            written shouldBe
                Outcome.Success(ClipboardReceipt(omitted = setOf(TransferKind.Files), isConcealed = false))
            port.parts shouldBe mapOf(TEXT to "text", HTML to MARKUP, IMAGE to MemoryClipboardPort.PNG)
        }

        test("writes links as text when there is none") {
            val port = MemoryClipboardPort()
            val content = transferContent {
                link("https://davils.com")
                link("https://kiro.davils.com")
            }

            val written = WebTransferClipboard(port).write(content)

            written.getOrNull() shouldBe ClipboardReceipt(omitted = emptySet(), isConcealed = false)
            port.parts shouldBe mapOf(TEXT to "https://davils.com\nhttps://kiro.davils.com")
        }

        test("refuses a content without any form a browser takes") {
            val files = transferContent { file(MemoryTransferFile("a.txt")) }

            val written = WebTransferClipboard(MemoryClipboardPort()).write(files)

            written.failureOrNull() shouldBe ClipboardFailure.Unsupported
        }

        test("empties the clipboard") {
            val port = MemoryClipboardPort(parts = mapOf(TEXT to "text"))
            val clipboard = WebTransferClipboard(port)

            clipboard.release(transferContent { text("text") }).getOrNull() shouldBe true
            port.parts shouldBe mapOf(TEXT to "")
            clipboard.clear().isSuccess shouldBe true
            clipboard.read().getOrNull() shouldBe null
            "$clipboard" shouldBe "WebTransferClipboard"
        }
    }

    context("a secret in a browser that refuses to empty the clipboard") {
        val secret = transferContent { text("text") }

        test("leaves as soon as the page may write again") {
            val port = MemoryClipboardPort(parts = mapOf(TEXT to "text"), failure = ClipboardFailure.Denied)
            val clipboard = WebTransferClipboard(port)
            clipboard.release(secret).failureOrNull() shouldBe ClipboardFailure.Denied
            port.isEmptyingLater shouldBe true
            port.failure = null
            clipboard.release(secret).getOrNull() shouldBe true
            port.isEmptyingLater shouldBe false
        }

        test("does not take what the application writes meanwhile with it") {
            val port = MemoryClipboardPort(failure = ClipboardFailure.Denied)
            val clipboard = WebTransferClipboard(port)
            val _ = clipboard.release(secret)
            port.failure = null
            clipboard.write(secret).isSuccess shouldBe true
            port.isEmptyingLater shouldBe false
        }

        test("is not chased when the clipboard fails for another reason") {
            val port = MemoryClipboardPort(failure = ClipboardFailure.Unavailable)
            val clipboard = WebTransferClipboard(port)
            clipboard.release(secret).failureOrNull() shouldBe ClipboardFailure.Unavailable
            port.isEmptyingLater shouldBe false
        }
    }

    context("reading in a browser") {
        test("reads only the forms it is asked for") {
            val port = MemoryClipboardPort(
                parts = mapOf(TEXT to "text", HTML to MARKUP, IMAGE to MemoryClipboardPort.PNG, "web x" to "x"),
            )
            val clipboard = WebTransferClipboard(port)

            clipboard.kinds().getOrNull() shouldBe setOf(TransferKind.Text, TransferKind.Html, TransferKind.Image)
            val all = checkNotNull(clipboard.read().getOrNull())
            all.text shouldBe "text"
            all.html shouldBe MARKUP
            all.image shouldBe port.image
            val text = checkNotNull(clipboard.read(setOf(TransferKind.Text)).getOrNull())
            text.kinds shouldBe setOf(TransferKind.Text)
            clipboard.read(setOf(TransferKind.Files)) shouldBe Outcome.Success(null)
        }

        test("refuses what is too large and passes a refusal of the browser on") {
            val port = MemoryClipboardPort(parts = mapOf(IMAGE to "broken"))
            val clipboard = WebTransferClipboard(port)

            clipboard.read().failureOrNull() shouldBe ClipboardFailure.TooLarge
            port.parts = mapOf(TEXT to "a".repeat(Limits.MAX_TEXT_LENGTH + 1))
            clipboard.read().failureOrNull() shouldBe ClipboardFailure.TooLarge
            port.failure = ClipboardFailure.Denied
            clipboard.read().failureOrNull() shouldBe ClipboardFailure.Denied
            clipboard.kinds().failureOrNull() shouldBe ClipboardFailure.Denied
        }
    }
})
