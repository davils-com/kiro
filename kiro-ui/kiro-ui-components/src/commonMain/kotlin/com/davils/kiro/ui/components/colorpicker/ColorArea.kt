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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.primitive.interaction.TouchClaim
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.number.fraction
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.pressableCursor

@Composable
internal fun ColorArea(
    color: HsvColor,
    onChange: (HsvColor) -> Unit,
    onCommit: () -> Unit,
    enabled: Boolean,
    style: ColorPickerStyle,
) {
    val source = remember { MutableInteractionSource() }
    val requester = remember { FocusRequester() }
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    val current by rememberUpdatedState(color)
    val change by rememberUpdatedState(onChange)
    val commit by rememberUpdatedState(onCommit)
    val set = { next: HsvColor ->
        change(next)
        commit()
    }
    val frame = Modifier.surface(
        shape = style.areaShape,
        color = Color.Transparent,
        border = style.areaBorder,
        ring = style.ring.takeIf { isFocusVisible },
    )
    val drag = Modifier.colorDrag(
        key = requester,
        enabled = enabled,
        claim = TouchClaim.Plane,
        onPress = { requester.requestFocus() },
        onMove = { position, area -> change(current.movedTo(position = position, area = area)) },
        onRelease = { commit() },
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(style.areaHeight)
            .fieldControl()
            .areaSemantics(color = color, enabled = enabled, style = style, onSet = set)
            .focusRequester(requester)
            .areaKeys(largeSteps = style.largeSteps, color = { current }, onSet = set)
            .ramps(hue = color.hue, shape = style.areaShape)
            .then(frame)
            .areaThumb(color = color, style = style)
            .pressableCursor(enabled = enabled)
            .focusAnchor()
            .focusable(enabled = enabled, interactionSource = source)
            .then(drag),
    )
}

private fun HsvColor.movedTo(position: Offset, area: IntSize): HsvColor {
    val saturation = position.x / area.width
    val brightness = 1f - position.y / area.height
    return copy(
        saturation = saturation.fraction(),
        value = brightness.fraction(),
    )
}

private fun Modifier.areaKeys(largeSteps: Int, color: () -> HsvColor, onSet: (HsvColor) -> Unit): Modifier {
    val keys = ColorAreaKeys(largeSteps = largeSteps)
    return onKeyEvent { event ->
        val pressed = event.key.takeIf { event.type == KeyEventType.KeyDown && !event.isChord }
        val target = pressed?.let { key -> keys.target(key = key, color = color(), isLarge = event.isShiftPressed) }
        target?.let(onSet)
        target != null
    }
}

private fun Modifier.areaSemantics(
    color: HsvColor,
    enabled: Boolean,
    style: ColorPickerStyle,
    onSet: (HsvColor) -> Unit,
): Modifier = semantics {
    stateDescription = style.areaValue(color.saturation, color.value)
    progressBarRangeInfo = ProgressBarRangeInfo(current = color.saturation, range = 0f..1f)
    setProgress { target ->
        onSet(color.copy(saturation = target.fraction()))
        true
    }
    if (!enabled) disabled()
}

private fun Modifier.areaThumb(color: HsvColor, style: ColorPickerStyle): Modifier = drawBehind {
    drawColorThumb(
        center = Offset(x = color.saturation * size.width, y = (1f - color.value) * size.height),
        diameter = style.thumbSize,
        color = color.opaque().toColor(),
        style = style,
    )
}

private fun Modifier.ramps(hue: Float, shape: Shape): Modifier = drawWithCache {
    val outline = shape.createOutline(size = size, layoutDirection = layoutDirection, density = this)
    val clip = Path()
    clip.addOutline(outline)
    val pure = HsvColor(hue = hue, saturation = 1f, value = 1f)
    val pale = pure.copy(saturation = 0f)
    val dark = pale.copy(value = 0f)
    val clear = dark.copy(alpha = 0f)
    val saturation = Brush.horizontalGradient(colors = listOf(pale.toColor(), pure.toColor()))
    val brightness = Brush.verticalGradient(colors = listOf(clear.toColor(), dark.toColor()))
    onDrawBehind {
        clipPath(clip) {
            drawRect(brush = saturation)
            drawRect(brush = brightness)
        }
    }
}
