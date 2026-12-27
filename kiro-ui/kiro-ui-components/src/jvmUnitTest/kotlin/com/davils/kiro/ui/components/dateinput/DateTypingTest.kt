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

package com.davils.kiro.ui.components.dateinput

import com.davils.kiro.ui.components.fixture.Cldr
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime
import kotlinx.datetime.number
import kotlinx.datetime.plus

private const val YEAR: Int = 2026
private const val LEAP_YEAR: Int = 2028
private const val WIDTH: Int = 2

private val midnight: LocalTime = LocalTime(hour = 0, minute = 0)

private val origin: LocalDateTime = LocalDateTime(year = YEAR, month = 12, day = 20, hour = 0, minute = 0)

private val days: List<LocalDate> = daysOf(YEAR)

private val bothYears: List<LocalDate> = listOf(YEAR, LEAP_YEAR).flatMap(::daysOf)

private val corners: List<LocalDate> = bothYears.filter { date ->
    val next = date + DatePeriod(days = 1)
    date.day == 1 || next.day == 1 || date.day == date.month.number
}

private val orders: Map<String, List<DateSegment>> = mapOf(
    "." to listOf(DateSegment.Day, DateSegment.Month, DateSegment.Year),
    "/" to listOf(DateSegment.Month, DateSegment.Day, DateSegment.Year),
    "-" to listOf(DateSegment.Year, DateSegment.Month, DateSegment.Day),
)

private fun daysOf(year: Int): List<LocalDate> {
    val first = LocalDate(year = year, month = 1, day = 1)
    val following = generateSequence(first) { date -> date + DatePeriod(days = 1) }
    return following.takeWhile { date -> date.year == year }.toList()
}

private fun DateLayout.write(piece: DatePiece, date: LocalDate): String = when (piece) {
    is DatePiece.Literal -> piece.text
    is DatePiece.Field -> digits(segment = piece.segment, value = date.partOf(piece.segment))
}

private fun LocalDate.partOf(segment: DateSegment): Int = when (segment) {
    DateSegment.Day -> day
    DateSegment.Month -> month.number
    DateSegment.Year -> year
    DateSegment.Hour, DateSegment.Minute -> 0
}

private fun LocalDate.written(segments: List<DateSegment>, separator: String, isPadded: Boolean): String {
    val width = WIDTH.takeIf { isPadded } ?: 1
    return segments.joinToString(separator) { segment ->
        "${partOf(segment)}".padStart(length = width, padChar = '0')
    }
}

private fun typed(text: String, over: LocalDate?, segments: List<DateSegment>): LocalDate? {
    val harness = DateEntryHarness(origin = origin, segments = segments)
    harness.entry.bind(value = over?.atTime(midnight), frame = harness.frame)
    harness.write(text)
    return harness.entry.value?.date
}

class DateTypingTest : FunSpec({
    test("takes every date typed over every other date of a year, in every order") {
        val wrong = orders.values.flatMap { segments ->
            days.flatMap { old ->
                val missed = days.filter { date ->
                    val text = date.written(segments = segments, separator = "", isPadded = true)
                    typed(text = text, over = old, segments = segments) != date
                }
                missed.map { date -> "$date over $old: $segments" }
            }
        }

        wrong.shouldBeEmpty()
    }

    test("takes every date of a year typed with separators, with and without leading zeros") {
        val wrong = orders.flatMap { (separator, segments) ->
            listOf(true, false).flatMap { isPadded ->
                val missed = days.filter { date ->
                    val text = date.written(segments = segments, separator = separator, isPadded = isPadded)
                    typed(text = text, over = null, segments = segments) != date
                }
                missed.map { date -> date.written(segments = segments, separator = separator, isPadded = isPadded) }
            }
        }

        wrong.shouldBeEmpty()
    }

    test("takes a date as the locale writes it, in every locale") {
        val wrong = Cldr.tags.flatMap { tag ->
            val layout = DateLayout.of(formats = Cldr.formatsOf(tag), granularity = DateGranularity.Day)
            val missed = corners.filter { date ->
                val pieces = layout.pieces.map { piece -> layout.write(piece = piece, date = date) }
                typed(text = pieces.joinToString(""), over = corners.first(), segments = layout.segments) != date
            }
            missed.map { date -> "$tag: $date" }
        }

        wrong.shouldBeEmpty()
    }

    test("never takes another date for one that does not exist") {
        val texts = listOf("31022026", "31042026", "29022026", "35012026", "13132026", "00122026", "31002026")
        val taken = texts.mapNotNull { text ->
            typed(text = text, over = null, segments = orders.getValue("."))?.let { date -> "$text is $date" }
        }

        taken.shouldBeEmpty()
    }
})
