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

package com.davils.kiro.ui.components.dropzone

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.pasteText
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.pressableCursor
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.InteractionState
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.clipboard.TransferClipboard
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.drag.DropFilter
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.launch

internal fun statusOf(state: DropZoneState, enabled: Boolean): DropZoneStatus {
    val shown = listOf(
        DropZoneStatus.Disabled to !enabled,
        DropZoneStatus.Over to state.target.isOver,
        DropZoneStatus.Active to state.target.isActive,
        DropZoneStatus.Refused to (state.refusals > 0),
    )
    val first = shown.firstOrNull { [_, isShown] -> isShown }
    return first?.first ?: DropZoneStatus.Idle
}

internal fun DropZoneStyle.colorsOf(status: DropZoneStatus, isHovered: Boolean): DropZoneColors = when (status) {
    DropZoneStatus.Idle -> hovered.takeIf { isHovered } ?: idle
    DropZoneStatus.Active -> active
    DropZoneStatus.Over -> over
    DropZoneStatus.Refused -> refused
    DropZoneStatus.Disabled -> idle
}

@Composable
internal fun animated(colors: DropZoneColors, style: DropZoneStyle): DropZoneColors {
    val container by animateColor(targetValue = colors.container, animationSpec = style.colorAnimation)
    val border by animateColor(targetValue = colors.border, animationSpec = style.colorAnimation)
    val content by animateColor(targetValue = colors.content, animationSpec = style.colorAnimation)
    val icon by animateColor(targetValue = colors.icon, animationSpec = style.colorAnimation)
    return DropZoneColors(container = container, border = border, content = content, icon = icon)
}

internal fun Modifier.dashed(style: DropZoneStyle, color: Color): Modifier = drawBehind {
    val dash = style.dash.toPx()
    drawOutline(
        outline = style.shape.createOutline(size, layoutDirection, this),
        color = color,
        style = Stroke(
            width = style.outlineWidth.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)),
        ),
    )
}

internal fun ringOf(state: InteractionState, style: DropZoneStyle): Border {
    if (state.isFocusVisible) return style.ring
    return Border(width = style.ring.width, color = Color.Transparent)
}

@Composable
internal fun pasteOf(accepts: DropFilter, state: DropZoneState, onPaste: (TransferContent) -> Boolean): () -> Unit {
    val scope = rememberCoroutineScope()
    val clipboard = LocalTransferClipboard.current
    return {
        val _ = scope.launch {
            val content = clipboard.pasted(accepts)
            if (content == null) state.refuse()
            val _ = content?.let(onPaste)
        }
    }
}

internal fun Modifier.pasteKeys(enabled: Boolean, onPaste: () -> Unit): Modifier = onKeyEvent { event ->
    val isPasting = enabled && isPaste(event)
    if (isPasting) onPaste()
    isPasting
}

@Composable
internal fun focusOf(source: MutableInteractionSource, enabled: Boolean, onBrowse: (() -> Unit)?): Modifier {
    val anchor = Modifier.focusAnchor()
    if (onBrowse == null) return anchor.focusable(enabled = enabled, interactionSource = source)
    return anchor.pressableCursor(enabled = enabled).clickable(
        interactionSource = source,
        indication = null,
        enabled = enabled,
        role = Role.Button,
        onClick = onBrowse,
    )
}

internal fun SemanticsPropertyReceiver.described(enabled: Boolean, style: DropZoneStyle, onPaste: () -> Unit) {
    if (!enabled) return disabled()
    pasteText(label = style.pasteLabel) {
        onPaste()
        true
    }
}

private suspend fun TransferClipboard.pasted(accepts: DropFilter): TransferContent? {
    val objects = setOf(TransferKind.Values).filter { accepts.keys.isNotEmpty() }
    val content = read(accepts.kinds + objects).getOrNull()
    return content?.takeIf { found -> accepts.accepts(kinds = found.kinds, keys = found.keys) }
}

private fun isPaste(event: KeyEvent): Boolean {
    val isShortcut = event.key == Key.V && (event.isCtrlPressed || event.isMetaPressed)
    val isPressed = event.type == KeyEventType.KeyDown
    return isPressed && (isShortcut || event.key == Key.Paste)
}
