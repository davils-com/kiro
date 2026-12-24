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

package com.davils.kiro.platform.audio.decode.internal

private const val BYTE_MASK: Int = 0xFF
private const val BYTE_BITS: Int = 8

internal fun ByteArray.unsigned(index: Int): Int = this[index].toInt() and BYTE_MASK

internal fun ByteArray.little(index: Int, size: Int): Long =
    (index + size - 1 downTo index).fold(0L) { value, at -> value shl BYTE_BITS or unsigned(at).toLong() }

internal fun ByteArray.big(index: Int, size: Int): Long =
    (index..<index + size).fold(0L) { value, at -> value shl BYTE_BITS or unsigned(at).toLong() }

internal fun ByteArray.latin(index: Int, size: Int): String =
    CharArray(size) { at -> unsigned(index + at).toChar() }.concatToString()
