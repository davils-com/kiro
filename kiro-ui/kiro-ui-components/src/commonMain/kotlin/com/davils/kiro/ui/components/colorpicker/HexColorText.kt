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
import com.davils.kiro.ui.core.color.hexColor
import com.davils.kiro.ui.core.color.toHex

private const val PREFIX: String = "#"
private const val LONG_DIGITS: Int = 6

internal class HexColorText(private val isAlphaAllowed: Boolean) {
    fun format(color: Color): String {
        val text = color.adapted().toHex()
        return text.uppercase()
    }

    fun parse(text: String, isShortAllowed: Boolean = true): Color? {
        val digits = text.trim().removePrefix(PREFIX)
        val isComplete = isShortAllowed || digits.length >= LONG_DIGITS
        val color = hexColor(text).takeIf { isComplete }
        return color?.adapted()
    }

    override fun equals(other: Any?): Boolean = other is HexColorText && isAlphaAllowed == other.isAlphaAllowed

    override fun hashCode(): Int = isAlphaAllowed.hashCode()

    private fun Color.adapted(): Color = takeIf { isAlphaAllowed } ?: copy(alpha = 1f)
}
