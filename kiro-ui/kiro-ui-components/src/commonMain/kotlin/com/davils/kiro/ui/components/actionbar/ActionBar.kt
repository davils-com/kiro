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

package com.davils.kiro.ui.components.actionbar

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.item.itemKeysOf
import com.davils.kiro.ui.components.primitive.overlay.Physical
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.primitive.overlay.inputGate
import com.davils.kiro.ui.components.primitive.overlay.latched
import com.davils.kiro.ui.components.primitive.overlay.physicalSideOf
import com.davils.kiro.ui.components.primitive.roving.RovingFocusEffect
import com.davils.kiro.ui.components.primitive.roving.rememberRovingFocus
import com.davils.kiro.ui.components.primitive.roving.rovingKeys
import com.davils.kiro.ui.components.primitive.roving.rovingStop
import com.davils.kiro.ui.components.primitive.surface.boxShadow
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.accessibility.pane
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle

/**
 * A bar of actions for what is selected, which appears at an edge of its container while something is selected and
 * leaves when nothing is.
 *
 * Place it where it shall appear, such as at the bottom center of the list it belongs to; it slides in from its
 * [side] and out again with the motion of its style. The bar does not take the focus when it opens; its name and its
 * selection text are announced instead. It is a toolbar: the Tab key reaches it once, the arrow keys move between its
 * actions, Home and End reach the first and the last one, and Escape closes it while the focus is inside.
 *
 * Where its container is too narrow for all parts in one line, such as with a large font, they go on in the next one.
 *
 * @param open whether the bar is shown.
 * @param onClose called when the close button or Escape asks to close the bar, usually by giving up the selection.
 * @param modifier the modifier of the bar.
 * @param side the side of its container the bar lies at, which it slides in from and out to.
 * @param style the look and the texts of the bar.
 * @param content the parts of the bar, declared in the scope: [ActionBarScope.selection], [ActionBarScope.action],
 * [ActionBarScope.separator] and [ActionBarScope.close].
 * @since 1.0.0
 */
@Composable
public fun ActionBar(
    open: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    side: Side = Side.Bottom,
    style: ActionBarStyle = actionBarStyle(),
    content: ActionBarScope.() -> Unit,
) {
    val progress = animateFloatAsState(
        targetValue = 1f.takeIf { open } ?: 0f,
        animationSpec = style.enterAnimation.takeIf { open } ?: style.exitAnimation,
    )
    val declared = ActionBarScopeImpl(style = style, onClose = onClose).apply(content).entries
    val entries = latched(value = declared, isOpen = open)
    val isVisible by remember { derivedStateOf { progress.value > 0f } }
    if (!open && !isVisible) return
    val physical = physicalSideOf(side = side, isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl)
    val escape = Modifier.onKeyEvent { event ->
        val isClosing = event.type == KeyEventType.KeyDown && event.key == Key.Escape
        if (isClosing) onClose()
        isClosing
    }
    val bar = Modifier
        .then(sliding(progress = progress, physical = physical, style = style))
        .boxShadow(shape = style.shape, shadow = style.shadow)
        .surface(shape = style.shape, color = style.containerColor, border = style.border)
        .pane(title = style.label)
        .inputGate(isClosed = !open)
        .then(escape)
    ActionRow(entries = entries, style = style, modifier = modifier.then(bar))
}

@Composable
private fun ActionRow(entries: List<ActionBarEntry>, style: ActionBarStyle, modifier: Modifier) {
    val places = itemKeysOf(entries.map { entry -> entry.key })
    val stops = entries.filter { entry -> entry.isStop }
    val enabled = stops.map { entry -> entry.isEnabled }
    val roving = rememberRovingFocus(stops.map { entry -> entry.key })
    val stop = rovingStop(preferred = roving.stop, isEnabled = enabled)
    val keys = Modifier.rovingKeys(
        orientation = Orientation.Horizontal,
        isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl,
        isEnabled = { enabled },
        current = { stop },
        onTarget = roving::moveTo,
    )
    RovingFocusEffect(roving = roving, stop = stop)
    FlowRow(
        modifier = modifier.then(
            Modifier
                .then(keys)
                .heightIn(min = style.height.scaledWithText())
                .padding(horizontal = style.padding, vertical = style.gap),
        ),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalArrangement = Arrangement.spacedBy(style.gap, Alignment.CenterVertically),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides style.contentColor,
            LocalTextStyle provides style.textStyle,
        ) {
            entries.forEachIndexed { index, entry ->
                val order = stops.indexOf(entry)
                val holding = Modifier.takeIf { order < 0 } ?: roving.item(order).focusProperties {
                    canFocus = order == stop || order == roving.pressed
                }
                val pressing = Modifier.pressing { if (order in stops.indices && entry.isEnabled) roving.press(order) }
                key(places[index]) {
                    Box(modifier = pressing.then(holding)) { entry.content() }
                }
            }
        }
    }
}

private fun Modifier.pressing(onPress: () -> Unit): Modifier = pointerInput(onPress) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        onPress()
    }
}

private fun sliding(progress: State<Float>, physical: Physical, style: ActionBarStyle): Modifier =
    Modifier.graphicsLayer {
        val away = (1f - progress.value) * style.slideDistance.toPx()
        alpha = progress.value
        when (physical) {
            Physical.Top -> translationY = -away
            Physical.Bottom -> translationY = away
            Physical.Left -> translationX = -away
            Physical.Right -> translationX = away
        }
    }
