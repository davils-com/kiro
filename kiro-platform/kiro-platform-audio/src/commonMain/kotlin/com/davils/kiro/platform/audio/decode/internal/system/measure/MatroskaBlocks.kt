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

package com.davils.kiro.platform.audio.decode.internal.system.measure

import com.davils.kiro.platform.audio.decode.internal.big
import com.davils.kiro.platform.audio.decode.internal.unsigned

internal class MatroskaBlocks(private val bytes: ByteArray) {
    private var at = 0
    private var channels = 1
    private var seconds = 0.0
    private var isOpus = true

    fun measure(): Measure? {
        val isMatroska = bytes.size >= WORD && bytes.big(index = 0, size = WORD) == EBML
        if (!isMatroska) return null
        while (at < bytes.size) element()
        return Measure(seconds = seconds, channels = channels).takeIf { isOpus }
    }

    private fun element() {
        val idSize = sizeAt(at)
        val id = bytes.big(index = at, size = minOf(a = idSize, b = bytes.size - at))
        at += idSize
        val length = lengthAt()
        if (id in parents) return
        val end = (at + length).coerceAtMost(bytes.size.toLong()).toInt()
        when (id) {
            in blocks -> block(end)
            CHANNELS -> channels = maxOf(a = channels, b = bytes.big(index = at, size = end - at).toInt())
            CODEC -> isOpus = isOpus && (bytes.names(at = at, name = "A_OPUS") || bytes.names(at = at, name = "V_"))
        }
        at = end
    }

    private fun block(end: Int) {
        val start = at + sizeAt(at) + TIME
        if (start >= end) return
        val isLaced = bytes.unsigned(start - 1) and LACING != 0
        val laced = bytes.unsigned(start) + 1
        seconds += OpusPacket.LONGEST.times(laced).takeIf { isLaced } ?: secondsAt(bytes = bytes, at = start)
    }

    private fun lengthAt(): Long {
        val size = sizeAt(at)
        val isWhole = at + size <= bytes.size
        val value = bytes.takeIf { isWhole }?.big(index = at, size = size) ?: 0L
        at += size
        return value and (1L shl size * LENGTH_BITS) - 1
    }

    private fun sizeAt(index: Int): Int {
        val first = bytes.getOrElse(index) { 1 }.toInt() and BYTE
        return (first.countLeadingZeroBits() - UNUSED + 1).coerceAtMost(LONGEST)
    }

    private companion object {
        const val EBML: Long = 0x1A45DFA3
        const val CHANNELS: Long = 0x9F
        const val CODEC: Long = 0x86
        const val WORD: Int = 4
        const val TIME: Int = 3
        const val LACING: Int = 6
        const val LENGTH_BITS: Int = 7
        const val BYTE: Int = 0xFF
        const val UNUSED: Int = 24
        const val LONGEST: Int = 8
        val parents: Set<Long> = setOf(0x18538067, 0x1F43B675, 0xA0, 0x1654AE6B, 0xAE, 0xE1)
        val blocks: Set<Long> = setOf(0xA3, 0xA1)
    }
}
