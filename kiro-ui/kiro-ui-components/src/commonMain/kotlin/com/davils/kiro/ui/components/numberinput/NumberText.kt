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

package com.davils.kiro.ui.components.numberinput

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.number.Decimal
import kotlin.math.abs
import kotlin.math.floor

private const val SAMPLE: String = "1234.5"
private const val WHOLE_LIMIT: Double = 1e15

internal class NumberText(private val decimal: Char, private val grouping: Char?) {
    constructor(formats: Formats) : this(signs = signsOf(formats))

    private constructor(signs: String) : this(
        decimal = signs.lastOrNull() ?: '.',
        grouping = signs.firstOrNull()?.takeIf { signs.length > 1 },
    )

    fun format(value: Double): String {
        val isWhole = floor(value) == value && abs(value) < WHOLE_LIMIT
        val whole = value.toLong()
        val plain = whole.toString().takeIf { isWhole } ?: value.toString()
        return plain.replace(oldChar = '.', newChar = decimal)
    }

    fun parse(text: String): Double? {
        val kept = text.filterNot { sign -> sign == grouping || sign.isWhitespace() }
        val ascii = kept.map { sign -> sign.digitToIntOrNull()?.digitToChar() ?: sign }
        val plain = ascii.joinToString(separator = "")
        val number = plain.replace(oldChar = decimal, newChar = '.').toDoubleOrNull()
        return number?.takeIf { parsed -> parsed.isFinite() }
    }

    override fun equals(other: Any?): Boolean = other is NumberText && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    private fun values(): List<Any?> = listOf(decimal, grouping)
}

private fun signsOf(formats: Formats): String {
    val sample = formats.number(Decimal.of(SAMPLE))
    return sample.filterNot { sign -> sign.isDigit() }
}
