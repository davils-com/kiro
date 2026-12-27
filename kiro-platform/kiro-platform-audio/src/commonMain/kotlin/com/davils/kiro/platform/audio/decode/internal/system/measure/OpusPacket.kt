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

internal object OpusPacket {
    const val LONGEST: Double = 0.12
    private const val MODE_SHIFT: Int = 3
    private const val COUNT_MASK: Int = 3
    private const val FRAME_MASK: Int = 0x3F
    private const val MIXED: Int = 12
    private const val MUSIC: Int = 16
    private const val SIZES: Int = 4
    private val speech: List<Double> = listOf(0.01, 0.02, 0.04, 0.06)
    private val mixed: List<Double> = listOf(0.01, 0.02)
    private val music: List<Double> = listOf(0.0025, 0.005, 0.01, 0.02)

    fun secondsOf(first: Int, second: Int): Double {
        val mode = first shr MODE_SHIFT
        val quiet = speech.takeIf { mode < MIXED } ?: mixed
        val lengths = quiet.takeIf { mode < MUSIC } ?: music
        val count = (second and FRAME_MASK).takeIf { first and COUNT_MASK == COUNT_MASK }
        val own = 2.takeIf { first and COUNT_MASK != 0 } ?: 1
        return (lengths[mode % SIZES % lengths.size] * (count ?: own)).coerceAtMost(LONGEST)
    }
}
