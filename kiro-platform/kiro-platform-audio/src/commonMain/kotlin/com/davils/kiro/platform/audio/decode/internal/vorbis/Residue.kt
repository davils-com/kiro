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

package com.davils.kiro.platform.audio.decode.internal.vorbis

import com.davils.kiro.platform.audio.decode.internal.PrefixTree

internal class Residue(bits: PackedBits, private val books: List<Codebook>) {
    private val kind = bits.bits(KIND_BITS)
    private val begin = bits.bits(PLACE_BITS)
    private val end = bits.bits(PLACE_BITS)
    private val partSize = bits.bits(PLACE_BITS) + 1
    private val classes = bits.bits(CLASS_BITS) + 1
    private val classBook = bits.bits(BOOK_BITS)
    private val stages: List<List<Int?>>

    init {
        val masks = List(classes) {
            val low = bits.bits(LOW_BITS)
            val high = bits.bits(HIGH_BITS.takeIf { bits.isSet() } ?: 0)
            high shl LOW_BITS or low
        }
        stages = masks.map { mask ->
            List(STAGES) { stage -> bookOf(bits = bits, isUsed = mask shr stage and 1 == 1) }
        }
        val used = stages.flatten().filterNotNull()
        ensure(kind <= 2 && classBook < books.size && books[classBook].dimensions > 0)
        ensure(used.all { book -> book < books.size && books[book].hasVectors })
    }

    private fun bookOf(bits: PackedBits, isUsed: Boolean): Int? {
        if (!isUsed) return null
        return bits.bits(BOOK_BITS)
    }

    fun read(bits: PackedBits, size: Int, silent: List<Boolean>): List<FloatArray> {
        val count = silent.size
        if (kind != 2) {
            val lines = List(count) { FloatArray(size) }
            if (!silent.all { isSilent -> isSilent }) fill(bits = bits, lines = lines, silent = silent)
            return lines
        }
        val joined = FloatArray(size * count)
        if (!silent.all { isSilent -> isSilent }) fill(bits = bits, lines = listOf(joined), silent = listOf(false))
        return List(count) { channel -> FloatArray(size) { index -> joined[index * count + channel] } }
    }

    private fun fill(bits: PackedBits, lines: List<FloatArray>, silent: List<Boolean>) {
        val size = lines.first().size
        val start = begin.coerceAtMost(size)
        val parts = (end.coerceAtMost(size) - start).coerceAtLeast(0) / partSize
        val perWord = books[classBook].dimensions
        val kinds = List(lines.size) { IntArray(parts) }
        for (stage in 0..<STAGES) {
            for (part in 0..<parts) {
                val isWord = stage == 0 && part % perWord == 0
                if (isWord) words(bits = bits, kinds = kinds, start = part, silent = silent)
                if (bits.isOver) return
                lines.forEachIndexed { channel, line ->
                    val book = stages[kinds[channel][part]][stage].takeUnless { silent[channel] }
                    val place = start + part * partSize
                    if (book != null) part(bits = bits, book = books[book], line = line, start = place)
                }
            }
        }
    }

    private fun words(bits: PackedBits, kinds: List<IntArray>, start: Int, silent: List<Boolean>) {
        val book = books[classBook]
        kinds.forEachIndexed { channel, kind ->
            if (!silent[channel]) {
                val word = book.read(bits).coerceAtLeast(0)
                if (classes > 1) split(word = word, kind = kind, start = start, last = start + book.dimensions - 1)
            }
        }
    }

    private fun split(word: Int, kind: IntArray, start: Int, last: Int) {
        var rest = word
        var place = last
        while (rest > 0 && place >= start) {
            if (place < kind.size) kind[place] = rest % classes
            rest /= classes
            place--
        }
    }

    private fun part(bits: PackedBits, book: Codebook, line: FloatArray, start: Int) {
        val isSpread = kind == 0
        val count = partSize / book.dimensions
        for (index in 0..<count) {
            val entry = book.read(bits)
            if (entry == PrefixTree.NOTHING) return
            val place = start + (index.takeIf { isSpread } ?: (index * book.dimensions))
            book.add(entry = entry, into = line, start = place, stride = count.takeIf { isSpread } ?: 1)
        }
    }

    private companion object {
        const val KIND_BITS: Int = 16
        const val PLACE_BITS: Int = 24
        const val CLASS_BITS: Int = 6
        const val BOOK_BITS: Int = 8
        const val LOW_BITS: Int = 3
        const val HIGH_BITS: Int = 5
        const val STAGES: Int = 8
    }
}
