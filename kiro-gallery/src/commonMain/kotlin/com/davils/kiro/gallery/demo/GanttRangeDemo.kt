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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.segmentgroup.SegmentGroup
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.data.gantt.Gantt
import com.davils.kiro.ui.data.gantt.GanttFeature
import com.davils.kiro.ui.data.gantt.GanttRange
import kotlinx.datetime.LocalDate

private const val ZOOM_STEP: Float = 1.25f
private const val LEAST_ZOOM: Float = 0.5f
private const val MOST_ZOOM: Float = 2.5f

private fun on(month: Int, day: Int): LocalDate = LocalDate(year = 2027, month = month, day = day)

private val sprint: List<GanttFeature> = listOf(
    GanttFeature(
        id = "spec",
        name = "Write the spec",
        start = on(month = 3, day = 1),
        end = on(month = 3, day = 5),
    ),
    GanttFeature(
        id = "api",
        name = "Build the API",
        start = on(month = 3, day = 8),
        end = on(month = 3, day = 19),
    ),
    GanttFeature(
        id = "ui",
        name = "Build the screens",
        start = on(month = 3, day = 15),
        end = on(month = 3, day = 26),
    ),
    GanttFeature(
        id = "qa",
        name = "Test and fix",
        start = on(month = 3, day = 24),
        end = on(month = 4, day = 2),
    ),
)

@Composable
internal fun GanttRangeDemo() {
    var features by remember { mutableStateOf(sprint) }
    var range by remember { mutableStateOf(GanttRange.Daily) }
    var zoom by remember { mutableFloatStateOf(1f) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            SegmentGroup(selected = range, onSelectedChange = { chosen -> range = chosen }) {
                segment(value = GanttRange.Daily) { Text("Days") }
                segment(value = GanttRange.Monthly) { Text("Months") }
                segment(value = GanttRange.Quarterly) { Text("Quarters") }
            }
            Button(
                onClick = { zoom = (zoom / ZOOM_STEP).coerceAtLeast(LEAST_ZOOM) },
                variant = ButtonVariant.Outline,
            ) { Text("Zoom out") }
            Button(
                onClick = { zoom = (zoom * ZOOM_STEP).coerceAtMost(MOST_ZOOM) },
                variant = ButtonVariant.Outline,
            ) { Text("Zoom in") }
        }
        Gantt(
            features = features,
            onChange = { changed ->
                features = features.map { feature -> changed.takeIf { changed.id == feature.id } ?: feature }
            },
            range = range,
            zoom = zoom,
            today = on(month = 3, day = 17),
        )
    }
}
