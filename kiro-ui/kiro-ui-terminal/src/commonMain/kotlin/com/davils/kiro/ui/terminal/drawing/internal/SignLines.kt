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

package com.davils.kiro.ui.terminal.drawing.internal

private const val FIRST: Int = 0x2500

private const val FIRST_DOUBLE: Int = 0x2550

private const val FIRST_HALF: Int = 0x2574

private const val WEIGHTS: Int = 4

internal const val NO_LINE: Int = 0

internal const val LIGHT: Int = 1

internal const val HEAVY: Int = 2

internal const val DOUBLE: Int = 3

internal object SignLines {
    private const val PLAIN: String =
        "0101020210102020000000000000000000000000000000000110021001200220" +
            "0011001200210022110012002100220010011002200120021110121021101120" +
            "2120221012202220101110122011102120212012102220220111011202110212" +
            "0121012202210222110111021201120221012102220122021111111212111212" +
            "211111212121211222111122122122121222212222212222"

    private const val DOUBLED: String =
        "0303303003100130033000130031003313003100330010033001300313103130" +
            "3330101330313033031301310333130331013303131331313333"

    private const val HALVES: String =
        "000110000100001000022000020000200201102001022010"

    fun of(code: Int): String? {
        val found = weightsAt(text = PLAIN, index = code - FIRST)
            ?: weightsAt(text = DOUBLED, index = code - FIRST_DOUBLE)
            ?: weightsAt(text = HALVES, index = code - FIRST_HALF)
        return found?.takeIf { weights -> weights.any { weight -> weight != '0' } }
    }

    private fun weightsAt(text: String, index: Int): String? {
        val start = index * WEIGHTS
        if (start !in text.indices) return null
        return text.substring(startIndex = start, endIndex = start + WEIGHTS)
    }
}
