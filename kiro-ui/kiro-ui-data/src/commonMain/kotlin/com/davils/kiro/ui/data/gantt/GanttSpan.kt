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

internal class GanttSpan(val x: Float, val width: Float) {
    companion object {
        fun of(feature: GanttFeature, timeline: GanttTimeline, least: Float): GanttSpan {
            val start = timeline.xOf(feature.start)
            val width = maxOf(a = timeline.endOf(feature.end) - start, b = least)
            val edge = (timeline.width - width).coerceAtLeast(minimumValue = 0f)
            val isBeyond = feature.start > timeline.nearest(feature.start)
            return GanttSpan(x = edge.takeIf { isBeyond } ?: start, width = width)
        }
    }
}
