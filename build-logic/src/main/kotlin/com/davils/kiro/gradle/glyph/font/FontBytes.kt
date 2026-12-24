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

package com.davils.kiro.gradle.glyph.font

import java.nio.ByteBuffer

private const val BYTE: Int = 0xFF
private const val SHORT: Int = 0xFFFF
private const val BYTE_BITS: Int = 8

internal class FontBytes(private val buffer: ByteBuffer, val start: Int = 0) {
    fun at(offset: Int): FontBytes = FontBytes(buffer = buffer, start = start + offset)

    fun byte(offset: Int): Int = buffer.get(start + offset).toInt() and BYTE

    fun short(offset: Int): Int = buffer.getShort(start + offset).toInt()

    fun unsigned(offset: Int): Int = short(offset) and SHORT

    fun int(offset: Int): Int = buffer.getInt(start + offset)

    fun offset(offset: Int, size: Int): Int =
        (0 until size).fold(initial = 0) { value, index -> (value shl BYTE_BITS) or byte(offset + index) }

    fun text(offset: Int, length: Int): String =
        CharArray(length) { index -> Char(byte(offset + index)) }.concatToString()
}
