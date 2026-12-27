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

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo

@Composable
internal fun rememberColumns(timeline: GanttTimeline, scroll: ScrollState): State<IntRange> {
    val density = LocalDensity.current.density
    val window = LocalWindowInfo.current.containerSize.width
    return remember(timeline, scroll, density, window) {
        derivedStateOf {
            val viewport = scroll.viewportSize.takeIf { size -> size > 0 } ?: window
            timeline.columnsBetween(
                first = (scroll.value - viewport) / density,
                last = (scroll.value + 2f * viewport) / density,
            )
        }
    }
}
