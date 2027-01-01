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

package com.davils.kiro.platform.terminal.picture.kitty.internal

import com.davils.kiro.platform.terminal.picture.PictureFormat
import com.davils.kiro.platform.terminal.picture.internal.PictureData
import com.davils.kiro.platform.terminal.picture.internal.PictureHeaders
import com.davils.kompress.core.CompressionException
import com.davils.kompress.core.DecompressionLimits
import com.davils.kompress.core.decompress
import com.davils.kompress.deflate.Zlib
import kotlinx.io.bytestring.ByteString

private const val RGB: Int = 24

private const val RGBA: Int = 32

private const val PNG: Int = 100

private const val PIXEL: Int = 4

private const val SOLID: Byte = -1

internal class KittyData(private val limit: Int) {
    fun isKnown(keys: KittyKeys): Boolean {
        val isDirect = keys.letter(key = "t", default = 'd') == 'd'
        val isPlain = keys.letter(key = "o", default = 'z') == 'z'
        return isDirect && isPlain && formatOf(keys) in setOf(RGB, RGBA, PNG)
    }

    fun read(keys: KittyKeys, bytes: ByteArray): PictureData? {
        val plain = bytes.takeIf { !keys.has("o") } ?: inflated(bytes)
        if (formatOf(keys) == PNG) return plain?.let(::png)
        return plain?.let { found -> pixels(keys, found) }
    }

    private fun formatOf(keys: KittyKeys): Int = keys.pixels("f").takeIf { format -> format > 0 } ?: RGBA

    private fun png(bytes: ByteArray): PictureData? =
        PictureData.ofFile(bytes, limit).takeIf { PictureHeaders.isPng(bytes) }

    private fun pixels(keys: KittyKeys, bytes: ByteArray): PictureData? {
        val width = keys.pixels("s")
        val height = keys.pixels("v")
        val parts = formatOf(keys) / Byte.SIZE_BITS
        val count = width.toLong() * height
        val isFine = count > 0 && count * PIXEL <= limit && bytes.size.toLong() == count * parts
        if (!isFine) return null
        val whole = bytes.takeIf { parts == PIXEL } ?: widened(bytes, parts)
        return PictureData(format = PictureFormat.Pixels, width = width, height = height, bytes = whole)
    }

    private fun widened(bytes: ByteArray, parts: Int): ByteArray = ByteArray(bytes.size / parts * PIXEL) { index ->
        val part = index % PIXEL
        bytes[index / PIXEL * parts + part.coerceAtMost(parts - 1)].takeIf { part < parts } ?: SOLID
    }

    private fun inflated(bytes: ByteArray): ByteArray? {
        val zlib = Zlib(limits = DecompressionLimits(maximumOutputBytes = limit.toLong().coerceAtLeast(1)))
        return try {
            zlib.decompress(ByteString(bytes)).toByteArray()
        } catch (_: CompressionException) {
            null
        }
    }
}
