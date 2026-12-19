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

package com.davils.kiro.translation.compiler.message

private const val PLANE_MASK: Int = 0xFFFF

private const val NON_CHARACTER: Int = 0xFFFE

private val EXCLUDED: List<IntRange> = listOf(
    0x0000..0x002A,
    0x002C..0x0040,
    0x005B..0x005E,
    0x0060..0x0060,
    0x007B..0x00A0,
    0x061C..0x061C,
    0x1680..0x1680,
    0x2000..0x200A,
    0x200E..0x200F,
    0x2028..0x202F,
    0x205F..0x205F,
    0x2066..0x2069,
    0x3000..0x3000,
    0xD800..0xDFFF,
    0xFDD0..0xFDEF,
)

internal object Characters {
    fun isWhitespace(character: Char?): Boolean = character in setOf(' ', '\t', '\r', '\n', '\u3000')

    fun isBidi(character: Char?): Boolean =
        character != null && (character in "\u061C\u200E\u200F" || character in '\u2066'..'\u2069')

    fun isNameStart(codePoint: Int): Boolean =
        codePoint and PLANE_MASK < NON_CHARACTER && EXCLUDED.none { range -> codePoint in range }

    fun isNamePart(codePoint: Int): Boolean =
        isNameStart(codePoint) || codePoint in '0'.code..'9'.code || codePoint == '-'.code || codePoint == '.'.code
}
