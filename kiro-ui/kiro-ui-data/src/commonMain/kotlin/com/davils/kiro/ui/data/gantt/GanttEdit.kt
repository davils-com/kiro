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

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

internal object GanttEdit {
    fun moved(feature: GanttFeature, days: Int): GanttFeature = feature.copy(
        start = feature.start.plus(days, DateTimeUnit.DAY),
        end = feature.end.plus(days, DateTimeUnit.DAY),
    )

    fun resized(feature: GanttFeature, days: Int): GanttFeature {
        val end = feature.end.plus(days, DateTimeUnit.DAY)
        return feature.copy(end = maxOf(a = end, b = feature.start))
    }

    fun dragged(feature: GanttFeature, timeline: GanttTimeline, handle: GanttHandle, amount: Float): GanttFeature {
        val start = shifted(timeline = timeline, date = feature.start, amount = amount)
        val end = shifted(timeline = timeline, date = feature.end, amount = amount)
        return when (handle) {
            GanttHandle.Body -> moved(feature = feature, days = feature.start.daysUntil(start))
            GanttHandle.Start -> feature.copy(start = minOf(a = start, b = feature.end))
            GanttHandle.End -> feature.copy(end = maxOf(a = end, b = feature.start))
        }
    }

    private fun shifted(timeline: GanttTimeline, date: LocalDate, amount: Float): LocalDate =
        timeline.dateAt(x = timeline.xOf(date) + timeline.dayWidth(date) / 2 + amount)
}
