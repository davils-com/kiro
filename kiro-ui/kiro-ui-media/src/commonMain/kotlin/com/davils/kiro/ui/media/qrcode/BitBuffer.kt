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

package com.davils.kiro.ui.media.qrcode

private const val BYTE: Int = 8

internal class BitBuffer {
    private val bits: MutableList<Boolean> = mutableListOf()

    val size: Int
        get() = bits.size

    fun append(value: Int, length: Int) {
        for (index in length - 1 downTo 0) bits += value ushr index and 1 == 1
    }

    fun bytes(): List<Int> = bits.chunked(BYTE) { chunk ->
        chunk.foldIndexed(0) { index, byte, bit -> byte or ((1 shl BYTE - 1 - index).takeIf { bit } ?: 0) }
    }
}
