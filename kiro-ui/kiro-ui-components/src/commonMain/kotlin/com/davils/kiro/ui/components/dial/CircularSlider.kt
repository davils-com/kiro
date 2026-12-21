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

package com.davils.kiro.ui.components.dial

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.ringColor
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border

private const val START: Float = 135f
private const val SWEEP: Float = 270f
private const val TRACK_STEPS: Float = 2f
private const val THUMB_STEPS: Float = 4f
private const val LARGE_STEPS: Int = 10
private const val NAME: String = "circular slider"

/**
 * A round knob that takes a value from a range: a track with an arc from its start to the value, a thumb at the end
 * of the arc, and the value in its centre.
 *
 * The knob is one control: it takes the focus once, the arrow keys change the value by one step of [scale], an arrow
 * key with Shift and the Page keys by the large step of the style, Home gives the lowest value and End the highest.
 * Pressing or dragging the knob brings the thumb to the pointer; past an end of the track it stays at that end. The
 * knob says its value as a slider does, in the value text of the style; the centre is a picture of it and is not read
 * again.
 *
 * @param value the value; it is shown brought into the range of [scale] and onto a step.
 * @param onValueChange called with the new value while the knob is turned.
 * @param modifier the modifier of the knob.
 * @param onValueCommit called with the value once a drag ends or a key changed it.
 * @param scale the range of the values and the step between them.
 * @param enabled whether the value can be changed.
 * @param style the look, the keys and the value text of the knob; `circularSliderStyle(DialSize.Lg)` gives another
 * size.
 * @param content the centre of the knob, by default the value.
 * @since 1.0.0
 */
@Composable
public fun CircularSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onValueCommit: (Float) -> Unit = {},
    scale: CircularSliderScale = CircularSliderScale(),
    enabled: Boolean = true,
    style: CircularSliderStyle = circularSliderStyle(),
    content: @Composable () -> Unit = { CircularSliderValue(value = value, style = style) },
) {
    val geometry = DialGeometry(startAngle = style.startAngle, sweepAngle = style.sweepAngle)
    val spec = DialSpec(
        scale = scale.dial,
        geometry = geometry,
        size = style.size,
        largeSteps = style.largeSteps,
        valueText = style.valueText,
        valueStyle = style.valueStyle,
        valueColor = style.valueColor,
        ring = style.ring,
        colorAnimation = style.colorAnimation,
        disabledAlpha = style.disabledAlpha,
    )
    DialCore(
        value = value,
        onValueChange = onValueChange,
        onValueCommit = onValueCommit,
        modifier = modifier,
        enabled = enabled,
        spec = spec,
        draw = { fraction, ring ->
            val radius = dialRadius(style.thumbSize)
            val stroke = Stroke(width = style.trackThickness.toPx(), cap = style.cap)
            drawDialArc(
                start = style.startAngle,
                sweep = style.sweepAngle,
                radius = radius,
                stroke = stroke,
                color = style.trackColor,
            )
            drawDialArc(
                start = style.startAngle,
                sweep = style.sweepAngle * fraction,
                radius = radius,
                stroke = stroke,
                color = style.rangeColor,
            )
            drawDialThumb(
                position = geometry.pointOf(fraction = fraction, center = center, radius = radius),
                thumbSize = style.thumbSize,
                color = style.thumbColor,
                border = style.thumbBorder,
                ring = Border(width = style.ring.width, color = ring),
            )
        },
        content = content,
    )
}

/**
 * The value in the centre of a [CircularSlider], written by the style of the knob in the text style and color the
 * knob hands down.
 *
 * @param value the value.
 * @param modifier the modifier of the text.
 * @param style the style whose value text writes the value.
 * @since 1.0.0
 */
@Composable
public fun CircularSliderValue(
    value: Float,
    modifier: Modifier = Modifier,
    style: CircularSliderStyle = circularSliderStyle(),
) {
    Text(text = style.valueText(value), modifier = modifier)
}

internal fun defaultCircularSliderStyle(theme: Theme, size: DialSize): CircularSliderStyle {
    val text = DialText(theme.formats)
    return CircularSliderStyle(
        size = theme.dialDiameter(size = size, name = NAME),
        trackThickness = theme.spacing(steps = TRACK_STEPS),
        trackColor = theme.colors.fill.soft,
        rangeColor = theme.colors.accent.solid,
        cap = StrokeCap.Round,
        thumbSize = theme.spacing(steps = THUMB_STEPS),
        thumbColor = theme.colors.knob,
        thumbBorder = Border(width = theme.borders.thin, color = theme.colors.stroke.focus),
        ring = Border(width = theme.focusRing.width, color = theme.ringColor()),
        startAngle = START,
        sweepAngle = SWEEP,
        valueStyle = theme.dialValueStyle(size = size, name = NAME),
        valueColor = theme.colors.content.strong,
        valueText = text::number,
        largeSteps = LARGE_STEPS,
        disabledAlpha = theme.disabledAlpha,
        colorAnimation = theme.colorTransition(),
    )
}
