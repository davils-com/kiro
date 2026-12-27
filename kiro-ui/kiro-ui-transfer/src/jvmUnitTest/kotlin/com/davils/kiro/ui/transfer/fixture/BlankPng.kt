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

package com.davils.kiro.ui.transfer.fixture

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.util.zip.CRC32
import java.util.zip.DeflaterOutputStream

internal object BlankPng {
    private const val HEAD: Int = 13
    private const val DEPTH: Byte = 8
    private const val COLORS: Byte = 2
    private const val SAMPLES: Int = 3
    private const val DENSITY: Int = 9
    private const val PER_METER: Int = 11_811
    private val start: ByteArray = byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10)

    fun of(width: Int, height: Int): ByteArray {
        val head = ByteBuffer.allocate(HEAD)
        head.putInt(width).putInt(height)
        head.put(DEPTH).put(COLORS)
        val density = ByteBuffer.allocate(DENSITY)
        density.putInt(PER_METER).putInt(PER_METER)
        density.put(1)
        val pixels = ByteArrayOutputStream()
        val row = ByteArray(width * SAMPLES + 1)
        DeflaterOutputStream(pixels).use { packed -> repeat(height) { packed.write(row) } }
        val parts = part("IHDR", head.array()) + part("pHYs", density.array()) + part("IDAT", pixels.toByteArray())
        return start + parts + part("IEND", ByteArray(0))
    }

    private fun part(name: String, content: ByteArray): ByteArray {
        val named = name.encodeToByteArray() + content
        val sum = CRC32()
        sum.update(named)
        val whole = ByteBuffer.allocate(named.size + 2 * Int.SIZE_BYTES)
        whole.putInt(content.size).put(named)
        return whole.putInt(sum.value.toInt()).array()
    }
}
