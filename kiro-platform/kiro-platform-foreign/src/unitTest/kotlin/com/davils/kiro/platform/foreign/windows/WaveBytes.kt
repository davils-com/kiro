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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kore.core.annotation.DavilsInternal
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal object WaveBytes {
    const val RATE: Int = 48_000

    const val FRAMES: Int = 2 * RATE

    private const val HEAD: Int = 44
    private const val REST: Int = 36
    private const val FORMAT: Int = 16
    private const val BITS: Short = 16
    private const val PLAIN: Short = 1
    private const val MONO: Short = 1
    private const val FRAME: Short = 2
    private const val SIZE: Int = FRAMES * FRAME

    private val file: ByteArray by lazy {
        val bytes = ByteBuffer.allocate(HEAD + SIZE).order(ByteOrder.LITTLE_ENDIAN)
        bytes.put("RIFF".encodeToByteArray()).putInt(REST + SIZE)
        bytes.put("WAVEfmt ".encodeToByteArray()).putInt(FORMAT)
        bytes.putShort(PLAIN).putShort(MONO)
        bytes.putInt(RATE).putInt(RATE * FRAME)
        bytes.putShort(FRAME).putShort(BITS)
        bytes.put("data".encodeToByteArray()).putInt(SIZE)
        repeat(FRAMES) { index -> bytes.putShort(index.toShort()) }
        bytes.array()
    }

    fun of(onRead: suspend (Long) -> Unit = {}): NativeBytes =
        NativeBytes(size = file.size.toLong()) { at, into, offset, length ->
            onRead(at)
            val start = at.toInt()
            val count = minOf(a = length, b = file.size - start)
            val _ = file.copyInto(
                destination = into,
                destinationOffset = offset,
                startIndex = start,
                endIndex = start + count,
            )
            count
        }
}
