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

package com.davils.kiro.platform.audio.decode.internal.mpeg

import com.davils.kiro.platform.audio.decode.internal.big
import com.davils.kiro.platform.audio.decode.internal.latin

internal class MpegStart private constructor(val frames: Long?, val delay: Int, val padding: Int) {
    val lead: Long get() = delay.toLong() + DECODER_DELAY

    companion object {
        private const val DECODER_DELAY: Int = 529
        private const val NAME: Int = 4
        private const val WORD: Int = 4
        private const val HAS_FRAMES: Int = 1
        private const val HAS_BYTES: Int = 2
        private const val HAS_PLACES: Int = 4
        private const val HAS_QUALITY: Int = 8
        private const val PLACES: Int = 100
        private const val DELAYS: Int = 21
        private const val DELAY_SIZE: Int = 3
        private const val DELAY_BITS: Int = 12
        private const val DELAY_MASK: Int = 0xFFF
        private const val OLD_START: Int = 36
        private const val OLD_FRAMES: Int = 14

        fun of(frame: ByteArray, head: MpegHead): MpegStart? {
            val at = head.sideStart + head.sideSize
            val name = nameAt(frame = frame, index = at)
            val isNamed = name == "Xing" || name == "Info"
            if (isNamed) return new(frame = frame, start = at + NAME)
            return old(frame).takeIf { nameAt(frame = frame, index = OLD_START) == "VBRI" }
        }

        private fun old(frame: ByteArray): MpegStart {
            val frames = numberAt(frame = frame, index = OLD_START + OLD_FRAMES, size = WORD)
            return MpegStart(frames = frames.takeIf { count -> count > 0L }, delay = -DECODER_DELAY, padding = 0)
        }

        private fun new(frame: ByteArray, start: Int): MpegStart {
            val flags = numberAt(frame = frame, index = start, size = WORD).toInt()
            val count = numberAt(frame = frame, index = start + WORD, size = WORD)
            val fields = listOf(HAS_FRAMES to WORD, HAS_BYTES to WORD, HAS_PLACES to PLACES, HAS_QUALITY to WORD)
            val size = fields.sumOf { [flag, size] -> size.takeIf { flags and flag != 0 } ?: 0 }
            val delays = numberAt(frame = frame, index = start + WORD + size + DELAYS, size = DELAY_SIZE).toInt()
            val hasDelays = delays != 0
            return MpegStart(
                frames = count.takeIf { flags and HAS_FRAMES != 0 && count > 0L },
                delay = (delays shr DELAY_BITS).takeIf { hasDelays } ?: -DECODER_DELAY,
                padding = delays and DELAY_MASK,
            )
        }

        private fun nameAt(frame: ByteArray, index: Int): String {
            if (index + NAME > frame.size) return ""
            return frame.latin(index = index, size = NAME)
        }

        private fun numberAt(frame: ByteArray, index: Int, size: Int): Long =
            frame.takeIf { bytes -> index + size <= bytes.size }?.big(index = index, size = size) ?: 0L
    }
}
