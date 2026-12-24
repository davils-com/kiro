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

package com.davils.kiro.platform.audio.fixture

internal class PackedWriter {
    private val bits = mutableListOf<Int>()

    fun bits(value: Long, count: Int) {
        repeat(count) { index -> bits += (value shr index and 1L).toInt() }
    }

    fun toByteArray(): ByteArray = ByteArray((bits.size + Byte.SIZE_BITS - 1) / Byte.SIZE_BITS) { index ->
        val byte = (0..<Byte.SIZE_BITS).sumOf { place -> bitAt(index * Byte.SIZE_BITS + place) shl place }
        byte.toByte()
    }

    private fun bitAt(index: Int): Int = bits.getOrNull(index) ?: 0
}

internal fun packed(block: PackedWriter.() -> Unit): ByteArray {
    val writer = PackedWriter()
    writer.block()
    return writer.toByteArray()
}
