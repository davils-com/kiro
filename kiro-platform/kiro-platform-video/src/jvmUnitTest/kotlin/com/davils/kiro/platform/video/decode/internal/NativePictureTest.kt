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

package com.davils.kiro.platform.video.decode.internal

import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.frame.internal.FramePool
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.lang.foreign.MemorySegment
import kotlin.time.Duration.Companion.seconds

class NativePictureTest : FunSpec({
    val size = VideoSize(width = 3, height = 2)
    val rows = listOf("abc", "def")
    val colors = 3

    fun memoryOf(lines: List<String>): MemorySegment {
        val letters = lines.joinToString(separator = "") { line -> line.padEnd(length = 4) }
        val bytes = letters.flatMap { letter -> List(colors) { letter.code.toByte() } + 0 }
        return MemorySegment.ofArray(bytes.toByteArray())
    }

    fun picture(memory: MemorySegment, stride: Long, turn: PictureTurn = PictureTurn()): List<String> {
        val native = NativePicture(memory = memory, stride = stride, size = size, turn = turn)
        val frame = native.frame(time = 1.seconds, pool = FramePool())
        frame.time shouldBe 1.seconds
        val pixels = frame.read { bytes -> bytes.toList().chunked(colors + 1) }.shouldNotBeNull()
        pixels.forEach { pixel -> pixel.last() shouldBe -1 }
        val letters = pixels.map { pixel -> Char(pixel.first().toInt()) }
        val lines = letters.chunked(frame.size.width)
        return lines.map { line -> line.joinToString(separator = "") }
    }

    test("the rows are copied without the space between them, and every pixel is covered") {
        picture(memory = memoryOf(rows), stride = 16) shouldBe rows
    }

    test("a picture that lies on its side or on its head is turned") {
        val turned = listOf(rows, listOf("da", "eb", "fc"), listOf("fed", "cba"), listOf("cf", "be", "ad"))
        turned.forEachIndexed { turns, expected ->
            picture(memory = memoryOf(rows), stride = 16, turn = PictureTurn(turns)) shouldBe expected
        }
    }

    test("a picture lies as the matrix of its track says, in all eight ways") {
        val lying = mapOf(
            listOf(1, 0, 0, 1) to rows,
            listOf(0, 1, -1, 0) to listOf("da", "eb", "fc"),
            listOf(-1, 0, 0, -1) to listOf("fed", "cba"),
            listOf(0, -1, 1, 0) to listOf("cf", "be", "ad"),
            listOf(-1, 0, 0, 1) to listOf("cba", "fed"),
            listOf(1, 0, 0, -1) to listOf("def", "abc"),
            listOf(0, 1, 1, 0) to listOf("ad", "be", "cf"),
            listOf(0, -1, -1, 0) to listOf("fc", "eb", "da"),
        )
        lying.forEach { [matrix, expected] ->
            val turn = PictureTurn.of(matrix.map(Int::toDouble))
            picture(memory = memoryOf(rows), stride = 16, turn = turn) shouldBe expected
        }
    }

    test("a picture whose last row comes first is read from below") {
        picture(memory = memoryOf(rows), stride = -16) shouldBe rows.reversed()
    }
})
