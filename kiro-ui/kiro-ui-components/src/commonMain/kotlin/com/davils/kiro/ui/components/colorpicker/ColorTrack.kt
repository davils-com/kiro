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

package com.davils.kiro.ui.components.colorpicker

import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.dial.DialScale
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.primitive.interaction.TouchClaim
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.slider.fractionAt
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.core.style.Border

private val trackClaim: TouchClaim =
    TouchClaim(orientation = Orientation.Horizontal, isUnclaimedTaken = false)

@Composable
internal fun ColorTrack(
    value: Float,
    onChange: (Float) -> Unit,
    onCommit: () -> Unit,
    spec: ColorTrackSpec,
    enabled: Boolean,
    style: ColorPickerStyle,
) {
    val scale = spec.scale
    val source = remember { MutableInteractionSource() }
    val requester = remember { FocusRequester() }
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    val current by rememberUpdatedState(value)
    val change by rememberUpdatedState(onChange)
    val commit by rememberUpdatedState(onCommit)
    val thumb = with(LocalDensity.current) { style.trackThumbSize.toPx() }
    val set = { next: Float ->
        change(next)
        commit()
    }
    val band = Modifier.band(
        fraction = scale.fractionOf(value),
        spec = spec,
        ring = style.ring.takeIf { isFocusVisible },
        style = style,
    )
    val drag = Modifier.colorDrag(
        key = listOf(scale, thumb),
        enabled = enabled,
        claim = trackClaim,
        onPress = { requester.requestFocus() },
        onMove = { position, area ->
            val fraction = fractionAt(position = position.x, length = area.width.toFloat(), thumb = thumb)
            change(scale.valueAt(fraction))
        },
        onRelease = { commit() },
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(style.trackHeight)
            .fieldControl()
            .trackSemantics(value = value, spec = spec, enabled = enabled, onSet = set)
            .focusRequester(requester)
            .trackKeys(scale = scale, largeSteps = style.largeSteps, value = { current }, onSet = set)
            .then(band)
            .pressableCursor(enabled = enabled)
            .focusAnchor()
            .focusable(enabled = enabled, interactionSource = source)
            .then(drag),
    )
}

private fun Modifier.trackKeys(
    scale: DialScale,
    largeSteps: Int,
    value: () -> Float,
    onSet: (Float) -> Unit,
): Modifier = onKeyEvent { event ->
    val pressed = event.key.takeIf { event.type == KeyEventType.KeyDown && !event.isChord }
    val target = pressed?.let { key ->
        scale.keyTarget(key = key, value = value(), largeSteps = largeSteps, isLarge = event.isShiftPressed)
    }
    target?.let(onSet)
    target != null
}

private fun Modifier.trackSemantics(
    value: Float,
    spec: ColorTrackSpec,
    enabled: Boolean,
    onSet: (Float) -> Unit,
): Modifier {
    val scale = spec.scale
    return progressSemantics(value = value, valueRange = scale.range, steps = scale.steps)
        .semantics {
            stateDescription = spec.valueText
            setProgress { target ->
                onSet(scale.snapped(target))
                true
            }
            if (!enabled) disabled()
        }
}

private fun Modifier.band(fraction: Float, spec: ColorTrackSpec, ring: Border?, style: ColorPickerStyle): Modifier =
    drawWithCache {
        val thickness = style.trackThickness.toPx()
        val top = (size.height - thickness) / 2f
        val bounds = Rect(left = 0f, top = top, right = size.width, bottom = top + thickness)
        val clip = Path()
        clip.addRoundRect(RoundRect(rect = bounds, cornerRadius = CornerRadius(thickness / 2f)))
        val ramp = Brush.horizontalGradient(colors = spec.ramp)
        val thumb = style.trackThumbSize.toPx()
        onDrawBehind {
            ring?.let { outer -> drawBandRing(bounds = bounds, ring = outer) }
            clipPath(clip) {
                if (spec.isCheckered) drawChecker(style)
                drawRect(brush = ramp)
            }
            drawPath(path = clip, color = style.areaBorder.color, style = Stroke(width = style.areaBorder.width.toPx()))
            drawColorThumb(
                center = Offset(x = thumb / 2f + fraction * (size.width - thumb), y = size.height / 2f),
                diameter = style.trackThumbSize,
                color = spec.thumbColor,
                style = style,
            )
        }
    }

private fun DrawScope.drawBandRing(bounds: Rect, ring: Border) {
    val width = ring.width.toPx()
    val outer = bounds.inflate(width)
    drawRoundRect(
        color = ring.color,
        topLeft = outer.topLeft,
        size = Size(width = outer.width, height = outer.height),
        cornerRadius = CornerRadius(outer.height / 2f),
    )
}
