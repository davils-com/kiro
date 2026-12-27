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

package com.davils.kiro.ui.transfer.awt.internal

import androidx.compose.ui.graphics.toComposeImageBitmap
import com.davils.kiro.ui.transfer.Limits
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.content.path
import com.davils.kiro.ui.transfer.content.transferContent
import com.davils.kiro.ui.transfer.content.transferFile
import com.davils.kiro.ui.transfer.fixture.FakeTransferable
import com.davils.kiro.ui.transfer.fixture.SizedImage
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import java.awt.Image
import java.awt.datatransfer.DataFlavor
import java.awt.image.BufferedImage
import java.io.File
import java.io.IOException

private val All: Set<TransferKind> = TransferKind.entries.toSet()

private const val LINK: String = "https://davils.com"

private const val WIDTH: Int = 3

private const val HUGE: Int = 100_000

private val Document: File = File("/tmp/a")

private val Serialized: DataFlavor =
    DataFlavor("${DataFlavor.javaSerializedObjectMimeType};class=java.util.ArrayList")

class AwtReadingTest : FunSpec({
    context("what another program offers") {
        test("is read in every form Kiro knows") {
            val foreign = FakeTransferable(
                mapOf(
                    DataFlavor.stringFlavor to { "text" },
                    DataFlavor.allHtmlFlavor to { "<b>text</b>" },
                    DataFlavor.imageFlavor to { BufferedImage(WIDTH, 2, BufferedImage.TYPE_INT_ARGB) },
                    DataFlavor.javaFileListFlavor to { listOf(Document, "no file") },
                ),
            )

            kindsOf(foreign) shouldBe
                setOf(TransferKind.Text, TransferKind.Html, TransferKind.Image, TransferKind.Files)
            val content = checkNotNull(readFrom(transferable = foreign, kinds = All).getOrNull())
            content.text shouldBe "text"
            content.html shouldBe "<b>text</b>"
            content.image?.width shouldBe WIDTH
            content.files.map { found -> found.path } shouldBe listOf(Document.toPath().toAbsolutePath())
        }

        test("is asked only for the forms that are wanted") {
            val foreign = FakeTransferable(
                mapOf(DataFlavor.stringFlavor to { "text" }, DataFlavor.imageFlavor to { error("expensive") }),
            )

            val content = readFrom(transferable = foreign, kinds = setOf(TransferKind.Text)).getOrNull()

            content?.kinds shouldBe setOf(TransferKind.Text)
            foreign.asked shouldNotContain DataFlavor.imageFlavor
            readFrom(transferable = foreign, kinds = setOf(TransferKind.Files)) shouldBe Outcome.Success(null)
        }

        test("is never deserialized") {
            val foreign = FakeTransferable(mapOf(Serialized to { error("deserialized") }))

            kindsOf(foreign) shouldBe emptySet()
            readFrom(transferable = foreign, kinds = All) shouldBe Outcome.Success(null)
            foreign.asked shouldBe emptyList()
            Flavors.local.isRepresentationClassSerializable shouldBe false
        }

        test("keeps the links that are absolute and no files") {
            val list = listOf("# comment", LINK, "not a link").joinToString(separator = "\r\n")
            val links = FakeTransferable(mapOf(Flavors.links to { list }))
            val files = FakeTransferable(
                mapOf(
                    Flavors.links to { "file:///tmp/a" },
                    DataFlavor.javaFileListFlavor to { listOf(Document) },
                ),
            )

            readFrom(transferable = links, kinds = All).getOrNull()?.links shouldBe listOf(LINK)
            kindsOf(files) shouldBe setOf(TransferKind.Files)
        }

        test("has its links found beside a list of files that leaves them out, as on Linux") {
            val list = listOf(LINK, "file:///tmp/a", "sftp://davils.com/b").joinToString(separator = "\r\n")
            val foreign = FakeTransferable(
                mapOf(Flavors.links to { list }, DataFlavor.javaFileListFlavor to { emptyList<File>() }),
            )
            kindsOf(foreign) shouldBe setOf(TransferKind.Links, TransferKind.Files)
            val content = readFrom(transferable = foreign, kinds = All).getOrNull()
            content?.kinds shouldBe setOf(TransferKind.Links)
            content?.links shouldBe listOf(LINK, "sftp://davils.com/b")
            val onlyFiles = readFrom(transferable = foreign, kinds = setOf(TransferKind.Files))
            onlyFiles.failureOrNull() shouldBe TransferRefusal.Unreadable
        }

        test("may hold links as long as Linux does not show the list") {
            val hidden = FakeTransferable(
                mapOf(Flavors.links to { error("not dropped yet") }, DataFlavor.javaFileListFlavor to { error("no") }),
            )
            kindsOf(transferable = hidden, osName = "Linux") shouldBe setOf(TransferKind.Links, TransferKind.Files)
            kindsOf(transferable = hidden, osName = "Mac OS X") shouldBe setOf(TransferKind.Files)
        }

        test("has its link found in the list that macOS hands over") {
            val head = """<?xml version="1.0" encoding="UTF-8"?><plist version="1.0"><array>"""
            val list = "$head<string>$LINK?a=1&amp;b=2</string><string></string></array></plist>"
            val apple = FakeTransferable(mapOf(Flavors.links to { list }))
            val broken = FakeTransferable(mapOf(Flavors.links to { head }))

            readFrom(transferable = apple, kinds = All).getOrNull()?.links shouldBe listOf("$LINK?a=1&b=2")
            readFrom(transferable = broken, kinds = All).failureOrNull() shouldBe TransferRefusal.Unreadable
        }

        test("is refused when it is too large or not handed over") {
            val large = FakeTransferable(mapOf(DataFlavor.imageFlavor to { SizedImage(HUGE, HUGE) }))
            val gone = FakeTransferable(mapOf(DataFlavor.stringFlavor to { error("gone") }))
            val impossible = FakeTransferable(mapOf(DataFlavor.javaFileListFlavor to { listOf(File("/tmp/a\u0000b")) }))
            val many = FakeTransferable(
                mapOf(DataFlavor.javaFileListFlavor to { List(Limits.MAX_FILES + 1) { Document } }),
            )

            readFrom(transferable = large, kinds = All).failureOrNull() shouldBe TransferRefusal.TooLarge
            readFrom(transferable = gone, kinds = All).failureOrNull() shouldBe TransferRefusal.Unreadable
            readFrom(transferable = impossible, kinds = All).failureOrNull() shouldBe TransferRefusal.Unreadable
            val files = FakeTransferable(mapOf(DataFlavor.javaFileListFlavor to { throw IOException("gone") }))
            readFrom(transferable = files, kinds = All).failureOrNull() shouldBe TransferRefusal.Unreadable
            readFrom(transferable = many, kinds = All).failureOrNull() shouldBe TransferRefusal.TooLarge
        }

        test("draws an image that is no bitmap, and drops one without a size") {
            val scaled = BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB).getScaledInstance(2, 2, Image.SCALE_FAST)
            val drawn = FakeTransferable(mapOf(DataFlavor.imageFlavor to { scaled }))
            val unknown = FakeTransferable(mapOf(DataFlavor.imageFlavor to { SizedImage(-1, -1) }))

            readFrom(transferable = drawn, kinds = All).getOrNull()?.image?.width shouldBe 2
            readFrom(transferable = unknown, kinds = All).getOrNull() shouldBe null
        }
    }

    context("what the application drags") {
        test("comes back as the same object, also through a proxy") {
            val content = transferContent {
                text("text")
                html("<i>text</i>")
                link(LINK)
                image(BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB).toComposeImageBitmap())
                file(transferFile(Document.toPath()))
            }
            val dragged = AwtTransferable.dragged(content)
            val offers = dragged.transferDataFlavors.associateWith { flavor -> { dragged.getTransferData(flavor) } }
            val proxy = FakeTransferable(offers)

            localContentOf(dragged) shouldBe content
            localContentOf(proxy) shouldBe content
            kindsOf(proxy) shouldBe content.kinds
            (dragged.getTransferData(DataFlavor.imageFlavor) as Image).getWidth(null) shouldBe 2
        }
    }
})
