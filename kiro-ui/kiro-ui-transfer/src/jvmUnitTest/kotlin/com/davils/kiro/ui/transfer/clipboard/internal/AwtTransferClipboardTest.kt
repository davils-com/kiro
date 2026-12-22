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
import com.davils.kiro.ui.transfer.awt.internal.AwtTransferable
import com.davils.kiro.ui.transfer.awt.internal.ConcealedFlavors
import com.davils.kiro.ui.transfer.awt.internal.Flavors
import com.davils.kiro.ui.transfer.clipboard.ClipboardFailure
import com.davils.kiro.ui.transfer.clipboard.hold
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.content.transferContent
import com.davils.kiro.ui.transfer.content.transferFile
import com.davils.kiro.ui.transfer.content.transferKey
import com.davils.kiro.ui.transfer.fixture.FakeTransferable
import com.davils.kiro.ui.transfer.fixture.ForgetfulClipboard
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.assertions.nondeterministic.continually
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import java.awt.datatransfer.Clipboard
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection
import java.awt.datatransfer.UnsupportedFlavorException
import java.io.InputStream
import java.nio.file.Path
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val SECRET: String = "s3cr3t"

private const val NUMBER: Int = 42

private const val ATTEMPTS: Int = 3

private fun textOf(stream: Any): String = (stream as InputStream).use { input -> input.readBytes().decodeToString() }

class AwtTransferClipboardTest : FunSpec({
    context("a clipboard of the desktop") {
        test("hands back the very content the application wrote") {
            val system = Clipboard("test")
            val clipboard = AwtTransferClipboard({ system })
            val key = transferKey<Int>("number")
            val content = transferContent {
                text("text")
                value(key, NUMBER)
            }

            val receipt = checkNotNull(clipboard.write(content).getOrNull())

            receipt.omitted shouldBe emptySet()
            receipt.isConcealed shouldBe false
            clipboard.kinds().getOrNull() shouldBe setOf(TransferKind.Text, TransferKind.Values)
            val own = clipboard.read().getOrNull()
            own?.get(key) shouldBe NUMBER
            clipboard.read(setOf(TransferKind.Image)).getOrNull() shouldBe null
            system.getData(DataFlavor.stringFlavor) shouldBe "text"
            "$clipboard" shouldBe "AwtTransferClipboard"
        }

        test("reads what another program wrote") {
            val system = Clipboard("test")
            system.setContents(StringSelection("text"), null)
            val clipboard = AwtTransferClipboard({ system })

            clipboard.kinds().getOrNull() shouldBe setOf(TransferKind.Text)
            clipboard.read().getOrNull()?.text shouldBe "text"
        }

        test("is empty at first and after it was cleared") {
            val system = Clipboard("test")
            val clipboard = AwtTransferClipboard({ system })

            clipboard.kinds().getOrNull() shouldBe emptySet()
            clipboard.read().getOrNull() shouldBe null
            val _ = clipboard.write(transferContent { text("text") })
            clipboard.clear().isSuccess shouldBe true
            clipboard.kinds().getOrNull() shouldBe emptySet()
            clipboard.read().isSuccess shouldBe true
        }

        test("marks a secret for the history and takes it off only while it is still there") {
            val system = Clipboard("test")
            val clipboard = AwtTransferClipboard({ system })
            val secret = transferContent { text(SECRET) }

            clipboard.write(content = secret, isSensitive = true).getOrNull()?.isConcealed shouldBe true
            system.availableDataFlavors.toList() shouldContainAll ConcealedFlavors.marks.keys
            clipboard.release(transferContent { text(SECRET) }).getOrNull() shouldBe false
            clipboard.release(secret).getOrNull() shouldBe true
            system.availableDataFlavors.size shouldBe 0
            clipboard.hold(content = secret, duration = 1.milliseconds).isSuccess shouldBe true
            system.availableDataFlavors.size shouldBe 0
        }

        test("announces copied files the way the file managers of Linux expect") {
            val system = Clipboard("test")
            val path = Path.of("/tmp/a b.txt")
            val clipboard = AwtTransferClipboard({ system })

            val _ = clipboard.write(transferContent { file(transferFile(path)) })

            system.getData(DataFlavor.javaFileListFlavor) shouldBe listOf(path.toAbsolutePath().toFile())
            textOf(system.getData(Flavors.copiedFiles)) shouldBe "copy\n${path.toUri()}"
        }
    }

    context("a clipboard that forgets who filled it, as on macOS") {
        test("still hands back the very content and lets go of it") {
            val system = ForgetfulClipboard()
            val clipboard = AwtTransferClipboard({ system })
            val key = transferKey<Int>("number")
            val content = transferContent { value(key, NUMBER) }

            clipboard.write(content).isSuccess shouldBe true
            clipboard.kinds().getOrNull() shouldBe setOf(TransferKind.Values)
            clipboard.read().getOrNull() shouldBe content
            system.setContents(StringSelection("other"), null)
            clipboard.release(content).getOrNull() shouldBe false
            clipboard.read().getOrNull()?.text shouldBe "other"
            clipboard.write(content).isSuccess shouldBe true
            clipboard.release(content).getOrNull() shouldBe true
            clipboard.kinds().getOrNull() shouldBe emptySet()
        }
    }

    context("a clipboard that does not work") {
        test("is tried again while another program holds it") {
            val calls = AtomicInteger()
            val system = Clipboard("test")
            val clipboard = AwtTransferClipboard(
                source = {
                    check(calls.incrementAndGet() == ATTEMPTS) { "cannot open system clipboard" }
                    system
                },
                pause = 1.milliseconds,
            )

            clipboard.write(transferContent { text("text") }).isSuccess shouldBe true
            calls.get() shouldBe ATTEMPTS
        }

        test("is busy when the other program never lets go of it") {
            val clipboard = AwtTransferClipboard(source = { error("busy") }, pause = 1.milliseconds)

            clipboard.read().failureOrNull() shouldBe ClipboardFailure.Busy
        }

        test("is busy when the owner of the content does not answer") {
            val latch = CountDownLatch(1)
            val clipboard = AwtTransferClipboard(
                source = {
                    latch.await()
                    null
                },
                timeout = 20.milliseconds,
            )

            clipboard.read().failureOrNull() shouldBe ClipboardFailure.Busy
            latch.countDown()
        }

        test("does not keep a secret that it took only after the time was over") {
            val latch = CountDownLatch(1)
            val system = Clipboard("test")
            val clipboard = AwtTransferClipboard(
                source = {
                    latch.await()
                    system
                },
                timeout = 20.milliseconds,
            )
            val secret = transferContent { text(SECRET) }

            clipboard.hold(content = secret, duration = 1.seconds).failureOrNull() shouldBe ClipboardFailure.Busy
            latch.countDown()
            eventually(5.seconds) { system.availableDataFlavors.size shouldBe 0 }
            continually(100.milliseconds) { system.availableDataFlavors.size shouldBe 0 }
        }

        test("is unavailable without a desktop and when it breaks") {
            val missing = AwtTransferClipboard({ null })
            missing.read().failureOrNull() shouldBe ClipboardFailure.Unavailable
            val broken = AwtTransferClipboard({ throw UnsupportedOperationException("broken") })
            broken.clear().failureOrNull() shouldBe ClipboardFailure.Unavailable
        }

        test("refuses a content that is too large or that its owner does not hand over") {
            val system = Clipboard("test")
            val clipboard = AwtTransferClipboard({ system })

            system.setContents(StringSelection("a".repeat(Limits.MAX_TEXT_LENGTH + 1)), null)
            clipboard.read().failureOrNull() shouldBe ClipboardFailure.TooLarge
            system.setContents(FakeTransferable(mapOf(DataFlavor.stringFlavor to { error("gone") })), null)
            clipboard.read().failureOrNull() shouldBe ClipboardFailure.Unavailable
        }
    }

    context("what is handed to the system") {
        test("has no form but those of the content") {
            val empty = AwtTransferable.Empty
            empty.transferDataFlavors.size shouldBe 0
            shouldThrow<UnsupportedFlavorException> { empty.getTransferData(DataFlavor.stringFlavor) }
            "$empty" shouldBe "AwtTransferable(empty)"
        }
    }
})
