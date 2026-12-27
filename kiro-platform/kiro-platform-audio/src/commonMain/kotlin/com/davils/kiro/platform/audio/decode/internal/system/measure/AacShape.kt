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

internal object AacShape {
    const val FRAMES: Int = 1_024
    const val LOWEST: Int = 7_350
    const val WITH_CENTER: Int = 4
    private val rates: List<Int> =
        listOf(96_000, 88_200, 64_000, 48_000, 44_100, 32_000, 24_000, 22_050, 16_000, 12_000, 11_025, 8_000, LOWEST)
    private val channels: List<Int> = listOf(Measure.MOST_CHANNELS, 2, 2, 3, 4, 5, 6)

    fun rateOf(index: Int): Int = rates.getOrNull(index) ?: LOWEST

    fun channelsOf(layout: Int): Int = channels.getOrNull(layout) ?: Measure.MOST_CHANNELS
}
