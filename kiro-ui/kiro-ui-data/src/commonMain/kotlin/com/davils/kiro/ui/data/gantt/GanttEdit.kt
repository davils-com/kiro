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

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

internal object GanttEdit {
    fun moved(feature: GanttFeature, days: Int): GanttFeature {
        val start = GanttDays.shifted(date = feature.start, days = days)
        val end = GanttDays.shifted(date = feature.end, days = days)
        if (start == null || end == null) return feature
        return feature.copy(start = start, end = end)
    }

    fun resized(feature: GanttFeature, days: Int): GanttFeature {
        val end = GanttDays.shifted(date = feature.end, days = days) ?: feature.end
        return feature.copy(end = maxOf(a = end, b = feature.start))
    }

    fun dragged(feature: GanttFeature, timeline: GanttTimeline, handle: GanttHandle, amount: Float): GanttFeature {
        val from = timeline.nearest(feature.start)
        val start = shifted(timeline = timeline, date = from, amount = amount)
        val end = shifted(timeline = timeline, date = feature.end, amount = amount)
        return when (handle) {
            GanttHandle.Body -> moved(feature = feature, days = from.daysUntil(start))
            GanttHandle.Start -> feature.copy(start = minOf(a = start, b = feature.end))
            GanttHandle.End -> feature.copy(end = maxOf(a = end, b = feature.start))
        }
    }

    private fun shifted(timeline: GanttTimeline, date: LocalDate, amount: Float): LocalDate =
        timeline.dateAt(x = timeline.xOf(date) + timeline.dayWidth(date) / 2 + amount)
}
