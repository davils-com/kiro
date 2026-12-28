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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.scrollarea.scrollbar.wheelProxy
import com.davils.kiro.ui.core.accessibility.announced
import kotlinx.datetime.LocalDate

private const val MIN_ZOOM: Float = 0.25f
private const val MAX_ZOOM: Float = 4f

/**
 * Shows a gantt chart: a time line with a bar for each feature from its first to its last day, the names of the
 * features in a side bar, a line for today and a line for each marker.
 *
 * A bar moves when it is dragged, and its first or last day changes when one of its ends is dragged. With the keys,
 * the arrow keys up and down go from bar to bar, the arrow keys to the sides move the focused bar by a day, and with
 * Shift they move its last day. Each change is announced, and a screen reader also offers the changes as actions of
 * the bar. The chart holds no features of its own: it reports each change to [onChange], and the caller passes the
 * changed [features]. The whole chart is a single stop of the Tab key, and the time line scrolls to the sides.
 *
 * The time line spans every date, but has at most 5,000 columns. A plan that needs more shows those around [today], or
 * around the middle of its features when today is not between them; a bar beyond them stands at the edge of the time
 * line and still says its days, and a marker beyond them is left out.
 *
 * @param features the features of the chart, from top to bottom; a feature whose group differs from the one above it
 * starts a group.
 * @param onChange called with the changed feature when the user moves a bar or changes its first or last day.
 * @param modifier the [Modifier] for the chart.
 * @param range what one column of the time line stands for.
 * @param zoom how much wider than by the style a column is, from a quarter to four times.
 * @param markers the markers of the chart, each a line across the chart with a label.
 * @param today the day the line for today stands on, or `null` for no such line.
 * @param style the look and the texts of the chart.
 * @since 1.0.0
 */
@Composable
public fun Gantt(
    features: List<GanttFeature>,
    onChange: (GanttFeature) -> Unit,
    modifier: Modifier = Modifier,
    range: GanttRange = GanttRange.Monthly,
    zoom: Float = 1f,
    markers: List<GanttMarker> = emptyList(),
    today: LocalDate? = null,
    style: GanttStyle = ganttStyle(),
) {
    val width = when (range) {
        GanttRange.Daily -> style.dayWidth
        GanttRange.Monthly -> style.monthWidth
        GanttRange.Quarterly -> style.quarterWidth
    }
    val scale = zoom.takeIf(Float::isFinite) ?: 1f
    val unit = width.value * scale.coerceIn(minimumValue = MIN_ZOOM, maximumValue = MAX_ZOOM)
    val density = LocalDensity.current.density
    val ends = features.flatMap { feature -> listOf(feature.start, feature.end) }
    val dates = ends + markers.map(GanttMarker::date) + listOfNotNull(today)
    val anchor = anchorOf(features = features, today = today)
    val timeline = remember(range, unit, dates, anchor, density) {
        GanttTimeline.of(range = range, dates = dates, unit = unit, anchor = anchor, density = density)
    }
    val scroll = rememberScrollState()
    val chart = GanttChart(
        range = range,
        timeline = timeline,
        style = style,
        scroll = scroll,
        columns = rememberColumns(timeline = timeline, scroll = scroll),
        today = today,
        markers = markers,
        isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl,
    )
    val focus = remember { GanttFocus() }
    val kept = focus.focused?.takeIf { id -> features.any { feature -> feature.id == id } }
    val stop = kept ?: features.firstOrNull()?.id
    SideEffect { focus.settle() }
    Box(modifier = modifier.then(wheelProxy(target = scroll, isEnabled = true))) {
        Column {
            GanttHeader(chart = chart)
            GanttLine.of(features).forEach { line ->
                key(line.key) {
                    GanttLineRow(line = line, chart = chart) { feature ->
                        val bar = GanttBarState(
                            feature = feature,
                            features = features,
                            stop = stop,
                            onChange = onChange,
                        )
                        GanttBar(bar = bar, chart = chart, focus = focus)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.announced(focus.message))
    }
}

private fun anchorOf(features: List<GanttFeature>, today: LocalDate?): LocalDate? {
    val starts = features.map(GanttFeature::start).sorted()
    val isWithin = starts.any { start -> today != null && start <= today } &&
        features.any { feature -> today != null && feature.end >= today }
    return today.takeIf { isWithin } ?: starts.getOrNull(starts.size / 2)
}
