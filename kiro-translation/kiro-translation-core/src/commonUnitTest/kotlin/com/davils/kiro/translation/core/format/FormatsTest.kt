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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.translation.core.format

import com.davils.kiro.translation.core.Limits
import com.davils.kiro.translation.core.fixture.Offered
import com.davils.kiro.translation.core.locale.TextDirection
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.Money
import com.davils.kiro.translation.core.number.NumberStyle
import com.davils.kiro.translation.core.plural.PluralCategory
import com.davils.kiro.translation.core.plural.PluralRules
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.UtcOffset

private const val NAME: String = "Müller"

private const val AMOUNT: Long = 1_234_567L

class FormatsTest : FunSpec({
    test("numbers have the signs and digits of the language and its parents") {
        Formats(Offered.German).number(AMOUNT) shouldBe "1.234.567"
        Formats(Offered.Bavarian).number(AMOUNT) shouldBe "1.234.567"
        Formats(Offered.Arabic).number(Decimal.of("1234.5")) shouldBe "١٬٢٣٤٫٥"
        Formats(Offered.German).percent(Decimal.of("0.5")) shouldBe "50%"
    }

    test("the hours follow the cycle that is asked for, with the period of the day where the language has one") {
        val formats = Formats(Offered.Clock)
        val evening = LocalTime(hour = 18, minute = 5, second = 9)
        formats.time(evening) shouldBe "18:05"
        formats.time(time = evening, style = TimeStyle(hours = HourCycle.TwelveHours)) shouldBe "6:05 in the evening"
        val hour = TimeStyle(precision = TimePrecision.Hour, hours = HourCycle.TwelveHours)
        formats.time(time = evening, style = hour) shouldBe "6 PM"
        formats.time(time = LocalTime(hour = 0, minute = 0), style = hour) shouldBe "12 AM"
        val seconds = TimeStyle(precision = TimePrecision.Second, hours = HourCycle.TwelveHours)
        formats.time(time = evening, style = seconds) shouldBe "6:05:09 PM"
    }

    test("a weekday above a column is as long as every name of the week fits") {
        val formats = Formats(Offered.Clock)
        val lengths = listOf(Int.MAX_VALUE, 3, 2, 1, 0)
        lengths.map { length -> formats.weekday(day = DayOfWeek.WEDNESDAY, length = length) } shouldBe
            listOf("Wednesday", "Wed", "We", "W", "W")
        formats.weekday(DayOfWeek.SUNDAY) shouldBe "Sunday"
        Formats(Offered.English).weekday(day = DayOfWeek.MONDAY, length = 2) shouldBe "MO"
    }

    test("a language without data for a format still writes something that can be read") {
        val formats = Formats(Offered.English)
        formats.currency(Money(amount = Decimal.of("5"), currency = "EUR")) shouldBe "EUR\u00A05.00"
        formats.unit(value = Decimal.of("5"), unit = MeasureUnit.Kilometer) shouldBe "5 kilometer"
        formats.date(LocalDate.parse("2026-12-31")) shouldBe "2026-12-31"
        formats.time(LocalTime.parse("18:30")) shouldBe "18:30"
        formats.dateTime(LocalDateTime.parse("2026-12-31T18:30")) shouldBe "2026-12-31 18:30"
        formats.offset(UtcOffset.parse("-05:30")) shouldBe "GMT-5:30"
        formats.offset(UtcOffset.parse("+01:00")) shouldBe "GMT+1"
        formats.offset(UtcOffset.ZERO) shouldBe "GMT"
        formats.relative(amount = -3, unit = RelativeUnit.Day) shouldBe "-3 day"
        formats.list(listOf("A", "B", "C")) shouldBe "A, B, C"
        formats.list(emptyList()) shouldBe ""
        formats.compact(Decimal.of("1234")) shouldBe "1234"
        formats.firstDayOfWeek shouldBe DayOfWeek.MONDAY
    }

    test("a list is bounded") {
        shouldThrow<IllegalArgumentException> { Formats(Offered.German).list(List(Limits.MAX_LIST_ITEMS + 1) { "A" }) }
    }

    test("a language is named in the language of the user, or in itself") {
        val formats = Formats(Offered.German)
        formats.languageName(Offered.English) shouldBe "Englisch"
        formats.languageName(Offered.Arabic) shouldBe "ar"
        Formats(Offered.Arabic).languageName(Offered.German) shouldBe "Deutsch"
    }

    test("a value is isolated where its direction may change the text around it") {
        val german = Formats(Offered.German)
        german.isolated(NAME) shouldBe NAME
        german.isolated("שלום") shouldBe "\u2068שלום\u2069"
        german.isolated("a\u202Egnp.exe") shouldBe "\u2068agnp.exe\u2069"
        Formats(Offered.Arabic).isolated(NAME) shouldBe "\u2068$NAME\u2069"
        Formats(Offered.Arabic).direction shouldBe TextDirection.RightToLeft
        german.direction shouldBe TextDirection.LeftToRight
    }

    test("the plural follows the number as it is shown") {
        val rules = PluralRules.of(mapOf(PluralCategory.One to "i = 1 and v = 0"))
        val formats = Formats(Offered.German)
        formats.category(Decimal.of("1"), NumberStyle.Default, rules) shouldBe PluralCategory.One
        formats.category(Decimal.of("1"), NumberStyle(minimumFractionDigits = 1), rules) shouldBe PluralCategory.Other
        rules.categories shouldBe setOf(PluralCategory.One, PluralCategory.Other)
        "$rules" shouldBe "PluralRules(one, other)"
        shouldThrow<IllegalArgumentException> { PluralRules.of(mapOf(PluralCategory.One to "x = 1")) }
        shouldThrow<IllegalArgumentException> { PluralRules.of(mapOf(PluralCategory.One to "i 1")) }
        shouldThrow<IllegalArgumentException> { PluralRules.of(mapOf(PluralCategory.One to "i = a")) }
    }

    test("formats and their styles are values") {
        Formats(Offered.German) shouldBe Formats(Offered.German)
        Formats(Offered.German).hashCode() shouldBe Formats(Offered.German).hashCode()
        Formats(Offered.German) shouldNotBe Formats(language = Offered.German, region = "AT")
        "${Formats(Offered.German)}" shouldBe "Formats(language=de, region=null, isDraftAllowed=false)"
        val values = listOf(DateStyle(), TimeStyle(), ListStyle(), RelativeStyle())
        values shouldBe listOf(DateStyle(), TimeStyle(), ListStyle(), RelativeStyle())
        values.map(Any::hashCode) shouldBe
            listOf(DateStyle(), TimeStyle(), ListStyle(), RelativeStyle()).map(Any::hashCode)
        "$values" shouldBe "[DateStyle(fields=YearMonthDay, length=Medium), " +
            "TimeStyle(precision=Minute, hours=Auto), ListStyle(kind=And, width=Long), " +
            "RelativeStyle(numeric=Auto, width=Long)]"
    }
})
