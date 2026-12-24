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

import com.davils.kiro.platform.audio.decode.internal.unsigned

internal class MpegHead private constructor(
    val rateIndex: Int,
    val sampleRate: Int,
    val bitRate: Int,
    val channels: Int,
    val size: Int,
    private val mode: Int,
    private val extension: Int,
    private val isProtected: Boolean,
) {
    val isFull: Boolean get() = rateIndex < FULL_RATES

    val granules: Int get() = 2.takeIf { isFull } ?: 1

    val frames: Int get() = granules * GRANULE

    val sideStart: Int get() = SIZE + (CHECK.takeIf { isProtected } ?: 0)

    val sideSize: Int
        get() {
            val stereo = FULL_STEREO.takeIf { isFull } ?: FULL_MONO
            val mono = FULL_MONO.takeIf { isFull } ?: HALF_MONO
            return stereo.takeIf { channels == 2 } ?: mono
        }

    val isMiddleSide: Boolean get() = mode == JOINT && extension and 2 != 0

    val isIntensity: Boolean get() = mode == JOINT && extension and 1 != 0

    fun isLike(other: MpegHead): Boolean = rateIndex == other.rateIndex && channels == other.channels

    companion object {
        const val SIZE: Int = 4
        const val GRANULE: Int = 576
        private const val CHECK: Int = 2
        private const val FULL_RATES: Int = 3
        private const val FULL_STEREO: Int = 32
        private const val FULL_MONO: Int = 17
        private const val HALF_MONO: Int = 9
        private const val JOINT: Int = 1
        private const val MONO: Int = 3
        private const val SYNC: Int = 0xFF
        private const val SYNC_REST: Int = 0xE0
        private const val VERSION_SHIFT: Int = 3
        private const val VERSION_FULL: Int = 3
        private const val VERSION_HALF: Int = 2
        private const val VERSION_NONE: Int = 1
        private const val LAYER_THREE: Int = 1
        private const val RATE_NONE: Int = 3
        private const val BIT_RATE_NONE: Int = 15
        private const val NIBBLE: Int = 4
        private const val SLOT: Int = 72_000
        private const val EXTENSION_SHIFT: Int = 4
        private const val MODE_SHIFT: Int = 6

        private val rates: List<Int> =
            listOf(44_100, 48_000, 32_000, 22_050, 24_000, 16_000, 11_025, 12_000, 8_000)
        private val fullRates: List<Int> =
            listOf(0, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320)
        private val halfRates: List<Int> =
            listOf(0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160)

        fun of(bytes: ByteArray, start: Int): MpegHead? {
            val second = bytes.unsigned(start + 1)
            val third = bytes.unsigned(start + 2)
            val isHead = bytes.unsigned(start) == SYNC && isKind(second) && isSpeed(third)
            if (!isHead) return null
            val rate = third shr 2 and 3
            val speed = third shr NIBBLE
            val family = familyOf(second shr VERSION_SHIFT and 3)
            val bitRate = (fullRates.takeIf { family == 0 } ?: halfRates)[speed]
            val index = family * FULL_RATES + rate
            val slots = SLOT * (2.takeIf { family == 0 } ?: 1)
            val last = bytes.unsigned(start + SIZE - 1)
            return MpegHead(
                rateIndex = index,
                sampleRate = rates[index],
                bitRate = bitRate,
                channels = 1.takeIf { last shr MODE_SHIFT == MONO } ?: 2,
                size = slots * bitRate / rates[index] + (third shr 1 and 1),
                mode = last shr MODE_SHIFT,
                extension = last shr EXTENSION_SHIFT and 3,
                isProtected = second and 1 == 0,
            )
        }

        private fun isKind(second: Int): Boolean {
            val isThree = second shr 1 and 3 == LAYER_THREE && second shr VERSION_SHIFT and 3 != VERSION_NONE
            return isThree && second and SYNC_REST == SYNC_REST
        }

        private fun isSpeed(third: Int): Boolean {
            val isRate = third shr 2 and 3 != RATE_NONE
            return isRate && third shr NIBBLE in 1..<BIT_RATE_NONE
        }

        private fun familyOf(version: Int): Int =
            0.takeIf { version == VERSION_FULL } ?: 1.takeIf { version == VERSION_HALF } ?: 2
    }
}
