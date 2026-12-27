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

package com.davils.kiro.translation.core.format

import com.davils.kiro.translation.core.fixture.Comparison
import com.davils.kiro.translation.core.number.CurrencyDisplay
import com.davils.kiro.translation.core.number.CurrencySign
import com.davils.kiro.translation.core.number.CurrencyStyle
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.Money
import com.ibm.icu.number.LocalizedNumberFormatter
import com.ibm.icu.number.Notation
import com.ibm.icu.number.NumberFormatter
import com.ibm.icu.number.NumberFormatter.SignDisplay
import com.ibm.icu.number.NumberFormatter.UnitWidth
import com.ibm.icu.number.Precision
import com.ibm.icu.number.Scale
import com.ibm.icu.util.Currency
import com.ibm.icu.util.ULocale
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import java.math.BigDecimal
import java.math.RoundingMode
import com.ibm.icu.util.MeasureUnit as IcuUnit

private const val EXPECTED_LOCALES: Int = 600

private const val FRACTION_DIGITS: Int = 3

private const val PERCENT_PLACES: Int = 2

private val NUMBERS: List<String> = listOf("0", "1", "2", "1.5", "1234.5", "-9876543.219", "12345", "0.005")

private val LARGE_NUMBERS: List<String> = listOf(
    "950", "999", "1234", "999999", "1500000", "12345678", "1000000", "123456789012", "15000", "1000", "999.6", "1040",
    "1000.4", "2000", "10000", "100000", "1000000000", "-1000", "-1234", "-1000000", "-1000000000",
)

private val CURRENCIES: List<String> = listOf("EUR", "USD", "JPY", "CHF")

private val DISPLAYS: Map<CurrencyDisplay, UnitWidth> = mapOf(
    CurrencyDisplay.Symbol to UnitWidth.SHORT,
    CurrencyDisplay.NarrowSymbol to UnitWidth.NARROW,
    CurrencyDisplay.Code to UnitWidth.ISO_CODE,
)

private val UNITS: Map<MeasureUnit, IcuUnit> = mapOf(
    MeasureUnit.Kilometer to IcuUnit.KILOMETER,
    MeasureUnit.KilowattHour to IcuUnit.KILOWATT_HOUR,
    MeasureUnit.Day to IcuUnit.DAY,
    MeasureUnit.Celsius to IcuUnit.CELSIUS,
)

private val WIDTHS: Map<FormatWidth, UnitWidth> = mapOf(
    FormatWidth.Long to UnitWidth.FULL_NAME,
    FormatWidth.Short to UnitWidth.SHORT,
    FormatWidth.Narrow to UnitWidth.NARROW,
)

private val EUROPEAN_REGIONS: Set<String> = setOf(
    "150", "BE", "CH", "CZ", "DE", "DK", "EE", "ES", "FI", "FR", "GE", "HU", "IT", "LT", "LV", "NL", "NO", "PL", "PT",
    "RO", "SE", "SI", "SK", "UA",
)

private val EUROPEAN_ENGLISH: Set<String> = EUROPEAN_REGIONS.map { region -> "en-$region" }.toSet()

private val UNNAMED: Set<String> = EUROPEAN_ENGLISH + "en-AT"

private fun icuOf(locale: ULocale): LocalizedNumberFormatter =
    NumberFormatter.withLocale(locale).roundingMode(RoundingMode.HALF_UP)

private fun LocalizedNumberFormatter.money(currency: String): LocalizedNumberFormatter =
    unit(Currency.getInstance(currency))

private fun LocalizedNumberFormatter.money(currency: String, width: UnitWidth): LocalizedNumberFormatter =
    money(currency).unitWidth(width)

private fun LocalizedNumberFormatter.measured(unit: IcuUnit, width: UnitWidth): LocalizedNumberFormatter =
    unit(unit).unitWidth(width)

private fun LocalizedNumberFormatter.percent(): LocalizedNumberFormatter =
    unit(IcuUnit.PERCENT).scale(Scale.powerOfTen(PERCENT_PLACES))

private fun pairs(
    numbers: List<String>,
    mine: (Decimal) -> String,
    theirs: LocalizedNumberFormatter,
): List<Pair<String, String>> =
    numbers.map { number -> mine(Decimal.of(number)) to "${theirs.format(BigDecimal(number))}" }

class NumberComparisonTest : FunSpec({
    test("almost every locale of CLDR is one of ICU as well") {
        Comparison.count shouldBeGreaterThan EXPECTED_LOCALES
    }

    test("numbers are written as ICU does") {
        Comparison
            .differing { formats, locale ->
                val icu = icuOf(locale).precision(Precision.maxFraction(FRACTION_DIGITS))
                pairs(numbers = NUMBERS, mine = { number -> formats.number(number) }, theirs = icu)
            } shouldBe emptySet()
    }

    test("percentages are written as ICU does") {
        Comparison
            .differing { formats, locale ->
                val scaled = icuOf(locale).percent()
                val icu = scaled.precision(Precision.integer())
                pairs(numbers = NUMBERS, mine = { number -> formats.percent(number) }, theirs = icu)
            } shouldBe emptySet()
    }

    test("large numbers are shortened as ICU does, except where Asturian has no long form") {
        Comparison.differing { formats, locale ->
            val short = icuOf(locale).notation(Notation.compactShort())
            val long = icuOf(locale).notation(Notation.compactLong())
            val shortened = pairs(numbers = LARGE_NUMBERS, mine = { number -> formats.compact(number) }, theirs = short)
            val written = { number: Decimal -> formats.compact(number, FormatWidth.Long) }
            shortened + pairs(numbers = LARGE_NUMBERS, mine = written, theirs = long)
        } shouldBe setOf("ast")
    }

    test("money is written as ICU does, except in the English of Europe, where CLDR puts the symbol behind") {
        DISPLAYS.forEach { (display, width) ->
            Comparison.differing { formats, locale ->
                CURRENCIES.flatMap { currency ->
                    val icu = icuOf(locale).money(currency, width)
                    val style = CurrencyStyle(display = display)
                    pairs(NUMBERS, { number -> formats.currency(Money(number, currency), style) }, icu)
                }
            } shouldBe EUROPEAN_ENGLISH
        }
    }

    test("money in bookkeeping is written as ICU does, with the same exception") {
        Comparison.differing { formats, locale ->
            CURRENCIES.flatMap { currency ->
                val money = icuOf(locale).money(currency)
                val icu = money.sign(SignDisplay.ACCOUNTING)
                val style = CurrencyStyle(sign = CurrencySign.Accounting)
                pairs(NUMBERS, { number -> formats.currency(Money(number, currency), style) }, icu)
            }
        } shouldBe EUROPEAN_ENGLISH
    }

    test("named currencies are written as ICU does where it can, except in Burmese and Cyrillic Montenegrin") {
        Comparison.differing { formats, locale ->
            CURRENCIES.filterNot { locale.toLanguageTag() in UNNAMED }.flatMap { currency ->
                val icu = icuOf(locale).money(currency = currency, width = UnitWidth.FULL_NAME)
                val style = CurrencyStyle(display = CurrencyDisplay.Name)
                pairs(NUMBERS, { number -> formats.currency(Money(number, currency), style) }, icu)
            }
        } shouldBe setOf("my", "sr-Cyrl-ME")
    }

    test("units are written as ICU does, except in Cyrillic Montenegrin, which ICU writes in Latin") {
        Comparison.differing { formats, locale ->
            UNITS.entries.flatMap { (unit, icuUnit) ->
                WIDTHS.entries.flatMap { (width, icuWidth) ->
                    val measured = icuOf(locale).measured(unit = icuUnit, width = icuWidth)
                    val icu = measured.precision(Precision.maxFraction(FRACTION_DIGITS))
                    pairs(NUMBERS, { number -> formats.unit(value = number, unit = unit, width = width) }, icu)
                }
            }
        } shouldBe setOf("sr-Cyrl-ME")
    }
})
