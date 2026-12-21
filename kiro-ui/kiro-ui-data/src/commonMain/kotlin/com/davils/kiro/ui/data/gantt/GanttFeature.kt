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
 * A feature of a [Gantt] chart: a piece of work with the days it starts and ends on, shown as a bar.
 *
 * @property id the identifier of the feature, unique in the chart.
 * @property name the name of the feature, shown beside its bar and spoken for it.
 * @property start the first day of the feature.
 * @property end the last day of the feature, which is never before [start].
 * @property group the group the feature belongs to, shown above the first feature of the group; empty for none.
 * @throws IllegalArgumentException when [end] is before [start].
 * @since 1.0.0
 */
@Immutable
public class GanttFeature(
    public val id: String,
    public val name: String,
    public val start: LocalDate,
    public val end: LocalDate,
    public val group: String = "",
) {
    init {
        require(start <= end) { "The feature $id ends on $end, before it starts on $start." }
    }

    /**
     * Returns a copy of this [GanttFeature] with the given values replaced and every other value kept.
     *
     * @param id the new value of [id].
     * @param name the new value of [name].
     * @param start the new value of [start].
     * @param end the new value of [end].
     * @param group the new value of [group].
     * @return the copy.
     * @throws IllegalArgumentException when [end] is before [start].
     * @since 1.0.0
     */
    public fun copy(
        id: String = this.id,
        name: String = this.name,
        start: LocalDate = this.start,
        end: LocalDate = this.end,
        group: String = this.group,
    ): GanttFeature = GanttFeature(id = id, name = name, start = start, end = end, group = group)

    override fun equals(other: Any?): Boolean = other is GanttFeature && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "GanttFeature(id=$id, name=$name, start=$start, end=$end, group=$group)"

    private fun values(): List<Any> = listOf(id, name, start, end, group)
}
