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

internal class Bands(longSizes: String, shortSizes: String) {
    val long: IntArray = limitsOf(longSizes)
    val short: IntArray = limitsOf(shortSizes)

    companion object {
        const val LONG_COUNT: Int = 22
        const val SHORT_COUNT: Int = 13
        const val WINDOWS: Int = 3

        private const val HALF_LONG: String = "6 6 6 6 6 6 8 10 12 14 16 20 24 28 32 38 46 52 60 68 58 54"
        private const val HALF_SHORT: String = "4 4 4 6 8 10 12 14 18 24 30 40 18"

        private val half = Bands(longSizes = HALF_LONG, shortSizes = HALF_SHORT)

        private val all: List<Bands> = listOf(
            Bands(
                longSizes = "4 4 4 4 4 4 6 6 8 8 10 12 16 20 24 28 34 42 50 54 76 158",
                shortSizes = "4 4 4 4 6 8 10 12 14 18 22 30 56",
            ),
            Bands(
                longSizes = "4 4 4 4 4 4 6 6 6 8 10 12 16 18 22 28 34 40 46 54 54 192",
                shortSizes = "4 4 4 4 6 6 10 12 14 16 20 26 66",
            ),
            Bands(
                longSizes = "4 4 4 4 4 4 6 6 8 10 12 16 20 24 30 38 46 56 68 84 102 26",
                shortSizes = "4 4 4 4 6 8 12 16 20 26 34 42 12",
            ),
            Bands(longSizes = HALF_LONG, shortSizes = "4 4 4 6 6 8 10 14 18 26 32 42 18"),
            Bands(
                longSizes = "6 6 6 6 6 6 8 10 12 14 16 18 22 26 32 38 46 54 62 70 76 36",
                shortSizes = "4 4 4 6 8 10 12 14 18 24 32 44 12",
            ),
            half,
            half,
            half,
            Bands(
                longSizes = "12 12 12 12 12 12 16 20 24 28 32 40 48 56 64 76 90 2 2 2 2 2",
                shortSizes = "8 8 8 12 16 20 24 28 36 2 2 2 26",
            ),
        )

        fun of(rateIndex: Int): Bands = all[rateIndex]

        private fun limitsOf(sizes: String): IntArray {
            val limits = sizes.split(' ').runningFold(0) { limit, size -> limit + size.toInt() }
            return limits.toIntArray()
        }
    }
}
