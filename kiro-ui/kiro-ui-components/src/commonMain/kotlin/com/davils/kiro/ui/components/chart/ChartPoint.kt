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

package com.davils.kiro.ui.components.chart

import androidx.compose.runtime.Immutable

private const val LARGEST: Double = 1e300

/**
 * One category of a chart, such as a month, with the value of each series in it.
 *
 * A [PieChart] and a [RadialBarChart] with a single series draw a slice or ring for each point and look its name, color
 * and icon up in the [ChartSeries] with the [key] of the point. A series without a color takes the one of its place in
 * the [ChartConfig], so a category keeps its color in every chart of the configuration, whatever the order of the data.
 *
 * @property label the label of the category.
 * @property values the value of each series, by its key; a missing key counts as zero. A value that is not finite, such
 * as the mean of a time without measurements, is unknown: a line and an area have a gap there, a bar, a slice, a ring
 * and the corner of a radar are left out, a table and a tooltip show a dash, and the other values keep their scale.
 * @property key the key of the category, by default its label. Set it when the label is shown to people and can change,
 * such as with the language.
 * @since 1.0.0
 */
@Immutable
public class ChartPoint(
    public val label: String,
    public val values: Map<ChartKey, Double>,
    public val key: ChartKey = ChartKey(label),
) {
    /**
     * Returns a copy of this [ChartPoint] with the given values replaced and every other value kept.
     *
     * @param label the new value of [label].
     * @param values the new value of [values].
     * @param key the new value of [key], which stays when only the label changes.
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        label: String = this.label,
        values: Map<ChartKey, Double> = this.values,
        key: ChartKey = this.key,
    ): ChartPoint = ChartPoint(
        label = label,
        values = values,
        key = key,
    )

    override fun equals(other: Any?): Boolean = other is ChartPoint && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ChartPoint(" +
        "label=$label, " +
        "values=$values, " +
        "key=${key.value})"

    private fun values(): List<Any?> = listOf(
        label,
        values,
        key,
    )
}

internal fun ChartPoint.readingOf(key: ChartKey): Double? {
    val value = values[key] ?: return 0.0
    return value.takeIf { reading -> reading.isFinite() }
}

internal fun ChartPoint.valueOf(key: ChartKey): Double =
    (readingOf(key) ?: 0.0).coerceIn(minimumValue = -LARGEST, maximumValue = LARGEST)
