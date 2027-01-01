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

package com.davils.kiro.platform.terminal.picture.internal

private const val BYTE: Int = 0xFF

private const val SHIFT: Int = 8

private const val PNG_SIZE: Int = 16

private const val GIF_SIZE: Int = 6

private const val BMP_SIZE: Int = 18

private const val WEBP_KIND: Int = 12

private const val FIRST_BLOCK: Int = 2

private const val BLOCK_HEAD: Int = 4

private const val FRAME_SIZE: Int = 5

private const val LEAST: Int = 32

private const val NUMBER_BITS: Int = 14

private const val NUMBER: Int = 0x3FFF

private const val WIDE_NUMBER: Int = 0xFF_FFFF

private const val LOSSY_SIZE: Int = 26

private const val LOSSLESS_SIZE: Int = 21

private const val EXTENDED_SIZE: Int = 24

private const val EXTENDED_HEIGHT: Int = 27

private val FRAMES: Set<Int> = (0xC0..0xCF).toSet() - setOf(0xC4, 0xC8, 0xCC)

internal object PictureHeaders {
    private val readers: Map<String, (ByteArray) -> Pair<Int, Int>?> = mapOf(
        "\u0089PNG\r\n\u001A\n" to { bytes -> wide(bytes, PNG_SIZE) to wide(bytes, PNG_SIZE + Int.SIZE_BYTES) },
        "GIF8" to { bytes -> little(bytes, GIF_SIZE) to little(bytes, GIF_SIZE + 2) },
        "\u00FF\u00D8" to ::jpeg,
        "BM" to { bytes -> bitmap(bytes) },
        "RIFF" to ::webp,
    )

    fun isPng(bytes: ByteArray): Boolean = isStart(bytes, readers.keys.first())

    fun sizeOf(bytes: ByteArray): Pair<Int, Int>? {
        if (bytes.size < LEAST) return null
        val reader = readers.entries.firstOrNull { [start] -> isStart(bytes, start) }?.value
        return reader?.invoke(bytes)?.takeIf { [width, height] -> width > 0 && height > 0 }
    }

    private fun isStart(bytes: ByteArray, start: String, from: Int = 0): Boolean =
        bytes.size >= from + start.length && start.indices.all { index -> at(bytes, from + index) == start[index].code }

    private fun jpeg(bytes: ByteArray): Pair<Int, Int>? {
        val blocks = generateSequence(FIRST_BLOCK) { place ->
            (place + 2 + big(bytes, place + 2)).takeIf { next -> next + BLOCK_HEAD + FRAME_SIZE <= bytes.size }
        }
        val frame = blocks.firstOrNull { place -> at(bytes, place) == BYTE && at(bytes, place + 1) in FRAMES }
        return frame?.let { place ->
            big(bytes, place + BLOCK_HEAD + 1 + 2) to big(bytes, place + BLOCK_HEAD + 1)
        }
    }

    private fun bitmap(bytes: ByteArray): Pair<Int, Int> {
        val height = tall(bytes, BMP_SIZE + Int.SIZE_BYTES)
        return tall(bytes, BMP_SIZE) to maxOf(a = height, b = -height)
    }

    private fun webp(bytes: ByteArray): Pair<Int, Int>? {
        if (isStart(bytes = bytes, start = "WEBPVP8X", from = SHIFT)) {
            val width = tall(bytes, EXTENDED_SIZE) and WIDE_NUMBER
            return width + 1 to (tall(bytes, EXTENDED_HEIGHT) and WIDE_NUMBER) + 1
        }
        val packed = tall(bytes, LOSSLESS_SIZE)
        val lossless = (packed and NUMBER) + 1 to (packed shr NUMBER_BITS and NUMBER) + 1
        val lossy = (little(bytes, LOSSY_SIZE) and NUMBER) to (little(bytes, LOSSY_SIZE + 2) and NUMBER)
        val isLossless = isStart(bytes = bytes, start = "VP8L", from = WEBP_KIND)
        return lossless.takeIf { isLossless } ?: lossy.takeIf { isStart(bytes, "VP8 ", WEBP_KIND) }
    }

    private fun at(bytes: ByteArray, place: Int): Int = bytes[place].toInt() and BYTE

    private fun big(bytes: ByteArray, place: Int): Int = at(bytes, place) shl SHIFT or at(bytes, place + 1)

    private fun little(bytes: ByteArray, place: Int): Int = at(bytes, place + 1) shl SHIFT or at(bytes, place)

    private fun wide(bytes: ByteArray, place: Int): Int = big(bytes, place) shl Short.SIZE_BITS or big(bytes, place + 2)

    private fun tall(bytes: ByteArray, place: Int): Int =
        little(bytes, place + 2) shl Short.SIZE_BITS or little(bytes, place)
}
