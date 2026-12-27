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

package com.davils.kiro.ui.media.imagezoom

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.core.accessibility.pane
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.focus.focusScope
import com.davils.kiro.ui.core.focus.layerInput
import com.davils.kiro.ui.core.focus.rememberFocusScopeState
import com.davils.kiro.ui.core.layer.openLayer
import kotlin.math.roundToInt

@Composable
internal fun ZoomLayer(
    isOpen: Boolean,
    origin: Rect,
    painter: Painter,
    contentDescription: String?,
    style: ImageZoomStyle,
    onClose: () -> Unit,
) {
    val close by rememberUpdatedState(onClose)
    val progress = remember { Animatable(initialValue = 0f) }
    var isShown by remember { mutableStateOf(false) }
    LaunchedEffect(isOpen) {
        if (isOpen) isShown = true
        progress.animateTo(targetValue = 1f.takeIf { isOpen } ?: 0f, animationSpec = style.motion)
        isShown = isOpen
    }
    if (!isShown) return
    val _ = openLayer(isModal = true)
    val escape = Modifier.onKeyEvent { event ->
        val isEscape = event.key == Key.Escape && event.type == KeyEventType.KeyDown
        if (isEscape) close()
        isEscape
    }
    val scrolling = Modifier.pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                if (awaitPointerEvent().type == PointerEventType.Scroll) close()
            }
        }
    }
    Popup(
        popupPositionProvider = WindowOrigin,
        onDismissRequest = { close() },
        properties = PopupProperties(focusable = true),
    ) {
        val layer = Modifier
            .layerInput()
            .fillMaxSize()
            .background(style.scrim)
            .then(escape)
            .then(scrolling)
            .pointerInput(Unit) { detectTapGestures { close() } }
            .pane(title = style.title, isModal = true)
            .focusScope(state = rememberFocusScopeState(), isEntered = true)
        Box(modifier = layer) {
            val source = remember { MutableInteractionSource() }
            val aspect = aspectOf(intrinsic = painter.intrinsicSize, origin = origin)
            val picture = Modifier
                .then(placed(origin = origin, aspect = aspect, style = style, progress = progress))
                .clip(style.enlargedShape)
                .focusOutline(source = source, shape = style.enlargedShape, color = style.focusRing.color)
                .focusAnchor()
                .clickable(
                    interactionSource = source,
                    indication = null,
                    onClickLabel = style.closeLabel,
                    role = Role.Button,
                ) { close() }
            Image(
                painter = painter,
                contentDescription = contentDescription,
                modifier = picture,
                contentScale = ContentScale.Fit,
            )
        }
    }
}

private fun placed(
    origin: Rect,
    aspect: Float,
    style: ImageZoomStyle,
    progress: Animatable<Float, AnimationVector1D>,
): Modifier = Modifier.layout { measurable, constraints ->
    val window = Size(width = constraints.maxWidth.toFloat(), height = constraints.maxHeight.toFloat())
    val target = fittedIn(window = window, margin = style.margin.toPx(), aspect = aspect)
    val rect = lerp(start = origin, stop = target, fraction = progress.value)
    val width = rect.width.roundToInt().coerceAtLeast(0)
    val height = rect.height.roundToInt().coerceAtLeast(0)
    val placeable = measurable.measure(Constraints.fixed(width = width, height = height))
    layout(width = constraints.maxWidth, height = constraints.maxHeight) {
        placeable.place(x = rect.left.roundToInt(), y = rect.top.roundToInt())
    }
}
