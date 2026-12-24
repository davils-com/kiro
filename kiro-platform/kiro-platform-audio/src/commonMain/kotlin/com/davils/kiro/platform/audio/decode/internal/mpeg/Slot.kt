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

internal class Slot(val start: Int, val size: Int, val target: Int, val step: Int, val window: Int) {
    val end: Int get() = start + size

    val isLong: Boolean get() = window < 0

    companion object {
        private const val MIXED_FULL: Int = 8
        private const val MIXED_HALF: Int = 6
        private const val FIRST_MIXED_SHORT: Int = 3
        private const val RATES: Int = 9

        private val long: List<List<Slot>> = List(RATES) { rate -> longSlots(Bands.of(rate), Bands.LONG_COUNT) }
        private val short: List<List<Slot>> = List(RATES) { rate -> shortSlots(Bands.of(rate), 0) }
        private val mixed: List<List<Slot>> = List(RATES) { rate ->
            val bands = Bands.of(rate)
            longSlots(bands, MIXED_FULL.takeIf { rate < FIRST_MIXED_SHORT } ?: MIXED_HALF) +
                shortSlots(bands, FIRST_MIXED_SHORT)
        }

        fun of(granule: Granule, rateIndex: Int): List<Slot> {
            val split = mixed.takeIf { granule.isMixed } ?: short
            val rates = split.takeIf { granule.isShort } ?: long
            return rates[rateIndex]
        }

        private fun longSlots(bands: Bands, count: Int): List<Slot> = List(count) { band ->
            val start = bands.long[band]
            Slot(start = start, size = bands.long[band + 1] - start, target = start, step = 1, window = -1)
        }

        private fun shortSlots(bands: Bands, first: Int): List<Slot> = (first..<Bands.SHORT_COUNT).flatMap { band ->
            val size = bands.short[band + 1] - bands.short[band]
            val group = bands.short[band] * Bands.WINDOWS
            List(Bands.WINDOWS) { window ->
                Slot(
                    start = group + window * size,
                    size = size,
                    target = group + window,
                    step = Bands.WINDOWS,
                    window = window,
                )
            }
        }
    }
}
