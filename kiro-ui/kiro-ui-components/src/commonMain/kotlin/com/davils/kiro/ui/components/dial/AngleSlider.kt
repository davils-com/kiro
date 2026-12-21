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
import androidx.compose.ui.graphics.drawscope.Stroke
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.ringColor
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border

private const val TOP: Float = -90f
private const val THUMB_STEPS: Float = 3.5f
private const val LARGE_STEPS: Int = 10
private const val NAME: String = "angle slider"

/**
 * A dial that takes an angle in degrees: a ring with a thumb that marks the angle, and the angle in its centre.
 *
 * The dial is one control: it takes the focus once, the arrow keys turn it by one [step], an arrow key with Shift and
 * the Page keys by the large step of the style, Home gives zero and End the last step below a full turn. A step past
 * the end goes around. Pressing or dragging the dial turns the thumb to the angle under the pointer. The dial says its
 * angle as a slider does, in the value text of the style; the centre is a picture of it and is not read again.
 *
 * @param value the angle in degrees, from `0` to below `360`; it is shown brought onto a step.
 * @param onValueChange called with the new angle while the dial is turned.
 * @param modifier the modifier of the dial.
 * @param onValueCommit called with the angle once a drag ends or a key changed it.
 * @param step the distance between two angles the dial can take, positive and finite.
 * @param enabled whether the angle can be changed.
 * @param style the look, the keys and the value text of the dial; `angleSliderStyle(DialSize.Lg)` gives another size,
 * and a copy with `tickCount = 12` draws tick marks.
 * @param content the centre of the dial, by default the angle.
 * @since 1.0.0
 */
@Composable
public fun AngleSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onValueCommit: (Float) -> Unit = {},
    step: Float = 1f,
    enabled: Boolean = true,
    style: AngleSliderStyle = angleSliderStyle(),
    content: @Composable () -> Unit = { AngleSliderValue(value = value, style = style) },
) {
    val geometry = DialGeometry(startAngle = style.startAngle, sweepAngle = FULL_TURN)
    val spec = DialSpec(
        scale = DialScale(range = 0f..FULL_TURN, step = step, isWrapping = true),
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
            drawCircle(color = style.trackColor, radius = radius, style = Stroke(width = style.trackThickness.toPx()))
            drawDialTicks(
                geometry = geometry,
                count = style.tickCount,
                outer = radius - style.thumbSize.toPx() / 2f,
                length = style.tickLength.toPx(),
                thickness = style.tickThickness.toPx(),
                color = style.tickColor,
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
 * The angle in the centre of an [AngleSlider], written by the style of the dial in the text style and color the dial
 * hands down.
 *
 * @param value the angle in degrees.
 * @param modifier the modifier of the text.
 * @param style the style whose value text writes the angle.
 * @since 1.0.0
 */
@Composable
public fun AngleSliderValue(value: Float, modifier: Modifier = Modifier, style: AngleSliderStyle = angleSliderStyle()) {
    Text(text = style.valueText(value), modifier = modifier)
}

internal fun defaultAngleSliderStyle(theme: Theme, size: DialSize): AngleSliderStyle {
    val text = DialText(theme.formats)
    return AngleSliderStyle(
        size = theme.dialDiameter(size = size, name = NAME),
        trackThickness = theme.borders.thick,
        trackColor = theme.colors.stroke.default,
        thumbSize = theme.spacing(steps = THUMB_STEPS),
        thumbColor = theme.colors.accent.solid,
        thumbBorder = Border(width = theme.borders.thin, color = theme.colors.accent.solid),
        ring = Border(width = theme.focusRing.width, color = theme.ringColor()),
        tickCount = 0,
        tickLength = theme.spacing(steps = 1f),
        tickThickness = theme.borders.thin,
        tickColor = theme.colors.stroke.strong,
        startAngle = TOP,
        valueStyle = theme.dialValueStyle(size = size, name = NAME),
        valueColor = theme.colors.content.strong,
        valueText = text::angle,
        largeSteps = LARGE_STEPS,
        disabledAlpha = theme.disabledAlpha,
        colorAnimation = theme.colorTransition(),
    )
}
