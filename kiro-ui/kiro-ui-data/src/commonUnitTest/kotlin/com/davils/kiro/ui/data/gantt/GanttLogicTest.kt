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

package com.davils.kiro.ui.data.gantt

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate

private const val YEAR: Int = 2027
private const val MONTH_UNIT: Float = 100f
private const val DAY_UNIT: Float = 10f
private const val MONTHS: Int = 5
private const val QUARTERS: Int = 3
private const val FEBRUARY: Int = 28
private const val MID_FEBRUARY: Float = 150f
private const val TENTH: Float = 90f
private const val TOLERANCE: Float = 0.001f
private const val MOST: Int = 5_000

private val farDays: List<LocalDate> = listOf(
    LocalDate(year = 9999, month = 12, day = 31),
    LocalDate(year = 20_240, month = 6, day = 30),
    LocalDate(year = 1, month = 1, day = 1),
)

private fun feb(day: Int): LocalDate = LocalDate(year = YEAR, month = 2, day = day)

private val feature: GanttFeature = GanttFeature(id = "f", name = "Feature", start = feb(day = 10), end = feb(day = 12))

private fun drag(timeline: GanttTimeline, handle: GanttHandle, amount: Float): GanttFeature =
    GanttEdit.dragged(feature = feature, timeline = timeline, handle = handle, amount = amount)

class GanttLogicTest : FunSpec({
    context("the time line") {
        test("spans the months of the dates and one month before and after them") {
            val dates = listOf(feb(day = 10), LocalDate(year = YEAR, month = 4, day = 5))
            val timeline = GanttTimeline.of(range = GanttRange.Monthly, dates = dates, unit = MONTH_UNIT)

            timeline.count shouldBe MONTHS
            timeline.width shouldBe MONTHS * MONTH_UNIT
            timeline.slots.first() shouldBe LocalDate(year = YEAR, month = 1, day = 1)
            timeline.xOf(feb(day = 1)) shouldBe MONTH_UNIT
            timeline.xOf(feb(day = 15)) shouldBe MID_FEBRUARY
            timeline.dayWidth(feb(day = 1)) shouldBe (MONTH_UNIT / FEBRUARY plusOrMinus TOLERANCE)
            timeline.dateAt(x = MID_FEBRUARY) shouldBe feb(day = 15)
            timeline.dateAt(x = -5f) shouldBe LocalDate(year = YEAR, month = 1, day = 1)
            timeline.dateAt(x = 9999f) shouldBe LocalDate(year = YEAR, month = 5, day = 31)
        }

        test("spans whole months of days, and whole quarters with one quarter before and after") {
            val days = GanttTimeline.of(range = GanttRange.Daily, dates = listOf(feb(day = 10)), unit = DAY_UNIT)
            val may = LocalDate(year = YEAR, month = 5, day = 20)
            val quarters = GanttTimeline.of(range = GanttRange.Quarterly, dates = listOf(may), unit = MONTH_UNIT)

            days.count shouldBe FEBRUARY
            days.xOf(feb(day = 10)) shouldBe TENTH
            quarters.count shouldBe QUARTERS
            quarters.slots shouldBe listOf(
                LocalDate(year = YEAR, month = 1, day = 1),
                LocalDate(year = YEAR, month = 4, day = 1),
                LocalDate(year = YEAR, month = 7, day = 1),
            )
            quarters.xOf(LocalDate(year = YEAR, month = 4, day = 1)) shouldBe MONTH_UNIT
        }

        GanttRange.entries.forEach { range ->
            farDays.forEach { far ->
                test("has a limited number of columns for the range $range and the day $far") {
                    val dates = listOf(feb(day = 10), feb(day = 12), far)
                    val timeline = GanttTimeline.of(range = range, dates = dates, unit = DAY_UNIT)

                    timeline.count shouldBeLessThanOrEqual MOST
                    val middle = timeline.xOf(feb(day = 12)) + timeline.dayWidth(feb(day = 12)) / 2
                    timeline.dateAt(x = middle) shouldBe feb(day = 12)
                    timeline.xOf(far).coerceIn(minimumValue = 0f, maximumValue = timeline.width) shouldBe
                        timeline.xOf(far)
                }
            }
        }

        test("is empty without dates") {
            val timeline = GanttTimeline.of(range = GanttRange.Monthly, dates = emptyList(), unit = MONTH_UNIT)

            timeline.count shouldBe 0
            timeline.dateAt(x = 0f) shouldBe LocalDate.fromEpochDays(0)
        }
    }

    context("the edits") {
        val timeline = GanttTimeline.of(range = GanttRange.Daily, dates = listOf(feb(day = 10)), unit = DAY_UNIT)

        test("move a feature by whole days and end it no earlier than it starts") {
            GanttEdit.moved(feature = feature, days = 3) shouldBe
                feature.copy(start = feb(day = 13), end = feb(day = 15))
            GanttEdit.resized(feature = feature, days = 1) shouldBe feature.copy(end = feb(day = 13))
            GanttEdit.resized(feature = feature, days = -10) shouldBe feature.copy(end = feb(day = 10))
        }

        test("round a drag to the nearest day and keep the first day before the last") {
            drag(timeline = timeline, handle = GanttHandle.Body, amount = 24f) shouldBe
                feature.copy(start = feb(day = 12), end = feb(day = 14))
            drag(timeline = timeline, handle = GanttHandle.Start, amount = -30f) shouldBe
                feature.copy(start = feb(day = 7))
            drag(timeline = timeline, handle = GanttHandle.Start, amount = 100f) shouldBe
                feature.copy(start = feb(day = 12))
            drag(timeline = timeline, handle = GanttHandle.End, amount = 10f) shouldBe
                feature.copy(end = feb(day = 13))
            drag(timeline = timeline, handle = GanttHandle.End, amount = -100f) shouldBe
                feature.copy(end = feb(day = 10))
        }
    }

    context("the lines") {
        test("start a group above the first feature of each group") {
            val features = listOf(
                feature.copy(id = "a", group = "X"),
                feature.copy(id = "b", group = "X"),
                feature.copy(id = "c"),
                feature.copy(id = "d", group = "Y"),
            )

            GanttLine.of(features).map(GanttLine::key) shouldBe
                listOf("group:X", "feature:a", "feature:b", "feature:c", "group:Y", "feature:d")
        }
    }

    context("a feature") {
        test("never ends before it starts") {
            shouldThrow<IllegalArgumentException> { feature.copy(end = feb(day = 1)) }
        }
    }
})
