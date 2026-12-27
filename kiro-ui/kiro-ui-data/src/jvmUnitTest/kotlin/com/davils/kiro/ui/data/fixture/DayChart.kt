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

package com.davils.kiro.ui.data.fixture

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.data.gantt.Gantt
import com.davils.kiro.ui.data.gantt.GanttFeature
import com.davils.kiro.ui.data.gantt.GanttRange

private const val WIDE: Int = 1200

@Composable
internal fun DayChart(shown: GanttShown, onChange: (GanttFeature) -> Unit) {
    Themed {
        CompositionLocalProvider(LocalDensity provides Density(density = shown.density)) {
            Gantt(
                features = shown.features,
                onChange = onChange,
                modifier = Modifier.width(WIDE.dp),
                range = GanttRange.Daily,
                markers = shown.markers,
                today = shown.today,
            )
        }
    }
}
