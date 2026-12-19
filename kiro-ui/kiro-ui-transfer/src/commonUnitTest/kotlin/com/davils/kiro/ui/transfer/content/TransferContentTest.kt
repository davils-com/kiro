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

package com.davils.kiro.ui.transfer.content

import com.davils.kiro.ui.transfer.Limits
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.ViolationCodes
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldNotContain

private const val SECRET: String = "s3cr3t"

private val Task: TransferKey<Pair<String, Int>> = transferKey("task")

private fun codesOf(block: TransferContentBuilder.() -> Unit): Map<String, String> {
    val refusal = shouldThrow<ValidationException> { transferContent(block) }
    return refusal.report.violations.associate { found -> "${found.path}" to found.code.value }
}

class TransferContentTest : FunSpec({
    context("a content") {
        test("has every form it was given") {
            val image = EmptyBitmap(width = 2, height = 2)
            val task = "Write" to 1

            val content = transferContent {
                text("text")
                html("<b>text</b>")
                link("https://davils.com")
                image(image)
                file(MemoryTransferFile("a.png"))
                value(Task, task)
            }

            content.kinds shouldBe TransferKind.entries.toSet()
            content.text shouldBe "text"
            content.html shouldBe "<b>text</b>"
            content.links shouldBe listOf("https://davils.com")
            content.image shouldBe image
            content.files.map(TransferFile::extension) shouldBe listOf("png")
            content.keys shouldBe setOf(Task)
            content[Task] shouldBe task
            content[transferKey<String>("other")] shouldBe null
        }

        test("hands an object out only under its own type") {
            val content = transferContent { value(Task, "Write" to 1) }

            content[transferKey<String>("task")] shouldBe null
        }

        test("shows neither its text nor the names of its files") {
            val content = transferContent {
                text(SECRET)
                file(MemoryTransferFile(SECRET))
            }

            "$content" shouldBe "TransferContent(kinds=[Text, Files], links=0, files=1)"
            "$content" shouldNotContain SECRET
        }
    }

    context("the description of a content") {
        test("refuses an empty one") {
            codesOf {} shouldBe mapOf("" to ViolationCodes.EMPTY.value)
        }

        test("refuses what is too large") {
            val parts = listOf("text", "image", "links", "files", "keys")
            codesOf {
                text("a".repeat(Limits.MAX_TEXT_LENGTH + 1))
                image(EmptyBitmap(width = Int.MAX_VALUE, height = Int.MAX_VALUE))
                repeat(Limits.MAX_LINKS + 1) { index -> link("https://davils.com/$index") }
                repeat(Limits.MAX_FILES + 1) { file(MemoryTransferFile("a")) }
                repeat(Limits.MAX_VALUES + 1) { index -> value(transferKey("key$index"), index) }
            } shouldBe parts.associateWith { ViolationCodes.TOO_LARGE.value }
        }

        test("refuses a link that is none or too long") {
            codesOf {
                link("davils.com")
                link("https://davils.com\nhttps://evil.example")
                link("https://davils.com/" + "a".repeat(Limits.MAX_LINK_LENGTH))
            } shouldBe mapOf(
                "links[0]" to ViolationCodes.INVALID_LINK.value,
                "links[1]" to ViolationCodes.INVALID_LINK.value,
                "links[2]" to ViolationCodes.TOO_LARGE.value,
            )
        }
    }

    context("a content from outside") {
        test("is nothing when it is empty, and is refused when it is too large") {
            receivedContent {}.getOrNull() shouldBe null
            receivedContent {}.isSuccess shouldBe true
            val large = receivedContent { text("a".repeat(Limits.MAX_TEXT_LENGTH + 1)) }
            large.failureOrNull() shouldBe TransferRefusal.TooLarge
        }
    }

    context("a key") {
        test("is equal to one with the same name and type") {
            Task shouldBe transferKey<Pair<String, Int>>("task")
            Task.hashCode() shouldBe transferKey<Pair<String, Int>>("task").hashCode()
            Task shouldNotBe transferKey<String>("task")
            "$Task" shouldBe "TransferKey(task)"
        }

        test("needs a name that is not too long") {
            shouldThrow<IllegalArgumentException> { transferKey<String>(" ") }
            shouldThrow<IllegalArgumentException> { transferKey<String>("a".repeat(Limits.MAX_KEY_LENGTH + 1)) }
        }
    }

    context("the extension of a file") {
        test("is what follows the last dot, in lower case") {
            MemoryTransferFile("a.tar.GZ").extension shouldBe "gz"
            MemoryTransferFile("README").extension shouldBe ""
        }
    }
})
