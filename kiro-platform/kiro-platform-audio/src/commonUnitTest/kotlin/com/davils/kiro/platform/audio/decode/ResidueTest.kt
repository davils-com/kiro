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

package com.davils.kiro.platform.audio.decode

import com.davils.kiro.platform.audio.decode.internal.vorbis.Codebook
import com.davils.kiro.platform.audio.decode.internal.vorbis.PackedBits
import com.davils.kiro.platform.audio.decode.internal.vorbis.Residue
import com.davils.kiro.platform.audio.fixture.PackedWriter
import com.davils.kiro.platform.audio.fixture.TinyVorbis
import com.davils.kiro.platform.audio.fixture.TinyVorbis.evenBook
import com.davils.kiro.platform.audio.fixture.TinyVorbis.plainBook
import com.davils.kiro.platform.audio.fixture.packed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

class ResidueTest : FunSpec({
    test("a word names the classes of its parts, and those behind the block are left out") {
        val book = bookOf {
            evenBook(entries = 8L, size = 3L, dimensions = 3L)
        }
        val packet = packed {
            bits(value = 3L, count = 3)
            bits(value = 0L, count = 4)
            bits(value = 1L, count = 3)
            bits(value = 0L, count = 2)
        }
        val lines = residueOf(book).read(bits = PackedBits(packet), size = SIZE, silent = listOf(false))
        lines.map(FloatArray::toList) shouldBe listOf(listOf(1f, 1f, 1f, 1f, 0f, 0f, 1f, 1f))
    }

    test("a block costs no more with a book of many dimensions") {
        val residue = residueOf(bookOf { plainBook(dimensions = 0xFFFFL) })
        val packet = ByteArray(SIZE)
        val silent = List(8) { false }
        val time = measureTime {
            repeat(20_000) { residue.read(bits = PackedBits(packet), size = SIZE, silent = silent) }
        }
        time shouldBeLessThan 5.seconds
    }
}) {
    private companion object {
        const val SIZE: Int = 8

        fun bookOf(write: PackedWriter.() -> Unit): Codebook = Codebook(PackedBits(packed(write)))

        fun values(): Codebook = bookOf {
            plainBook()
            bits(value = 1L, count = 4)
            bits(value = TinyVorbis.numberOf(0), count = 32)
            bits(value = 0L, count = 32 + 4 + 1 + 2)
        }

        fun residueOf(classes: Codebook): Residue {
            val head = packed {
                bits(value = 1L, count = 16)
                bits(value = 0L, count = 24)
                bits(value = SIZE.toLong(), count = 24)
                bits(value = 1L, count = 24)
                bits(value = 1L, count = 6)
                bits(value = 0L, count = 8 + 3 + 1)
                bits(value = 1L, count = 3)
                bits(value = 0L, count = 1)
                bits(value = 1L, count = 8)
            }
            return Residue(bits = PackedBits(head), books = listOf(classes, values()))
        }
    }
}
