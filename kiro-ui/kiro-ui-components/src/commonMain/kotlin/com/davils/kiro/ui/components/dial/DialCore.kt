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

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.primitive.interaction.TouchClaim
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.awaitGrip
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.pressableCursor

@Composable
internal fun DialCore(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueCommit: (Float) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    spec: DialSpec,
    draw: DrawScope.(fraction: Float, ring: Color) -> Unit,
    content: @Composable () -> Unit,
) {
    val scale = spec.scale
    val current = scale.snapped(value)
    val source = remember { MutableInteractionSource() }
    val requester = remember { FocusRequester() }
    val moved = remember { mutableFloatStateOf(current) }
    var isDragged by remember { mutableStateOf(false) }
    val isHovered by source.collectIsHoveredAsState()
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    val ring = animateColor(
        targetValue = spec.ring.color.takeIf { isHovered || isFocusVisible || isDragged } ?: Color.Transparent,
        animationSpec = spec.colorAnimation,
    )
    val change by rememberUpdatedState { next: Float -> if (next != current) onValueChange(next) }
    val commit by rememberUpdatedState(onValueCommit)
    val set = { next: Float ->
        change(next)
        commit(next)
    }
    val pointer = Modifier.pointerInput(scale, spec.geometry, enabled) {
        if (enabled) {
            trackDial(
                spec = spec,
                onDrag = { isPressed ->
                    isDragged = isPressed
                    if (isPressed) requester.requestFocus()
                    if (!isPressed) commit(moved.floatValue)
                },
                onMove = { next ->
                    moved.floatValue = next
                    change(next)
                },
            )
        }
    }
    Box(
        modifier = modifier.then(
            Modifier
                .size(spec.size.scaledWithText())
                .alpha(disabledAlphaOf(isDisabled = !enabled, alpha = spec.disabledAlpha))
                .fieldControl()
                .dialSemantics(spec = spec, current = current, enabled = enabled, onSet = set)
                .focusRequester(requester)
                .dialKeys(spec = spec, current = current, onSet = set)
                .drawBehind { draw(scale.fractionOf(current), ring.value) }
                .hoverable(interactionSource = source, enabled = enabled)
                .pressableCursor(enabled = enabled)
                .focusAnchor()
                .focusable(enabled = enabled, interactionSource = source)
                .then(pointer),
        ),
        contentAlignment = Alignment.Center,
    ) {
        DialCenter(spec = spec, content = content)
    }
}

@Composable
private fun DialCenter(spec: DialSpec, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalContentColor provides spec.valueColor,
        LocalTextStyle provides spec.valueStyle,
    ) {
        Box(modifier = Modifier.clearAndSetSemantics {}) { content() }
    }
}

private fun Modifier.dialKeys(spec: DialSpec, current: Float, onSet: (Float) -> Unit): Modifier = onKeyEvent { event ->
    val pressed = event.key.takeIf { event.type == KeyEventType.KeyDown && !event.isChord }
    val target = pressed?.let { key ->
        spec.scale.keyTarget(key = key, value = current, largeSteps = spec.largeSteps, isLarge = event.isShiftPressed)
    }
    target?.let(onSet)
    target != null
}

private fun Modifier.dialSemantics(spec: DialSpec, current: Float, enabled: Boolean, onSet: (Float) -> Unit): Modifier {
    val scale = spec.scale
    return progressSemantics(value = current, valueRange = scale.range.start..scale.last, steps = scale.steps)
        .semantics {
            stateDescription = spec.valueText(current)
            setProgress { target ->
                onSet(scale.snapped(target))
                true
            }
            if (!enabled) disabled()
        }
}

private suspend fun PointerInputScope.trackDial(
    spec: DialSpec,
    onDrag: (isPressed: Boolean) -> Unit,
    onMove: (value: Float) -> Unit,
) {
    awaitEachGesture {
        val down = awaitFirstDown()
        awaitGrip(down = down, claim = TouchClaim.Plane)?.let { grip ->
            val center = Offset(x = size.width / 2f, y = size.height / 2f)
            var fraction = spec.geometry.fractionAt(position = grip.position, center = center)
            try {
                onDrag(true)
                onMove(spec.scale.valueAt(fraction))
                drag(down.id) { moving ->
                    val next = spec.geometry.fractionAt(position = moving.position, center = center)
                    fraction = spec.scale.dragged(previous = fraction, next = next)
                    onMove(spec.scale.valueAt(fraction))
                    moving.consume()
                }
            } finally {
                onDrag(false)
            }
        }
    }
}
