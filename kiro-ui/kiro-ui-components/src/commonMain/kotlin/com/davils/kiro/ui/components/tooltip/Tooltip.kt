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

package com.davils.kiro.ui.components.tooltip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import com.davils.kiro.ui.components.primitive.overlay.LocalOverlaySide
import com.davils.kiro.ui.components.primitive.overlay.OverlayPopup
import com.davils.kiro.ui.components.primitive.overlay.Physical
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.primitive.overlay.delayedVisibility
import com.davils.kiro.ui.components.primitive.overlay.hoverTracking
import com.davils.kiro.ui.components.primitive.surface.boxShadow
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.accessibility.Urgency
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.LocalInputModality

private const val HALF_TURN_QUARTER: Float = 45f

/**
 * Shows a short label in a popup beside its trigger while the pointer is over the trigger or the trigger has the
 * keyboard focus, with an arrow that points at the trigger.
 *
 * The tooltip opens after the open delay of its style and closes after its close delay, and stays while the pointer is
 * over it, so that it can be read in peace. A press on the trigger and the Escape key close it. The popup does not take
 * the focus.
 *
 * @param tooltip the content of the tooltip, in a row with the content color and text style of the style.
 * @param modifier the modifier of the box around the trigger.
 * @param placement the side of the trigger that the tooltip opens on and its alignment along that side.
 * @param label the text of the tooltip, which a screen reader says when the keyboard reaches the trigger, or `null`
 * when the trigger says it already.
 * @param style the style of the tooltip.
 * @param trigger the content that the tooltip belongs to.
 * @since 1.0.0
 */
@Composable
public fun Tooltip(
    tooltip: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    placement: Placement = Placement(side = Side.Top),
    label: String? = null,
    style: TooltipStyle = tooltipStyle(),
    trigger: @Composable () -> Unit,
) {
    var isHovered by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }
    var isHeld by remember { mutableStateOf(false) }
    var isDismissed by remember { mutableStateOf(false) }
    val isKeyboard = LocalInputModality.current?.isKeyboard != false
    val isKeyboardFocused = isFocused && isKeyboard
    val isAsked = isHovered || isKeyboardFocused || isHeld
    val isWanted = isAsked && !isDismissed
    LaunchedEffect(isAsked) { if (!isAsked) isDismissed = false }
    val isVisible = delayedVisibility(isWanted = isWanted, openDelay = style.openDelay, closeDelay = style.closeDelay)
    val escape = Modifier.onPreviewKeyEvent { event ->
        val isClosing = event.type == KeyEventType.KeyDown && event.key == Key.Escape && isVisible && isWanted
        if (isClosing) isDismissed = true
        isClosing
    }
    val tracked = modifier.hoverTracking(
        onHover = { hovered -> isHovered = hovered },
        onPress = { isHovered = false },
    )
    Box(modifier = tracked.onFocusChanged { focus -> isFocused = focus.hasFocus }.then(escape)) {
        trigger()
        TooltipSpeech(label = label, isSpoken = isVisible && isKeyboardFocused)
        OverlayPopup(
            isOpen = isVisible && isWanted,
            placement = placement,
            isFocusable = false,
            onDismiss = { isHovered = false },
        ) {
            CompositionLocalProvider(
                LocalContentColor provides style.content,
                LocalTextStyle provides style.textStyle,
            ) {
                val side = LocalOverlaySide.current
                Row(
                    modifier = Modifier
                        .hoverTracking(onHover = { hovered -> isHeld = hovered })
                        .widthIn(max = style.maxWidth.scaledWithText())
                        .boxShadow(shape = style.shape, shadow = style.shadow)
                        .drawBehind { drawBubble(physical = side.value, style = style) }
                        .padding(horizontal = style.horizontalPadding, vertical = style.verticalPadding),
                    horizontalArrangement = Arrangement.spacedBy(style.gap),
                    verticalAlignment = Alignment.CenterVertically,
                    content = tooltip,
                )
            }
        }
    }
}

@Composable
private fun TooltipSpeech(label: String?, isSpoken: Boolean) {
    val announcer = LocalAnnouncer.current
    LaunchedEffect(label, isSpoken) {
        if (isSpoken) label?.let { text -> announcer.announce(text = text, urgency = Urgency.Polite) }
    }
}

private fun DrawScope.drawBubble(physical: Physical, style: TooltipStyle) {
    val side = style.arrowSize.toPx()
    val inset = style.arrowInset.toPx()
    val center = when (physical) {
        Physical.Top -> Offset(x = size.width / 2, y = size.height - inset)
        Physical.Bottom -> Offset(x = size.width / 2, y = inset)
        Physical.Left -> Offset(x = size.width - inset, y = size.height / 2)
        Physical.Right -> Offset(x = inset, y = size.height / 2)
    }
    val turn = Matrix().apply { rotateZ(HALF_TURN_QUARTER) }
    val arrow = Path().apply {
        addRoundRect(RoundRect(Rect(center = Offset.Zero, radius = side / 2), CornerRadius(style.arrowRadius.toPx())))
        transform(turn)
        translate(center)
    }
    val box = Path().apply { addOutline(style.shape.createOutline(size, layoutDirection, this@drawBubble)) }
    val bubble = Path.combine(operation = PathOperation.Union, path1 = box, path2 = arrow)
    drawPath(path = bubble, color = style.container)
    drawPath(path = bubble, color = style.border.color, style = Stroke(width = style.border.width.toPx()))
}
