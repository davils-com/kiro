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

internal class HalfPlan(val sizes: List<Int>, private val table: Int, val hasBoost: Boolean = false) {
    fun countsOf(kind: Int): List<Int> = counts[table][kind]

    companion object {
        private const val FIRST_END: Int = 400
        private const val SECOND_END: Int = 500
        private const val INTENSITY_FIRST_END: Int = 180
        private const val INTENSITY_SECOND_END: Int = 244
        private const val THREE: Int = 3
        private const val FOUR: Int = 4
        private const val FIVE: Int = 5
        private const val SIX: Int = 6
        private const val SIXTEEN: Int = 16
        private const val THIRTY_SIX: Int = 36
        private const val SIXTY_FOUR: Int = 64

        private val counts: List<List<List<Int>>> = listOf(
            listOf(listOf(6, 5, 5, 5), listOf(9, 9, 9, 9), listOf(6, 9, 9, 9)),
            listOf(listOf(6, 5, 7, 3), listOf(9, 9, 12, 6), listOf(6, 9, 12, 6)),
            listOf(listOf(11, 10, 0, 0), listOf(18, 18, 0, 0), listOf(15, 18, 0, 0)),
            listOf(listOf(7, 7, 7, 0), listOf(12, 12, 12, 0), listOf(6, 15, 12, 0)),
            listOf(listOf(6, 6, 6, 3), listOf(12, 9, 9, 6), listOf(6, 12, 9, 6)),
            listOf(listOf(8, 8, 5, 0), listOf(15, 12, 9, 0), listOf(6, 18, 9, 0)),
        )

        fun of(code: Int, isIntensity: Boolean): HalfPlan = intensity(code / 2).takeIf { isIntensity } ?: plain(code)

        private fun plain(code: Int): HalfPlan {
            val high = code / SIXTEEN
            val second = code - FIRST_END
            val third = code - SECOND_END
            val low = HalfPlan(listOf(high / FIVE, high % FIVE, code % SIXTEEN / FOUR, code % FOUR), table = 0)
            val middle = HalfPlan(listOf(second / FOUR / FIVE, second / FOUR % FIVE, second % FOUR, 0), table = 1)
            return low.takeIf { code < FIRST_END }
                ?: middle.takeIf { code < SECOND_END }
                ?: HalfPlan(sizes = listOf(third / THREE, third % THREE, 0, 0), table = 2, hasBoost = true)
        }

        private fun intensity(code: Int): HalfPlan {
            val low = code % THIRTY_SIX
            val second = code - INTENSITY_FIRST_END
            val third = code - INTENSITY_SECOND_END
            val first = HalfPlan(sizes = listOf(code / THIRTY_SIX, low / SIX, low % SIX, 0), table = THREE)
            val middle = listOf(second % SIXTY_FOUR / SIXTEEN, second % SIXTEEN / FOUR, second % FOUR, 0)
            return first.takeIf { code < INTENSITY_FIRST_END }
                ?: HalfPlan(sizes = middle, table = FOUR).takeIf { code < INTENSITY_SECOND_END }
                ?: HalfPlan(sizes = listOf(third / THREE, third % THREE, 0, 0), table = FIVE)
        }
    }
}
