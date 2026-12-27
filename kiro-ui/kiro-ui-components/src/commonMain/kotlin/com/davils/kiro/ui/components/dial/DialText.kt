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

package com.davils.kiro.ui.components.dial

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.ui.components.texts.ComponentTexts
import kotlin.math.abs
import kotlin.math.roundToLong

private const val FRACTION_DIGITS: Int = 3
private const val SCALE: Double = 1_000.0

internal class DialText(private val formats: Formats) {
    fun angle(value: Float): String {
        val message = ComponentTexts.angleSlider.value(value = decimalOf(value))
        return message.text(formats)
    }

    fun number(value: Float): String = formats.number(decimalOf(value))

    override fun equals(other: Any?): Boolean = other is DialText && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}

private fun decimalOf(value: Float): Decimal {
    val known = value.takeIf { written -> written.isFinite() } ?: 0f
    val thousandths = (known.toDouble() * SCALE).roundToLong()
    val figures = abs(thousandths).toString()
    val digits = figures.padStart(length = FRACTION_DIGITS + 1, padChar = '0')
    val fraction = digits.takeLast(FRACTION_DIGITS).trimEnd('0')
    val sign = "-".takeIf { thousandths < 0 }.orEmpty()
    val point = ".".takeIf { fraction.isNotEmpty() }.orEmpty()
    return Decimal.of(sign + digits.dropLast(FRACTION_DIGITS) + point + fraction)
}
