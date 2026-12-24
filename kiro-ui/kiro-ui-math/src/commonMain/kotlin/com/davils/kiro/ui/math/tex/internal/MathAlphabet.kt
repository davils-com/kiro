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

package com.davils.kiro.ui.math.tex.internal

private val SmallGreek: IntRange = 0x3B1..0x3C9
private val Letters: List<IntRange> =
    listOf('A'.code..'Z'.code, 'a'.code..'z'.code, '0'.code..'9'.code, 0x391..0x3A9, SmallGreek)
private val GreekVariants: List<Int> = listOf(0x2202, 0x3F5, 0x3D1, 0x3F0, 0x3D5, 0x3F1, 0x3D6)

internal enum class MathAlphabet(
    private val upper: Int,
    private val lower: Int,
    private val digits: Int = '0'.code,
    private val greekUpper: Int = 0x391,
    private val greekLower: Int = 0x3B1,
) {
    Roman(upper = 'A'.code, lower = 'a'.code),
    Italic(upper = 0x1D434, lower = 0x1D44E, greekUpper = 0x1D6E2, greekLower = 0x1D6FC),
    Bold(upper = 0x1D400, lower = 0x1D41A, digits = 0x1D7CE, greekUpper = 0x1D6A8, greekLower = 0x1D6C2),
    BoldItalic(upper = 0x1D468, lower = 0x1D482, digits = 0x1D7CE, greekUpper = 0x1D71C, greekLower = 0x1D736),
    DoubleStruck(upper = 0x1D538, lower = 0x1D552, digits = 0x1D7D8),
    Script(upper = 0x1D49C, lower = 0x1D4B6),
    Fraktur(upper = 0x1D504, lower = 0x1D51E),
    SansSerif(upper = 0x1D5A0, lower = 0x1D5BA, digits = 0x1D7E2),
    Monospace(upper = 0x1D670, lower = 0x1D68A, digits = 0x1D7F6),
    ;

    fun letterOf(code: Int): Int {
        val firsts = listOf(upper, lower, digits, greekUpper, greekLower)
        val range = Letters.indexOfFirst { letters -> code in letters }
        val moved = firsts.getOrNull(range)?.let { first -> first + code - Letters[range].first } ?: variantOf(code)
        return Elsewhere[moved] ?: moved
    }

    private fun variantOf(code: Int): Int {
        val variant = GreekVariants.indexOf(code)
        val isStyled = variant >= 0 && greekLower != SmallGreek.first
        return (greekLower + SmallGreek.count() + variant).takeIf { isStyled } ?: code
    }

    companion object {
        private val Plain: Map<Int, Int> by lazy {
            val codes = Letters.flatten() + GreekVariants
            entries.flatMap { alphabet -> codes.map { code -> alphabet.letterOf(code) to code } }.toMap()
        }

        fun plainOf(code: Int): Int = Plain[code] ?: code

        fun isSmallGreek(code: Int): Boolean = code in SmallGreek || code in GreekVariants
    }
}

private val Elsewhere: Map<Int, Int> = mapOf(
    0x1D455 to 0x210E, 0x1D49D to 0x212C, 0x1D4A0 to 0x2130, 0x1D4A1 to 0x2131, 0x1D4A3 to 0x210B, 0x1D4A4 to 0x2110,
    0x1D4A7 to 0x2112, 0x1D4A8 to 0x2133, 0x1D4AD to 0x211B, 0x1D4BA to 0x212F, 0x1D4BC to 0x210A, 0x1D4C4 to 0x2134,
    0x1D506 to 0x212D, 0x1D50B to 0x210C, 0x1D50C to 0x2111, 0x1D515 to 0x211C, 0x1D51D to 0x2128, 0x1D53A to 0x2102,
    0x1D53F to 0x210D, 0x1D545 to 0x2115, 0x1D547 to 0x2119, 0x1D548 to 0x211A, 0x1D549 to 0x211D, 0x1D551 to 0x2124,
)
