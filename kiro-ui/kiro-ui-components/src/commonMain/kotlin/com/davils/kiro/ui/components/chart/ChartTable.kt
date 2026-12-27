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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.chart.scale.ChartFormat
import com.davils.kiro.ui.components.chart.scale.chartNumbers
import com.davils.kiro.ui.components.table.Table
import com.davils.kiro.ui.components.table.TableStyle
import com.davils.kiro.ui.components.table.tableStyle
import com.davils.kiro.ui.components.text.Text

/**
 * Shows the values of a chart as a table, for a person who cannot see the chart or wants the exact numbers.
 *
 * @param config the series of the chart.
 * @param data the points of the chart.
 * @param label the header of the column with the labels of the points, such as `Month`.
 * @param modifier the modifier of the table.
 * @param style the style of the table.
 * @since 1.0.0
 */
@Composable
public fun ChartTable(
    config: ChartConfig,
    data: List<ChartPoint>,
    label: String,
    modifier: Modifier = Modifier,
    style: TableStyle = tableStyle(),
) {
    val numbers = chartNumbers()
    Table(modifier = modifier, style = style) {
        header {
            cell { Text(label) }
            config.series.forEach { series -> cell(alignment = Alignment.End) { Text(series.label) } }
        }
        data.forEach { point ->
            row {
                cell(header = label) { Text(point.label) }
                config.series.forEach { series ->
                    cell(alignment = Alignment.End, header = series.label) {
                        Text(ChartFormat.reading(value = point.readingOf(series.key), format = numbers))
                    }
                }
            }
        }
    }
}
