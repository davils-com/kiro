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

package com.davils.kiro.ui.components.relativetime

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.calendar.LocalClock
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.UtcOffset
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private const val TABULAR: String = "tnum"
private const val ROW_GAP_STEPS: Float = 3f
private const val GAP_STEPS: Float = 4f
private const val TEXT_GAP_STEPS: Float = 0.5f

private val SECOND: Duration = 1.seconds

/**
 * A small world clock: one row per zone with its label, its date, its offset from UTC and its time, which runs.
 *
 * Every row reads the same clock, once per [tick], so the rows change together. A zone follows daylight saving time
 * when it comes from a time zone, or keeps a fixed offset from UTC, which needs no time zone database. A screen reader
 * reads a row as one text when asked for it and is not told when the time changes.
 *
 * @param zones the zones, one row each, from top to bottom.
 * @param modifier the modifier of the rows.
 * @param now reads the current instant; by default the clock of [LocalClock], and a fixed instant in a test.
 * @param tick how often the rows read the clock, at the start of every such span; a millisecond or longer.
 * @param style the look and the formats of the rows.
 * @param row one row: the zone, the date and the time that hold there and their offset from UTC.
 * @since 1.0.0
 */
@Composable
public fun RelativeTime(
    zones: List<RelativeTimeZone>,
    modifier: Modifier = Modifier,
    now: () -> Instant = LocalClock.current::now,
    tick: Duration = SECOND,
    style: RelativeTimeStyle = relativeTimeStyle(),
    row: @Composable (zone: RelativeTimeZone, time: LocalDateTime, offset: UtcOffset) -> Unit = { zone, time, offset ->
        RelativeTimeRow(zone = zone, time = time, offset = offset, style = style)
    },
) {
    val clock = remember(tick) { ZoneClock(tick = tick) }
    val read by rememberUpdatedState(now)
    var instant by remember { mutableStateOf(now()) }
    LaunchedEffect(clock) {
        while (true) {
            instant = read()
            delay(clock.untilNext(instant))
        }
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(style.rowGap * 2)) {
        zones.forEachIndexed { index, zone ->
            Box(modifier = Modifier.fillMaxWidth().divided(isDivided = index > 0, style = style)) {
                val offset = zone.offsetAt(instant)
                row(zone, clock.timeIn(now = instant, offset = offset), offset)
            }
        }
    }
}

/**
 * One row of a [RelativeTime]: the label of the zone above its date, and at the end its time above its offset from UTC.
 *
 * @param zone the zone of the row.
 * @param time the date and the time that hold in the zone.
 * @param offset the distance of that time from UTC.
 * @param modifier the modifier of the row.
 * @param style the style that writes the date and the time and gives their look.
 * @since 1.0.0
 */
@Composable
public fun RelativeTimeRow(
    zone: RelativeTimeZone,
    time: LocalDateTime,
    offset: UtcOffset,
    modifier: Modifier = Modifier,
    style: RelativeTimeStyle = relativeTimeStyle(),
) {
    Row(
        modifier = modifier.then(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(weight = 1f), verticalArrangement = Arrangement.spacedBy(style.textGap)) {
            Text(text = zone.label, style = style.labelStyle, color = style.labelColor)
            Text(text = style.dateText(time.date), style = style.dateStyle, color = style.dateColor)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(style.textGap)) {
            Text(text = style.timeText(time.time), style = style.timeStyle, color = style.timeColor)
            Text(text = style.offsetText(offset), style = style.dateStyle, color = style.dateColor)
        }
    }
}

private fun Modifier.divided(isDivided: Boolean, style: RelativeTimeStyle): Modifier {
    if (!isDivided || style.divider.width.value <= 0f) return this
    return drawBehind {
        val y = -style.rowGap.toPx()
        drawLine(
            color = style.divider.color,
            start = Offset(x = 0f, y = y),
            end = Offset(x = size.width, y = y),
            strokeWidth = style.divider.width.toPx(),
        )
    }
}

internal fun defaultRelativeTimeStyle(theme: Theme): RelativeTimeStyle {
    val text = RelativeTimeText(theme.formats)
    val time = theme.textStyleOf(size = theme.typography.scale.xl, weight = FontWeight.Medium)
    return RelativeTimeStyle(
        rowGap = theme.spacing(steps = ROW_GAP_STEPS),
        gap = theme.spacing(steps = GAP_STEPS),
        textGap = theme.spacing(steps = TEXT_GAP_STEPS),
        divider = Border(width = theme.borders.thin, color = theme.colors.stroke.hairline),
        labelStyle = theme.textStyleOf(size = theme.typography.scale.sm, weight = FontWeight.Medium),
        labelColor = theme.colors.content.strong,
        dateStyle = theme.textStyleOf(size = theme.typography.scale.xs),
        dateColor = theme.colors.content.subtle,
        timeStyle = time.copy(fontFeatureSettings = TABULAR),
        timeColor = theme.colors.content.strong,
        dateText = text::date,
        timeText = text::time,
        offsetText = text::offset,
    )
}
