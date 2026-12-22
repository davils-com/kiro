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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.chart.ChartConfig
import com.davils.kiro.ui.components.chart.ChartContainer
import com.davils.kiro.ui.components.chart.ChartKey
import com.davils.kiro.ui.components.chart.ChartPoint
import com.davils.kiro.ui.components.chart.ChartSeries
import com.davils.kiro.ui.components.chart.PieChart

private val visitors = ChartKey("visitors")

private val config = ChartConfig(
    listOf(
        ChartSeries(key = ChartKey("chrome"), label = "Chrome"),
        ChartSeries(key = ChartKey("safari"), label = "Safari"),
        ChartSeries(key = ChartKey("firefox"), label = "Firefox"),
        ChartSeries(key = ChartKey("edge"), label = "Edge"),
        ChartSeries(key = visitors, label = "Visitors"),
    ),
)

private val browsers: List<ChartPoint> = listOf(
    ChartPoint(label = "Chrome", values = mapOf(visitors to 275.0), key = ChartKey("chrome")),
    ChartPoint(label = "Safari", values = mapOf(visitors to 200.0), key = ChartKey("safari")),
    ChartPoint(label = "Firefox", values = mapOf(visitors to 187.0), key = ChartKey("firefox")),
    ChartPoint(label = "Edge", values = mapOf(visitors to 173.0), key = ChartKey("edge")),
)

@Composable
internal fun ChartPieDemo() {
    ChartContainer(
        config = config,
        modifier = Modifier.width(360.dp),
        aspectRatio = 1f,
        description = "Chrome has the most visitors with 275, ahead of Safari, Firefox and Edge.",
    ) {
        PieChart(data = browsers, key = visitors, innerRadius = 56.dp, paddingAngle = 2f) {
            tooltip()
            legend()
        }
    }
}
