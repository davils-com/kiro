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

package com.davils.kiro.ui.components.dateinput

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.calendar.LocalClock
import com.davils.kiro.ui.components.calendar.LocalTimeZone
import com.davils.kiro.ui.components.direction.Direction
import com.davils.kiro.ui.components.field.LocalField
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.field.isWrongInField
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.collectFieldState
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.accessibility.linesScaledWithText
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.style.Border
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.toLocalDateTime
import kotlin.math.roundToInt

private const val SEPARATOR: String = ", "

private val midnight: LocalTime = LocalTime(hour = 0, minute = 0)

/**
 * A field for a date that is typed part by part: the day, the month and the year.
 *
 * Every part is a spin button of its own. The arrow keys up and down step a part and start over at its end, a digit
 * fills it and moves on to the next part once no further digit fits, a separator such as `.`, `/` or `-` moves on from
 * a part that is begun, Backspace empties a part, and the arrow keys left and right move between the parts. The order
 * of the parts, what stands between them and the side they are on follow the language of the theme.
 *
 * What is typed is never changed: the value is `null` until every part is filled, and a date that does not exist, such
 * as the 31st of February, one before the year 1000 or one outside of [min] and [max] stays as it was typed, is `null`
 * as well and shows the invalid state. A year has four digits, so `26` is the year 26 and not 2026.
 *
 * The parts belong to the [value]: another one than the field reported replaces what is typed. Two records that both
 * have no date look alike to the field, so give a field that shows one record after another a `key` of the record. To
 * pick a date from a calendar use a date picker.
 *
 * @param value the date, or `null` while it is not complete.
 * @param onValueChange called with the date once every part is filled, and with `null` when a part is emptied or the
 * parts are no date the field takes.
 * @param modifier the modifier of the field.
 * @param min the earliest date the field takes, or `null` for no limit.
 * @param max the latest date the field takes, or `null` for no limit.
 * @param enabled whether the date can be changed.
 * @param isInvalid whether the field shows the invalid state.
 * @param style the look and the texts of the field.
 * @since 1.0.0
 */
@Composable
public fun DateInput(
    value: LocalDate?,
    onValueChange: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    min: LocalDate? = null,
    max: LocalDate? = null,
    enabled: Boolean = true,
    isInvalid: Boolean = false,
    style: DateInputStyle = dateInputStyle(),
) {
    val options = remember(key1 = min, key2 = max) {
        DateTimeInputOptions(
            granularity = DateGranularity.Day,
            min = min?.let { date -> LocalDateTime(date = date, time = midnight) },
            max = max?.let { date -> LocalDateTime(date = date, time = midnight) },
        )
    }
    DateTimeInput(
        value = value?.let { date -> LocalDateTime(date = date, time = midnight) },
        onValueChange = { moment -> onValueChange(moment?.date) },
        modifier = modifier,
        options = options,
        enabled = enabled,
        isInvalid = isInvalid,
        style = style,
    )
}

/**
 * A field for a date and a time of day that are typed part by part, down to the hour or the minute.
 *
 * It works like a [DateInput] and adds the hour, from 0 to 23, and the minute after the date. The parts below the
 * granularity are zero in the value.
 *
 * @param value the moment, or `null` while it is not complete.
 * @param onValueChange called with the moment once every part is filled, and with `null` when a part is emptied.
 * @param modifier the modifier of the field.
 * @param options the smallest part the field shows, and the earliest and the latest moment it takes.
 * @param enabled whether the moment can be changed.
 * @param isInvalid whether the field shows the invalid state.
 * @param style the look and the texts of the field.
 * @since 1.0.0
 */
@Composable
public fun DateTimeInput(
    value: LocalDateTime?,
    onValueChange: (LocalDateTime?) -> Unit,
    modifier: Modifier = Modifier,
    options: DateTimeInputOptions = DateTimeInputOptions(),
    enabled: Boolean = true,
    isInvalid: Boolean = false,
    style: DateInputStyle = dateInputStyle(),
) {
    val formats = theme.formats
    val layout = remember(formats, options.granularity) {
        DateLayout.of(formats = formats, granularity = options.granularity)
    }
    val frame = DateFrame(
        segments = layout.segments,
        options = options,
        origin = LocalClock.current.now().toLocalDateTime(LocalTimeZone.current),
        onValueChange = onValueChange,
    )
    val entry = remember { DateEntry(frame) }
    entry.bind(value = value, frame = frame)
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    val focus = remember(layout, isReversed) { SegmentFocus(layout = layout, isReversed = isReversed) }
    val source = remember { MutableInteractionSource() }
    val isWrong = isWrongInField(isInvalid) || entry.isRefused
    val state = source.collectFieldState(isDisabled = !enabled, isInvalid = isWrong)
    val colors = style.colors.animate(state = state, animation = style.colorAnimation)
    val alpha = disabledAlphaOf(isDisabled = !enabled, alpha = style.disabledAlpha)
    val tap = Modifier.pointerInput(focus, enabled) {
        if (enabled) detectTapGestures { focus.request(entry.firstOpen) }
    }
    val surface = Modifier.surface(
        shape = style.shape,
        color = colors.container,
        border = Border(width = style.borderWidth, color = colors.border),
        ring = Border(width = style.ringWidth, color = colors.ring),
    )
    Row(
        modifier = modifier.then(
            Modifier
                .graphicsLayer { this.alpha = alpha }
                .semantics { if (!enabled) disabled() }
                .heightIn(min = style.height.scaledWithText())
                .then(surface)
                .hoverable(interactionSource = source, enabled = enabled)
                .then(tap)
                .padding(horizontal = style.horizontalPadding),
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.content) {
            layout.runs.forEach { run ->
                DateRunView(
                    run = run,
                    entry = entry,
                    look = SegmentLook(layout = layout, style = style, isInvalid = isWrong),
                    focus = focus,
                    enabled = enabled,
                    source = source,
                )
            }
        }
    }
}

@Composable
private fun DateRunView(
    run: List<DatePiece>,
    entry: DateEntry,
    look: SegmentLook,
    focus: SegmentFocus,
    enabled: Boolean,
    source: MutableInteractionSource,
) {
    Direction(LayoutDirection.Ltr) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            run.forEach { piece ->
                DatePieceView(
                    piece = piece,
                    entry = entry,
                    look = look,
                    focus = focus,
                    enabled = enabled,
                    source = source,
                )
            }
        }
    }
}

@Composable
private fun DatePieceView(
    piece: DatePiece,
    entry: DateEntry,
    look: SegmentLook,
    focus: SegmentFocus,
    enabled: Boolean,
    source: MutableInteractionSource,
) {
    when (piece) {
        is DatePiece.Literal -> {
            Text(
                text = piece.text,
                style = look.style.textStyle,
                color = look.style.separatorColor,
                maxLines = 1.linesScaledWithText(),
            )
        }

        is DatePiece.Field -> {
            DateSegmentView(
                segment = piece.segment,
                entry = entry,
                look = look,
                focus = focus,
                enabled = enabled,
                source = source,
            )
        }
    }
}

@Composable
private fun DateSegmentView(
    segment: DateSegment,
    entry: DateEntry,
    look: SegmentLook,
    focus: SegmentFocus,
    enabled: Boolean,
    source: MutableInteractionSource,
) {
    val style = look.style
    val number = entry.parts[segment]
    val isFocused = entry.focused == segment
    val keys = remember(segment, entry, focus) {
        SegmentKeys(segment = segment, entry = entry, focus = focus, separators = look.layout.separators)
    }
    val name = listOfNotNull(LocalField.current.bond?.name, style.segmentLabel(segment))
    val range = entry.parts.rangeOf(segment)
    val spoken = Modifier.semantics {
        contentDescription = name.joinToString(separator = SEPARATOR)
        stateDescription = number?.toString() ?: style.emptyLabel
        progressBarRangeInfo = ProgressBarRangeInfo(
            current = (number ?: range.first).coerceIn(range).toFloat(),
            range = range.first.toFloat()..range.last.toFloat(),
        )
        setProgress { target ->
            entry.put(segment = segment, number = target.roundToInt())
            true
        }
        if (!enabled) disabled()
    }
    val tap = Modifier.pointerInput(focus, enabled) {
        if (enabled) detectTapGestures { focus.request(segment) }
    }
    val bound = Modifier.fieldControl(value = style.segmentLabel(segment), isInvalid = look.isInvalid)
    val size = Modifier.defaultMinSize(
        minWidth = style.segmentMinWidth.scaledWithText(),
        minHeight = style.segmentHeight.scaledWithText(),
    )
    Box(
        modifier = Modifier
            .then(bound.takeIf { segment == look.layout.segments.firstOrNull() } ?: Modifier)
            .then(spoken)
            .focusRequester(focus.requester(segment))
            .onFocusChanged { state -> entry.focus(segment = segment, isFocused = state.isFocused) }
            .onKeyEvent { event -> enabled && keys.handle(event) }
            .then(tap)
            .focusAnchor()
            .focusable(enabled = enabled, interactionSource = source)
            .then(size)
            .surface(shape = style.segmentShape, color = style.focusColor.takeIf { isFocused } ?: Color.Transparent)
            .padding(horizontal = style.segmentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = number?.let { value -> look.layout.digits(segment = segment, value = value) }
                ?: style.segmentPlaceholder(segment),
            style = style.textStyle,
            color = look.colorOf(isFocused = isFocused, isFilled = number != null),
            maxLines = 1.linesScaledWithText(),
        )
    }
}
