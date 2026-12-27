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

import com.davils.kiro.ui.components.fixture.formatsOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val SLASH: String = "/"
private const val DOT: String = "."
private const val ARABIC: String = "\u0662\u0662\u200F/\u0661\u0661\u200F/\u0663\u0663\u0663\u0663"

private val date: List<DateSegment> = listOf(DateSegment.Year, DateSegment.Month, DateSegment.Day)

private fun literalsOf(layout: DateLayout): List<String> =
    layout.pieces.mapNotNull { piece -> (piece as? DatePiece.Literal)?.text }

class DateLayoutTest : FunSpec({
    test("reads the order of the parts and what stands between them from a written date") {
        val british = DateLayout.parse(text = "22/11/3333", wanted = date)
        val american = DateLayout.parse(text = "11/22/33", wanted = date)
        val german = DateLayout.parse(text = "22.11.3333", wanted = date)

        british.segments shouldContainExactly listOf(DateSegment.Day, DateSegment.Month, DateSegment.Year)
        literalsOf(british) shouldContainExactly listOf(SLASH, SLASH)
        american.segments shouldContainExactly listOf(DateSegment.Month, DateSegment.Day, DateSegment.Year)
        literalsOf(german) shouldContainExactly listOf(DOT, DOT)
    }

    test("reads the hour and the minute behind the date") {
        val layout = DateLayout.parse(text = "22.11.3333, 17:58", wanted = DateSegment.entries)

        layout.segments shouldContainExactly listOf(
            DateSegment.Day,
            DateSegment.Month,
            DateSegment.Year,
            DateSegment.Hour,
            DateSegment.Minute,
        )
        literalsOf(layout) shouldContainExactly listOf(DOT, DOT, ", ", ":")
    }

    test("keeps the digits of the language and leaves out marks that are not shown") {
        val layout = DateLayout.parse(text = ARABIC, wanted = date)

        layout.segments shouldContainExactly listOf(DateSegment.Day, DateSegment.Month, DateSegment.Year)
        literalsOf(layout) shouldContainExactly listOf(SLASH, SLASH)
        layout.digits(segment = DateSegment.Day, value = 5) shouldBe "\u0660\u0665"
    }

    test("writes a number with the width of its part") {
        val layout = DateLayout.parse(text = "3333-11-22", wanted = date)

        layout.digits(segment = DateSegment.Day, value = 5) shouldBe "05"
        layout.digits(segment = DateSegment.Year, value = 26) shouldBe "0026"
        layout.digits(segment = DateSegment.Year, value = 2026) shouldBe "2026"
        layout.digits(segment = DateSegment.Year, value = -5) shouldBe "-0005"
    }

    test("falls back to year, month and day when the written date can not be read") {
        val layout = DateLayout.parse(text = "22 November", wanted = DateSegment.entries)

        layout.segments shouldContainExactly listOf(
            DateSegment.Year,
            DateSegment.Month,
            DateSegment.Day,
            DateSegment.Hour,
            DateSegment.Minute,
        )
        literalsOf(layout) shouldContainExactly listOf("-", "-", " ", ":")
    }

    test("follows the formats of a language for every granularity") {
        val formats = formatsOf("en")

        DateLayout.of(formats = formats, granularity = DateGranularity.Day).segments shouldContainExactly date
        DateLayout.of(formats = formats, granularity = DateGranularity.Hour).segments.last() shouldBe DateSegment.Hour
        DateLayout.of(formats = formats, granularity = DateGranularity.Minute).segments.toSet() shouldBe
            DateSegment.entries.toSet()
    }
})
