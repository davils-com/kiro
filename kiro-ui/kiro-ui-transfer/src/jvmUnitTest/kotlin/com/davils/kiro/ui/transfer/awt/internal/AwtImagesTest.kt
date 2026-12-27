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

import com.davils.kiro.ui.transfer.Limits
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.fixture.BlankPng
import com.davils.kiro.ui.transfer.fixture.FakeTransferable
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.sun.management.ThreadMXBean
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.longs.shouldBeLessThan
import io.kotest.matchers.shouldBe
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.SystemFlavorMap
import java.awt.image.BaseMultiResolutionImage
import java.awt.image.BufferedImage
import java.lang.management.ManagementFactory
import javax.imageio.ImageIO

private const val SIDE: Int = 8_192

private const val WIDTH: Int = 40

private const val HEIGHT: Int = 20

private const val COLOR: Int = 0xFF336699.toInt()

private val Kinds: Set<TransferKind> = setOf(TransferKind.Image)

private fun plain(width: Int, height: Int): BufferedImage = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)

private fun <T> allocatedBy(block: () -> T): Pair<T, Long> {
    val threads = ManagementFactory.getThreadMXBean() as ThreadMXBean
    val before = threads.currentThreadAllocatedBytes
    val result = block()
    return result to threads.currentThreadAllocatedBytes - before
}

class AwtImagesTest : FunSpec({
    val png = Flavors.bytes("image/png")

    test("an image that is too large is refused before its pixels are read") {
        val file = BlankPng.of(width = SIDE + 1, height = SIDE)
        val foreign = FakeTransferable(
            mapOf(
                DataFlavor.imageFlavor to { ImageIO.read(file.inputStream()) },
                png to { file.inputStream() },
            ),
        )
        val [read, allocated] = allocatedBy { readFrom(transferable = foreign, kinds = Kinds) }
        read.failureOrNull() shouldBe TransferRefusal.TooLarge
        allocated shouldBeLessThan Limits.MAX_IMAGE_PIXELS / 2
        foreign.asked shouldNotContain DataFlavor.imageFlavor
    }

    test("an image keeps all its pixels, whatever its file says about its size on paper") {
        val foreign = FakeTransferable(
            mapOf(
                DataFlavor.imageFlavor to { plain(width = WIDTH / 2, height = HEIGHT / 2) },
                png to { BlankPng.of(width = WIDTH, height = HEIGHT).inputStream() },
            ),
        )
        val image = readFrom(transferable = foreign, kinds = Kinds).getOrNull()?.image
        image?.width shouldBe WIDTH
        image?.height shouldBe HEIGHT
    }

    test("an image in several sizes is taken in the largest one") {
        val large = plain(width = WIDTH, height = HEIGHT).apply { setRGB(WIDTH - 1, HEIGHT - 1, COLOR) }
        val sizes = BaseMultiResolutionImage(plain(width = WIDTH / 2, height = HEIGHT / 2), large)
        val foreign = FakeTransferable(mapOf(DataFlavor.imageFlavor to { sizes }))
        val image = readFrom(transferable = foreign, kinds = Kinds).getOrNull()?.image
        image?.width shouldBe WIDTH
        val pixel = IntArray(1)
        image?.readPixels(buffer = pixel, startX = WIDTH - 1, startY = HEIGHT - 1, width = 1, height = 1)
        pixel.single() shouldBe COLOR
    }

    test("bytes that are no image leave the word to the system") {
        val foreign = FakeTransferable(
            mapOf(
                DataFlavor.imageFlavor to { plain(width = WIDTH, height = HEIGHT) },
                png to { "no image".byteInputStream() },
                Flavors.bytes("image/jpeg") to { error("gone") },
            ),
        )
        readFrom(transferable = foreign, kinds = Kinds).getOrNull()?.image?.width shouldBe WIDTH
        val nothing = FakeTransferable(mapOf(DataFlavor.imageFlavor to { error("gone") }))
        readFrom(transferable = nothing, kinds = Kinds) shouldBe Outcome.Failure(TransferRefusal.Unreadable)
    }

    test("the systems hand out the file of an image beside the image") {
        val _ = kindsOf(FakeTransferable(emptyMap()))
        val map = SystemFlavorMap.getDefaultFlavorMap() as SystemFlavorMap
        mapOf("PNG" to "image/png", "TIFF" to "image/tiff", "JFIF" to "image/jpeg").forEach { [native, type] ->
            map.getFlavorsForNative(native) shouldContainAll listOf(Flavors.bytes(type))
        }
    }
})
