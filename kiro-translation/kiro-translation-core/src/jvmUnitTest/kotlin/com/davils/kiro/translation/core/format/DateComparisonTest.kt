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

import com.davils.kiro.translation.core.fixture.Cldr
import com.davils.kiro.translation.core.fixture.Comparison
import com.davils.kiro.translation.core.number.Decimal
import com.ibm.icu.text.DateFormat
import com.ibm.icu.text.RelativeDateTimeFormatter
import com.ibm.icu.text.RelativeDateTimeFormatter.RelativeDateTimeUnit
import com.ibm.icu.util.Calendar
import com.ibm.icu.util.GregorianCalendar
import com.ibm.icu.util.TimeZone
import com.ibm.icu.util.ULocale
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone.Companion.UTC
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import java.util.Date
import kotlin.time.Instant
import com.ibm.icu.text.ListFormatter as IcuLists

private val MOMENTS: List<LocalDateTime> = listOf(
    LocalDateTime.parse("2026-12-31T00:05:09"),
    LocalDateTime.parse("2005-03-04T13:45:00"),
    LocalDateTime.parse("2026-08-12T12:00:00"),
)

private val LENGTHS: Map<DateLength, Int> = mapOf(
    DateLength.Long to DateFormat.LONG,
    DateLength.Medium to DateFormat.MEDIUM,
    DateLength.Short to DateFormat.SHORT,
)

private val SKELETONS: Map<DateStyle, String> = mapOf(
    DateStyle(DateFields.YearMonthDayWeekday, DateLength.Short) to "yMEd",
    DateStyle(DateFields.MonthDay, DateLength.Long) to "MMMMd",
    DateStyle(DateFields.MonthDay, DateLength.Medium) to "MMMd",
    DateStyle(DateFields.MonthDay, DateLength.Short) to "Md",
    DateStyle(DateFields.MonthDayWeekday, DateLength.Medium) to "MMMEd",
    DateStyle(DateFields.DayWeekday, DateLength.Medium) to "Ed",
    DateStyle(DateFields.Weekday, DateLength.Long) to "EEEE",
    DateStyle(DateFields.Weekday, DateLength.Medium) to "E",
    DateStyle(DateFields.YearMonth, DateLength.Long) to "yMMMM",
    DateStyle(DateFields.YearMonth, DateLength.Short) to "yM",
)

private const val YEAR: Int = 5

private val NOON: LocalTime = LocalTime(hour = 12, minute = 0)

private val EDGES: List<LocalDate> =
    listOf(Instant.DISTANT_PAST, Instant.DISTANT_FUTURE).map { moment -> moment.toLocalDateTime(UTC).date } +
        listOf(LocalDate(year = 0, month = 1, day = 1), LocalDate(year = -44, month = 3, day = 15))

private val STYLES: List<DateStyle> = DateFields.entries.flatMap { fields ->
    DateLength.entries.map { length -> DateStyle(fields = fields, length = length) }
}

private val LISTS: List<List<String>> = listOf(
    listOf("A", "B"),
    listOf("A", "B", "C"),
    listOf("A", "B", "C", "Io"),
    listOf("A", "ocho"),
    listOf("A", "hielo"),
)

private const val ALEF: String = "\u05D0"

private const val BET: String = "\u05D1"

private val HEBREW: List<List<String>> =
    listOf(listOf(ALEF, BET), listOf(ALEF, BET, ALEF), listOf("A", BET), listOf(ALEF, "5"))

private const val START_OF_ISOLATE: Char = '\u2068'

private const val END_OF_ISOLATE: Char = '\u2069'

private val ISOLATES: Set<Char> = setOf(START_OF_ISOLATE, END_OF_ISOLATE)

private val UNITS: Map<RelativeUnit, RelativeDateTimeUnit> = mapOf(
    RelativeUnit.Second to RelativeDateTimeUnit.SECOND,
    RelativeUnit.Hour to RelativeDateTimeUnit.HOUR,
    RelativeUnit.Day to RelativeDateTimeUnit.DAY,
    RelativeUnit.Year to RelativeDateTimeUnit.YEAR,
)

private val AMOUNTS: List<Long> = listOf(-200L, -2L, -1L, 0L, 1L, 2L, 5L)

private fun calendarOf(moment: LocalDateTime, locale: ULocale): Calendar {
    val calendar = GregorianCalendar(TimeZone.GMT_ZONE, locale)
    calendar.gregorianChange = Date(Long.MIN_VALUE)
    calendar.clear()
    calendar.set(moment.year, moment.month.number - 1, moment.day, moment.hour, moment.minute, moment.second)
    return calendar
}

private fun icu(moment: LocalDateTime, locale: ULocale, create: (Calendar, ULocale) -> DateFormat): String {
    val gregorian = ULocale(locale.name).setKeywordValue("calendar", "gregorian")
    val calendar = calendarOf(moment = moment, locale = gregorian)
    val format = create(calendar, gregorian)
    format.calendar = calendar
    return format.format(calendar.time)
}

class DateComparisonTest : FunSpec({
    test("dates are written as ICU does, except the Roman month of Hawaiian") {
        Comparison.differing { formats, locale ->
            MOMENTS.flatMap { moment ->
                LENGTHS.map { (length, icuLength) ->
                    val theirs = icu(moment, locale) { _, found -> DateFormat.getDateInstance(icuLength, found) }
                    formats.date(moment.date, DateStyle(length = length)) to theirs
                }
            }
        } shouldBe setOf("haw")
    }

    test("dates with a weekday are written as ICU does, except in Akan and Wolof, which CLDR abbreviates") {
        val style = DateStyle(fields = DateFields.YearMonthDayWeekday, length = DateLength.Long)
        Comparison.differing { formats, locale ->
            MOMENTS.map { moment ->
                val theirs = icu(moment, locale) { _, found -> DateFormat.getDateInstance(DateFormat.FULL, found) }
                formats.date(moment.date, style) to theirs
            }
        } shouldBe setOf("ak", "wo")
    }

    test("parts of a date are written as ICU does") {
        Comparison.differing { formats, locale ->
            MOMENTS.flatMap { moment ->
                SKELETONS.map { (style, skeleton) ->
                    val theirs = icu(moment, locale) { calendar, found ->
                        DateFormat.getPatternInstance(calendar, skeleton, found)
                    }
                    formats.date(moment.date, style) to theirs
                }
            }
        } shouldBe emptySet()
    }

    test("every year is written in every locale, one before the first with the minus sign of the locale in front") {
        val year = DateStyle(fields = DateFields.YearMonth, length = DateLength.Short)
        Cldr.database.locales.forEach { tag ->
            val formats = Cldr.formatsOf(tag)
            val number = formats.number(Decimal.of(YEAR.toLong()))
            val minus = formats.number(Decimal.of(-YEAR.toLong())).removeSuffix(number)
            STYLES.forEach { style ->
                EDGES.forEach { date ->
                    formats.date(date, style).isNotEmpty() shouldBe true
                    formats.dateTime(LocalDateTime(date, NOON)).isNotEmpty() shouldBe true
                }
            }
            val after = formats.date(LocalDate(year = YEAR, month = 1, day = 1), year)
            val before = formats.date(LocalDate(year = -YEAR, month = 1, day = 1), year)
            withClue(tag) { before.replaceFirst(oldValue = minus, newValue = "") shouldBe after }
        }
    }

    test("times are written as ICU does, except where its data for a locale is older") {
        Comparison.differing { formats, locale ->
            MOMENTS.flatMap { moment ->
                val short = icu(moment, locale) { _, found -> DateFormat.getTimeInstance(DateFormat.SHORT, found) }
                val medium = icu(moment, locale) { _, found -> DateFormat.getTimeInstance(DateFormat.MEDIUM, found) }
                listOf(
                    formats.time(moment.time) to short,
                    formats.time(moment.time, TimeStyle(TimePrecision.Second)) to medium,
                )
            }
        } shouldBe setOf("fa-AF", "ku-Latn-IQ", "nds", "nds-NL", "oc", "oc-ES", "so-DJ", "so-ET", "yo-BJ")
    }

    test("a list reads the same when its items are isolated") {
        Comparison.differing { formats, _ ->
            (LISTS + HEBREW).map { items ->
                val isolated = items.map { item -> "$START_OF_ISOLATE$item$END_OF_ISOLATE" }
                val written = formats.list(isolated)
                written.filterNot { character -> character in ISOLATES } to formats.list(items)
            }
        } shouldBe emptySet()
    }

    test("lists are written as ICU does") {
        Comparison.differing { formats, locale ->
            LISTS.flatMap { items ->
                val alternatives = IcuLists.getInstance(locale, IcuLists.Type.OR, IcuLists.Width.SHORT)
                val units = IcuLists.getInstance(locale, IcuLists.Type.UNITS, IcuLists.Width.NARROW)
                listOf(
                    formats.list(items) to IcuLists.getInstance(locale).format(items),
                    formats.list(items, ListStyle(ListKind.Or, FormatWidth.Short)) to alternatives.format(items),
                    formats.list(items, ListStyle(ListKind.Unit, FormatWidth.Narrow)) to units.format(items),
                )
            }
        } shouldBe emptySet()
    }

    test("relative times are written as ICU does") {
        val always = RelativeStyle(numeric = RelativeNumeric.Always)
        Comparison.differing { formats, locale ->
            val icu = RelativeDateTimeFormatter.getInstance(locale)
            UNITS.entries.flatMap { (unit, icuUnit) ->
                AMOUNTS.flatMap { amount ->
                    listOf(
                        formats.relative(amount, unit) to icu.format(amount.toDouble(), icuUnit),
                        formats.relative(amount, unit, always) to icu.formatNumeric(amount.toDouble(), icuUnit),
                    )
                }
            }
        } shouldBe emptySet()
    }

    test("the direction and the first day of the week are those of ICU") {
        Comparison.differing { formats, locale ->
            val region = ULocale.addLikelySubtags(locale).country
            val first = Calendar.getWeekDataForRegion(region).firstDayOfWeek
            val isRightToLeft = formats.direction.name == "RightToLeft"
            val mine = formats.firstDayOfWeek.ordinal + 1
            listOf(
                "$isRightToLeft" to "${locale.isRightToLeft}",
                "${mine % DAYS + 1}" to "$first",
            )
        } shouldBe emptySet()
    }
}) {
    private companion object {
        private const val DAYS: Int = 7
    }
}
