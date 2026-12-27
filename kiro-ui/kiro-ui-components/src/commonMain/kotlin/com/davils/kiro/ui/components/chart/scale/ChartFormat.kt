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

package com.davils.kiro.ui.components.chart.scale

import kotlin.math.abs
import kotlin.math.roundToLong

private const val HUNDRED: Double = 100.0
private const val CENTS: Long = 100L
private const val WHOLE_FROM: Double = 1e15
private const val MAX_DIGITS: Int = 21
private const val POINT: Char = '.'
private const val EXPONENT: Char = 'E'

internal object ChartFormat {
    const val MISSING: String = "–"

    fun number(value: Double): String {
        if (!value.isFinite()) return MISSING
        val size = abs(value)
        val written = centsOf(size).takeIf { size < WHOLE_FROM } ?: wholeOf(size)
        val isNegative = value < 0.0 && written != "0"
        return "-".takeIf { isNegative }.orEmpty() + written
    }

    fun reading(value: Double?, format: (Double) -> String): String = value?.let(format) ?: MISSING

    private fun centsOf(size: Double): String {
        val cents = (size * HUNDRED).roundToLong()
        val decimals = (cents % CENTS).toString().padStart(length = 2, padChar = '0')
        return "${cents / CENTS}$POINT$decimals".trimEnd('0').trimEnd(POINT)
    }

    private fun wholeOf(size: Double): String {
        val written = size.toString().uppercase()
        val mantissa = written.substringBefore(EXPONENT)
        val exponent = written.substringAfter(delimiter = EXPONENT, missingDelimiterValue = "0").toInt()
        val places = mantissa.substringBefore(POINT).length + exponent
        val digits = mantissa.filter { char -> char != POINT }
        if (places <= MAX_DIGITS) return digits.padEnd(length = places, padChar = '0').take(places)
        return "${mantissa.trimEnd('0').trimEnd(POINT)}$EXPONENT$exponent"
    }
}

internal fun chartNumbers(): (Double) -> String = ChartFormat::number
