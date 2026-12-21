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

package com.davils.kiro.ui.components.timer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.typography.TextScale
import com.davils.kiro.ui.core.typography.TextSize

private const val TABULAR: String = "tnum"
private const val DEFAULT_GAP_STEPS: Float = 5f
private const val SMALL_GAP_STEPS: Float = 3f
private const val LARGE_GAP_STEPS: Float = 8f
private const val LABEL_GAP_STEPS: Float = 0.5f

private val clockUnits: List<TimerUnit> = listOf(TimerUnit.Hours, TimerUnit.Minutes, TimerUnit.Seconds)

private val gapsBySize: Map<TimerSize, Float> = mapOf(
    TimerSize.Default to DEFAULT_GAP_STEPS,
    TimerSize.Sm to SMALL_GAP_STEPS,
    TimerSize.Lg to LARGE_GAP_STEPS,
)

private val valuesBySize: Map<TimerSize, (TextScale) -> TextSize> = mapOf(
    TimerSize.Default to { scale -> scale.xl3 },
    TimerSize.Sm to { scale -> scale.xl },
    TimerSize.Lg to { scale -> scale.xl5 },
)

private val labelsBySize: Map<TimerSize, (TextScale) -> TextSize> = mapOf(
    TimerSize.Default to { scale -> scale.xs },
    TimerSize.Sm to { scale -> scale.xs },
    TimerSize.Lg to { scale -> scale.sm },
)

/**
 * A countdown or a stopwatch, shown as one number per unit with its label below.
 *
 * The timer shows the time of [state] and has no buttons of its own: put buttons beside it that call
 * [TimerState.start], [TimerState.pause], [TimerState.resume] and [TimerState.reset]. A countdown is rounded up to its
 * shortest unit, so it shows zero exactly when it ends; a stopwatch is rounded down. To a screen reader the timer is
 * one text with the time, which is read when asked for and not while it runs; only the end of a countdown is said by
 * itself.
 *
 * @param state the time the timer shows, from [rememberTimerState].
 * @param modifier the modifier of the timer.
 * @param units the units the time is shown in, in any order; hours, minutes and seconds by default.
 * @param style the look and the texts of the timer; `timerStyle(TimerSize.Lg)` gives another size.
 * @param segment one unit of the timer: its number and its label.
 * @throws IllegalArgumentException if [units] is empty.
 * @since 1.0.0
 */
@Composable
public fun Timer(
    state: TimerState,
    modifier: Modifier = Modifier,
    units: List<TimerUnit> = clockUnits,
    style: TimerStyle = timerStyle(),
    segment: @Composable (unit: TimerUnit, value: Long) -> Unit = { unit, value ->
        TimerSegment(unit = unit, value = value, style = style)
    },
) {
    val parts = remember(units) { TimerParts(units) }
    val values by remember(state, parts) {
        derivedStateOf { parts.of(time = state.time, isRoundedUp = state.duration != null) }
    }
    val spoken = style.description(values)
    val ended = style.completeText.takeIf { state.isComplete }
    Row(
        modifier = modifier.then(
            Modifier
                .clearAndSetSemantics { contentDescription = spoken }
                .announced(text = ended.orEmpty()),
        ),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
    ) {
        values.forEach { (unit, value) -> segment(unit, value) }
    }
}

/**
 * One unit of a [Timer]: its number above its label.
 *
 * @param unit the unit.
 * @param value the number of the unit.
 * @param modifier the modifier of the segment.
 * @param style the style that writes the number and the label and gives their look.
 * @since 1.0.0
 */
@Composable
public fun TimerSegment(unit: TimerUnit, value: Long, modifier: Modifier = Modifier, style: TimerStyle = timerStyle()) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(style.labelGap),
        horizontalAlignment = style.alignment,
    ) {
        Text(text = style.digits(unit, value), style = style.valueStyle, color = style.valueColor)
        Text(text = style.label(unit), style = style.labelStyle, color = style.labelColor)
    }
}

internal fun defaultTimerStyle(theme: Theme, size: TimerSize): TimerStyle {
    val gap = requireNotNull(gapsBySize[size]) { "No default style for the timer size $size." }
    val value = valuesBySize.getValue(size)
    val label = labelsBySize.getValue(size)
    val text = TimerText(theme.formats)
    val numbers = theme.textStyleOf(size = value(theme.typography.scale), weight = FontWeight.Medium)
    return TimerStyle(
        gap = theme.spacing(steps = gap),
        labelGap = theme.spacing(steps = LABEL_GAP_STEPS),
        alignment = Alignment.Start,
        valueStyle = numbers.copy(fontFeatureSettings = TABULAR),
        valueColor = theme.colors.content.strong,
        labelStyle = theme.textStyleOf(size = label(theme.typography.scale)),
        labelColor = theme.colors.content.subtle,
        digits = text::digits,
        label = text::label,
        description = text::description,
        completeText = ComponentTexts.timer.complete.text(theme.formats),
    )
}
