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

internal class LineClass(bits: PackedBits, books: Int) {
    val dimensions: Int = bits.bits(DIMENSION_BITS) + 1
    val choiceBits: Int = bits.bits(2)
    val master: Int? = bits.bits(BOOK_BITS.takeIf { choiceBits > 0 } ?: 0).takeIf { choiceBits > 0 }
    private val choices = IntArray(1 shl choiceBits) { bits.bits(BOOK_BITS) - 1 }

    init {
        val highest = maxOf(a = master ?: 0, b = choices.max())
        ensure(highest < books)
    }

    fun bookOf(choice: Int): Int? = choices[choice and choices.size - 1].takeIf { book -> book >= 0 }

    private companion object {
        const val DIMENSION_BITS: Int = 3
        const val BOOK_BITS: Int = 8
    }
}
