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

import com.davils.kiro.translation.core.format.DateLength
import com.davils.kiro.translation.core.format.DateStyle
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.format.HourCycle
import com.davils.kiro.translation.core.format.TimePrecision
import com.davils.kiro.translation.core.format.TimeStyle
import kotlinx.datetime.LocalDateTime
import kotlin.math.absoluteValue

private const val SAMPLE_YEAR: Int = 3333
private const val SAMPLE_MONTH: Int = 11
private const val SAMPLE_DAY: Int = 22
private const val SAMPLE_HOUR: Int = 17
private const val SAMPLE_MINUTE: Int = 58
private const val YEAR_WIDTH: Int = 4
private const val PART_WIDTH: Int = 2

private val sample: LocalDateTime = LocalDateTime(
    year = SAMPLE_YEAR,
    month = SAMPLE_MONTH,
    day = SAMPLE_DAY,
    hour = SAMPLE_HOUR,
    minute = SAMPLE_MINUTE,
)

private val segmentsByNumber: Map<String, DateSegment> = mapOf(
    "$SAMPLE_YEAR" to DateSegment.Year,
    "${SAMPLE_YEAR % 100}" to DateSegment.Year,
    "$SAMPLE_MONTH" to DateSegment.Month,
    "$SAMPLE_DAY" to DateSegment.Day,
    "$SAMPLE_HOUR" to DateSegment.Hour,
    "$SAMPLE_MINUTE" to DateSegment.Minute,
)

private val segmentsByGranularity: Map<DateGranularity, List<DateSegment>> = mapOf(
    DateGranularity.Day to listOf(DateSegment.Year, DateSegment.Month, DateSegment.Day),
    DateGranularity.Hour to listOf(DateSegment.Year, DateSegment.Month, DateSegment.Day, DateSegment.Hour),
    DateGranularity.Minute to DateSegment.entries.sortedBy(::isoOrderOf),
)

private val precisions: Map<DateGranularity, TimePrecision> = mapOf(
    DateGranularity.Hour to TimePrecision.Hour,
    DateGranularity.Minute to TimePrecision.Minute,
)

private val isoSeparators: Map<DateSegment, String> = mapOf(
    DateSegment.Month to "-",
    DateSegment.Day to "-",
    DateSegment.Hour to " ",
    DateSegment.Minute to ":",
)

private const val HYPHEN: Char = '-'

private val joiningSigns: Set<Char> = setOf('.', ',', '/', ':', '\u00A0', '\u202F', '\u060C')

private val commonSeparators: Set<Char> = setOf('.', ',', '/', ':', HYPHEN, ' ', '\u060C')

private fun isoOrderOf(segment: DateSegment): Int = when (segment) {
    DateSegment.Year -> 0
    DateSegment.Month -> 1
    DateSegment.Day -> 2
    DateSegment.Hour -> YEAR_WIDTH - 1
    DateSegment.Minute -> YEAR_WIDTH
}

internal class DateLayout(val pieces: List<DatePiece>, private val zero: Char) {
    val segments: List<DateSegment> = pieces.mapNotNull { piece -> (piece as? DatePiece.Field)?.segment }

    val runs: List<List<DatePiece>> = pieces.fold(emptyList()) { runs, piece ->
        val last = runs.lastOrNull().orEmpty()
        val joined = last.takeIf { piece.isJoining || last.lastOrNull()?.isJoining == true }
        joined?.let { run -> runs.dropLast(1).plusElement(run + piece) } ?: runs.plusElement(listOf(piece))
    }

    val separators: Set<Char>
        get() {
            val written = pieces.flatMap { piece -> (piece as? DatePiece.Literal)?.text.orEmpty().toList() }
            return commonSeparators + written.filterNot(Char::isLetterOrDigit)
        }

    fun digits(segment: DateSegment, value: Int): String {
        val width = YEAR_WIDTH.takeIf { segment == DateSegment.Year } ?: PART_WIDTH
        val plain = "${value.absoluteValue}".padStart(length = width, padChar = '0')
        val sign = "$HYPHEN".takeIf { value < 0 }.orEmpty()
        return plain.map { digit -> zero + (digit - '0') }.joinToString(separator = "", prefix = sign)
    }

    override fun equals(other: Any?): Boolean = other is DateLayout && pieces == other.pieces && zero == other.zero

    override fun hashCode(): Int = pieces.hashCode() + zero.hashCode()

    override fun toString(): String = "DateLayout(segments=$segments)"

    companion object {
        fun of(formats: Formats, granularity: DateGranularity): DateLayout {
            val wanted = segmentsByGranularity.getValue(granularity)
            return parse(text = sampleOf(formats = formats, granularity = granularity), wanted = wanted)
        }

        fun parse(text: String, wanted: List<DateSegment>): DateLayout {
            val pieces = piecesOf(text).filterNot { piece -> piece is DatePiece.Field && piece.segment !in wanted }
            val found = pieces.mapNotNull { piece -> (piece as? DatePiece.Field)?.segment }
            val isUsable = found.size == wanted.size && found.toSet() == wanted.toSet()
            val zero = text.firstOrNull { sign -> sign.digitToIntOrNull() != null }
            if (!isUsable || zero == null) return DateLayout(pieces = isoPieces(wanted), zero = '0')
            return DateLayout(pieces = trimmed(pieces), zero = zero - zero.digitToInt())
        }

        private fun sampleOf(formats: Formats, granularity: DateGranularity): String {
            val date = DateStyle(length = DateLength.Short)
            val precision = precisions[granularity] ?: return formats.date(date = sample.date, style = date)
            val time = TimeStyle(precision = precision, hours = HourCycle.TwentyFourHours)
            return formats.dateTime(dateTime = sample, dateStyle = date, timeStyle = time)
        }

        private fun piecesOf(text: String): List<DatePiece> {
            val runs = mutableListOf<String>()
            text.forEach { sign ->
                val last = runs.lastOrNull()
                val isJoined = last != null && isDigit(last.last()) == isDigit(sign)
                if (isJoined) runs[runs.lastIndex] = last + sign
                if (!isJoined) runs += sign.toString()
            }
            val isEuropean = text.any { sign -> sign in '0'..'9' }
            val pieces = runs.map { run -> pieceOf(run = run, isEuropean = isEuropean) }
            return pieces.filterNot { piece -> piece is DatePiece.Literal && piece.text.isEmpty() }
        }

        private fun pieceOf(run: String, isEuropean: Boolean): DatePiece {
            val number = run.mapNotNull { sign -> sign.digitToIntOrNull() }
            val segment = segmentsByNumber[number.joinToString(separator = "")]?.takeIf { number.size == run.length }
            return segment?.let(DatePiece::Field) ?: literalOf(run = run, isEuropean = isEuropean)
        }

        private fun literalOf(run: String, isEuropean: Boolean): DatePiece {
            val sign = run.singleOrNull()
            return DatePiece.Literal(
                text = run.filterNot { shown -> shown.category == CharCategory.FORMAT },
                isJoining = sign in joiningSigns || (isEuropean && sign == HYPHEN),
            )
        }

        private fun isDigit(sign: Char): Boolean = sign.digitToIntOrNull() != null

        private fun trimmed(pieces: List<DatePiece>): List<DatePiece> {
            val inner = pieces.dropWhile(::isBlank)
            return inner.dropLastWhile(::isBlank)
        }

        private fun isBlank(piece: DatePiece): Boolean = piece is DatePiece.Literal && piece.text.isBlank()

        private fun isoPieces(wanted: List<DateSegment>): List<DatePiece> {
            val ordered = wanted.sortedBy(::isoOrderOf)
            return ordered.flatMap { segment ->
                val separator = isoSeparators[segment]?.let { sign -> literalOf(run = sign, isEuropean = true) }
                listOfNotNull(separator, DatePiece.Field(segment))
            }
        }
    }
}
