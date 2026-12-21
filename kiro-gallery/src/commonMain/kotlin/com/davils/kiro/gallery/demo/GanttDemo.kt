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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.data.gantt.Gantt
import com.davils.kiro.ui.data.gantt.GanttFeature
import com.davils.kiro.ui.data.gantt.GanttMarker
import kotlinx.datetime.LocalDate

private const val YEAR: Int = 2027
private const val PLATFORM: String = "Platform"
private const val APPS: String = "Apps"

private fun on(month: Int, day: Int): LocalDate = LocalDate(year = YEAR, month = month, day = day)

private val roadmap: List<GanttFeature> = listOf(
    GanttFeature(
        id = "auth",
        name = "Single sign-on",
        start = on(month = 1, day = 11),
        end = on(month = 2, day = 19),
        group = PLATFORM,
    ),
    GanttFeature(
        id = "audit",
        name = "Audit log",
        start = on(month = 2, day = 1),
        end = on(month = 3, day = 12),
        group = PLATFORM,
    ),
    GanttFeature(
        id = "search",
        name = "Search index",
        start = on(month = 3, day = 15),
        end = on(month = 5, day = 28),
        group = PLATFORM,
    ),
    GanttFeature(
        id = "mobile",
        name = "Mobile app",
        start = on(month = 2, day = 15),
        end = on(month = 6, day = 30),
        group = APPS,
    ),
    GanttFeature(
        id = "offline",
        name = "Offline mode",
        start = on(month = 4, day = 1),
        end = on(month = 5, day = 14),
        group = APPS,
    ),
)

private val milestones: List<GanttMarker> = listOf(
    GanttMarker(id = "beta", label = "Beta", date = on(month = 3, day = 31)),
    GanttMarker(id = "launch", label = "Launch", date = on(month = 6, day = 15)),
)

@Composable
internal fun GanttDemo() {
    var features by remember { mutableStateOf(roadmap) }
    Gantt(
        features = features,
        onChange = { changed ->
            features = features.map { feature -> changed.takeIf { changed.id == feature.id } ?: feature }
        },
        markers = milestones,
        today = on(month = 2, day = 22),
    )
}
