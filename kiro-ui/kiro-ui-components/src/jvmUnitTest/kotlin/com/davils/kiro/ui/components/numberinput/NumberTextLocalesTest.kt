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
import com.davils.kiro.translation.core.number.Grouping
import com.davils.kiro.translation.core.number.NumberStyle
import com.davils.kiro.ui.components.fixture.Cldr
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.ints.shouldBeGreaterThan
import java.math.BigDecimal

private const val NOTHING: String = "nothing"
private const val EXPECTED_LOCALES: Int = 600

private const val FRACTION_DIGITS: Int = 12

private const val SAMPLE: String = "1111.1"

private const val MILLION: Long = 1_111_111L

private const val THOUSANDS: Int = 3

private val MAGNITUDES: List<Double> = listOf(
    0.0,
    1.0,
    7.5,
    0.5,
    0.05,
    0.125,
    0.0005,
    12.0,
    999.0,
    1_000.0,
    1_234.0,
    1_234.5,
    1_500.0,
    9_999.99,
    12_345.0,
    12_345.6,
    100_000.0,
    1_234_567.0,
    12_345_678.25,
    9_876_543_210.5,
    123_456_789_012_345.0,
    1.0e15,
)

private val NUMBERS: List<Double> = MAGNITUDES + MAGNITUDES.drop(1).map { number -> -number }

private val EXTREMES: List<Double> =
    listOf(1.0e21, 1.5e99, 1.5e300, Double.MAX_VALUE, 1.0e-7, 1.5e-99, 1.5e-300, Double.MIN_VALUE)

private val FOREIGN: List<String> = listOf(
    "1.5",
    "1,5",
    "0.5",
    "0,5",
    "2,75",
    "0.125",
    "0,125",
    "0.0005",
    "1.234",
    "1,234",
    "1.234,5",
    "1,234.5",
    "1.2,3",
    "12.34.567",
    "1,2345",
    "1.234.567",
    "1,234,567",
    "12,34,567",
    "1 234,5",
    "1 234.5",
    "10 20",
    "24.12.2026",
    ".5",
    ",5",
    "5.",
    "1'234.5",
    "1\u2019234,5",
)

private val STYLES: List<NumberStyle> = Grouping.entries.map { grouping ->
    NumberStyle(maximumFractionDigits = FRACTION_DIGITS, grouping = grouping)
}

private fun Formats.writings(number: Double): Set<String> {
    val decimal = Decimal.of(number)
    return STYLES.map { style -> number(number = decimal, style = style) }.toSet()
}

private fun failuresOf(check: (formats: Formats, text: NumberText) -> List<String>): List<String> =
    Cldr.tags.flatMap { tag ->
        val formats = Cldr.formatsOf(tag)
        check(formats, NumberText(formats)).map { failure -> "$tag: $failure" }
    }

private fun plain(text: String): String {
    val shown = text.filterNot { sign -> sign.category == CharCategory.FORMAT }
    val spaced = shown.map { sign -> ' '.takeIf { sign.isWhitespace() } ?: sign }
    return spaced.joinToString("").replace(oldChar = '\'', newChar = '\u2019')
}

private fun hasLakhs(formats: Formats): Boolean {
    val runs = plain(formats.number(number = Decimal.of(MILLION), style = STYLES[Grouping.Always.ordinal]))
    val second = runs.split(runs.first { sign -> !sign.isDigit() && !sign.isSurrogate() })[1]
    return second.codePoints().count() < THOUSANDS
}

private fun meaningOf(formats: Formats, text: String): Double? {
    val sample = plain(formats.number(number = Decimal.of(SAMPLE), style = STYLES[Grouping.Always.ordinal]))
    val signs = sample.filterNot { sign -> sign.isDigit() || sign.isSurrogate() }
    val (group, decimal) = signs.toSet().map(Char::toString)
    val points = setOfNotNull(decimal, ".".takeIf { point -> point != group })
    val point = points.joinToString(separator = "", prefix = "[", postfix = "]", transform = Regex::escape)
    val space = "([ ${Regex.escape(group)}])"
    val lakh = "[1-9][0-9]?$space[0-9]{2}\\2[0-9]{3}".takeIf { hasLakhs(formats) }
    val sizes = listOfNotNull("[1-9][0-9]{0,2}(?:$space[0-9]{3})(?:\\1[0-9]{3})*", lakh)
    val whole = (sizes + "[0-9]+").joinToString(separator = "|", prefix = "(?:", postfix = ")")
    val number = Regex("$whole(?:$point[0-9]*)?|$point[0-9]+")
    val written = plain(text).takeIf(number::matches) ?: return null
    val fraction = written.lastIndexOfAny(points.toList())
    val digits = written.filter(Char::isDigit)
    val places = written.length - fraction - 1
    val shift = places.takeIf { fraction >= 0 } ?: 0
    val shifted = BigDecimal(digits).movePointLeft(shift)
    return shifted.toDouble()
}

class NumberTextLocalesTest : FunSpec({
    test("covers every locale of CLDR") {
        Cldr.tags.size shouldBeGreaterThan EXPECTED_LOCALES
    }

    test("reads back every number the field shows, in every locale") {
        val failures = failuresOf { _, text ->
            (NUMBERS + EXTREMES).mapNotNull { number ->
                val shown = text.format(number)
                val read = text.parse(shown)
                "$number is shown as $shown and read as ${read ?: NOTHING}".takeIf { read != number }
            }
        }

        failures.shouldBeEmpty()
    }

    test("shows a number without an exponent, in every locale") {
        val failures = failuresOf { _, text ->
            val shown = NUMBERS.map(text::format)
            shown.filter { written -> 'E' in written || 'e' in written }
        }

        failures.shouldBeEmpty()
    }

    test("reads every number as the locale writes it, grouped or not") {
        val failures = failuresOf { formats, text ->
            NUMBERS.flatMap { number ->
                val written = formats.writings(number).filter { writing -> text.parse(writing) != number }
                written.map { writing -> "$number, written as $writing, is ${text.parse(writing) ?: NOTHING}" }
            }
        }

        failures.shouldBeEmpty()
    }

    test("reads a number of another country as itself or not at all, in every locale") {
        val failures = failuresOf { formats, text ->
            val wrong = FOREIGN.filter { foreign ->
                val read = text.parse(foreign)
                val own = read?.let(formats::writings).orEmpty()
                read != meaningOf(formats = formats, text = foreign) && plain(foreign) !in own.map(::plain)
            }
            wrong.map { foreign -> "$foreign is read as ${text.parse(foreign) ?: NOTHING}" }
        }

        failures.shouldBeEmpty()
    }
})
