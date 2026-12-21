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

package com.davils.kiro.ui.components.colorpicker

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

private const val RADIX: Int = 16
private const val RGB_MASK: Int = 0xFFFFFF
private const val BYTE_MASK: Int = 0xFF
private const val ALPHA_SHIFT: Int = 24
private const val RED_SHIFT: Int = 16
private const val GREEN_SHIFT: Int = 8
private const val RGB_DIGITS: Int = 6
private const val RGBA_DIGITS: Int = 8
private const val BYTE_DIGITS: Int = 2
private const val SHORT_RGB_DIGITS: Int = 3
private const val SHORT_RGBA_DIGITS: Int = 4
private const val PREFIX: String = "#"
private const val OPAQUE: String = "FF"

internal class HexColorText(private val isAlphaAllowed: Boolean) {
    fun format(color: Color): String {
        val argb = color.toArgb()
        val rgb = digitsOf(number = argb and RGB_MASK, length = RGB_DIGITS)
        val alpha = digitsOf(number = argb ushr ALPHA_SHIFT, length = BYTE_DIGITS)
        val shown = alpha.takeIf { isAlphaAllowed && alpha != OPAQUE }.orEmpty()
        return PREFIX + rgb + shown
    }

    fun parse(text: String, isShortAllowed: Boolean = true): Color? {
        val digits = text.trim().removePrefix(PREFIX)
        val isShort = digits.length == SHORT_RGB_DIGITS || digits.length == SHORT_RGBA_DIGITS
        val doubled = digits.map { digit -> "$digit$digit" }
        val full = doubled.joinToString(separator = "").takeIf { isShort && isShortAllowed } ?: digits
        val isHex = full.all { digit -> digit.digitToIntOrNull(RADIX) != null }
        val isLong = full.length == RGB_DIGITS || full.length == RGBA_DIGITS
        if (!isHex || !isLong) return null
        val rgb = full.take(RGB_DIGITS).toInt(RADIX)
        val alpha = full.drop(RGB_DIGITS).ifEmpty { OPAQUE }
        return Color(
            red = rgb shr RED_SHIFT and BYTE_MASK,
            green = rgb shr GREEN_SHIFT and BYTE_MASK,
            blue = rgb and BYTE_MASK,
            alpha = alpha.toInt(RADIX).takeIf { isAlphaAllowed } ?: BYTE_MASK,
        )
    }

    override fun equals(other: Any?): Boolean = other is HexColorText && isAlphaAllowed == other.isAlphaAllowed

    override fun hashCode(): Int = isAlphaAllowed.hashCode()
}

private fun digitsOf(number: Int, length: Int): String {
    val digits = number.toString(RADIX).uppercase()
    return digits.padStart(length = length, padChar = '0')
}
