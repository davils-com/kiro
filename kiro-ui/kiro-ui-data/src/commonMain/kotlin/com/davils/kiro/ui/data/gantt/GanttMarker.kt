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

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalDate

/**
 * A marker of a [Gantt] chart: a day worth a line across the chart, such as a release or a deadline.
 *
 * @property id the identifier of the marker, unique in the chart.
 * @property label the label of the marker, shown at the top of its line.
 * @property date the day of the marker.
 * @since 1.0.0
 */
@Immutable
public class GanttMarker(public val id: String, public val label: String, public val date: LocalDate) {
    /**
     * Returns a copy of this [GanttMarker] with the given values replaced and every other value kept.
     *
     * @param id the new value of [id].
     * @param label the new value of [label].
     * @param date the new value of [date].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(id: String = this.id, label: String = this.label, date: LocalDate = this.date): GanttMarker =
        GanttMarker(id = id, label = label, date = date)

    override fun equals(other: Any?): Boolean = other is GanttMarker && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "GanttMarker(id=$id, label=$label, date=$date)"

    private fun values(): List<Any> = listOf(id, label, date)
}
