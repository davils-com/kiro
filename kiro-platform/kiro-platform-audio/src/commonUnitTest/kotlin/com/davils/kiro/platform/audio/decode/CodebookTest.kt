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

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.vorbis.Codebook
import com.davils.kiro.platform.audio.decode.internal.vorbis.PackedBits
import com.davils.kiro.platform.audio.fixture.TinyVorbis.evenBook
import com.davils.kiro.platform.audio.fixture.packed
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.shouldBe

class CodebookTest : FunSpec({
    test("every code finds its entry") {
        val sizes = listOf(1, 2, 3, 3)
        val book = bookOf(sizes)
        val codes = packed {
            bits(value = 0L, count = 1)
            bits(value = 1L, count = 2)
            bits(value = 3L, count = 3)
            bits(value = 7L, count = 3)
        }
        val bits = PackedBits(codes)
        List(sizes.size) { book.read(bits) } shouldBe sizes.indices.toList()
    }

    test("a single entry is found by both bits") {
        val bits = PackedBits(byteArrayOf(2))
        val book = bookOf(listOf(0, 1, 0))
        List(2) { book.read(bits) } shouldBe listOf(1, 1)
    }

    test("a book may use no entry at all") {
        bookOf(listOf(0, 0)).read(PackedBits(byteArrayOf(0))) shouldBe -1
    }

    context("codes that leave a gap or do not fit are damaged") {
        val broken = listOf(listOf(2), listOf(1, 2), listOf(3, 3, 3), listOf(1, 1, 1))
        withTests(broken) { sizes ->
            val error = shouldThrow<AudioException> { bookOf(sizes) }
            error.failure.reason shouldBe AudioFailureReason.Damaged
        }
    }

    test("a book that is larger than any sound needs is refused before it takes memory") {
        val file = packed { evenBook(entries = 1L shl 20, size = 20L) }
        val error = shouldThrow<AudioException> { Codebook(PackedBits(file)) }
        error.failure.reason shouldBe AudioFailureReason.TooLarge
    }
}) {
    private companion object {
        fun bookOf(sizes: List<Int>): Codebook {
            val bytes = packed {
                bits(value = 0x564342L, count = 24)
                bits(value = 1L, count = 16)
                bits(value = sizes.size.toLong(), count = 24)
                bits(value = 0L, count = 1)
                bits(value = 1L, count = 1)
                sizes.forEach { size ->
                    bits(value = 1L.takeIf { size > 0 } ?: 0L, count = 1)
                    if (size > 0) bits(value = size - 1L, count = 5)
                }
                bits(value = 0L, count = 4)
            }
            return Codebook(PackedBits(bytes))
        }
    }
}
