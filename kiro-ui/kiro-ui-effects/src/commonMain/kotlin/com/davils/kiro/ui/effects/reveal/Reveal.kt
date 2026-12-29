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

package com.davils.kiro.ui.effects.reveal

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import com.davils.kiro.ui.core.motion.tweenOf
import com.davils.kiro.ui.effects.theme
import kotlin.math.hypot
import kotlin.math.max

/**
 * Opens a growing circle onto its content whenever [key] changes, while the picture from before the change stays around
 * it. A change during a reveal opens another circle, so nothing jumps.
 *
 * The content is the new one from the start: it is laid out, takes every press and is read by accessibility services at
 * once, only its picture appears bit by bit. While the theme asks for reduced motion the change shows at once.
 *
 * ```kotlin
 * Reveal(key = isDark) {
 *     Button(onClick = { isDark = !isDark }) { Text("Switch the theme") }
 * }
 * ```
 *
 * @param key what the content depends on, such as the theme. It has to change together with the content.
 * @param modifier the modifier of the area that is revealed.
 * @param origin where the circle opens.
 * @param style the way the circle opens.
 * @param content what the reveal shows.
 * @since 1.0.0
 */
@Composable
public fun Reveal(
    key: Any?,
    modifier: Modifier = Modifier,
    origin: RevealOrigin = RevealOrigin.LastPress,
    style: RevealStyle = revealStyle(),
    content: @Composable BoxScope.() -> Unit,
) {
    val layer = rememberGraphicsLayer()
    val unit = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()
    val stage = remember(layer, unit, direction) {
        RevealStage(content = layer, density = unit, layoutDirection = direction, shown = key)
    }
    val animation = theme.tweenOf<Float>(duration = style.duration, easing = style.easing)
    val isReduced = theme.motion.isReduced
    SideEffect {
        stage.change(key = key, origin = origin, scope = scope, animation = animation.takeUnless { isReduced })
    }
    Box(modifier = modifier.watchPresses(stage).drawStage(stage = stage, style = style), content = content)
}

private fun Modifier.watchPresses(stage: RevealStage): Modifier {
    val keys = Modifier.onPreviewKeyEvent {
        stage.press = null
        false
    }
    val presses = Modifier.pointerInput(stage) {
        awaitPointerEventScope {
            while (true) stage.watch(awaitPointerEvent(pass = PointerEventPass.Initial))
        }
    }
    return then(keys).then(presses)
}

private fun RevealStage.watch(event: PointerEvent) {
    if (event.type == PointerEventType.Press) press = event.changes.first().position
}

private fun Modifier.drawStage(stage: RevealStage, style: RevealStyle): Modifier = drawWithContent {
    val content = this
    stage.content.record { content.drawContent() }
    drawLayer(stage.content)
    stage.covers.asReversed().forEach { cover -> drawCover(cover = cover, edge = style.edge.toPx()) }
}

private fun DrawScope.drawCover(cover: RevealCover, edge: Float) {
    val radius = (reachOf(origin = cover.origin, size = size) + edge) * cover.progress.value
    val area = size.toRect()
    drawIntoCanvas { canvas ->
        canvas.saveLayer(bounds = area, paint = Paint())
        drawImage(cover.picture)
        drawHole(center = cover.origin, radius = radius, edge = edge)
        canvas.restore()
    }
}

private fun DrawScope.drawHole(center: Offset, radius: Float, edge: Float) {
    if (radius <= 0f) return
    val inner = ((radius - edge) / radius).coerceIn(minimumValue = 0f, maximumValue = 1f)
    val brush = Brush.radialGradient(
        inner to Color.Black,
        1f to Color.Transparent,
        center = center,
        radius = radius,
    )
    drawCircle(brush = brush, radius = radius, center = center, blendMode = BlendMode.DstOut)
}

private fun reachOf(origin: Offset, size: Size): Float = hypot(
    x = max(a = origin.x, b = size.width - origin.x),
    y = max(a = origin.y, b = size.height - origin.y),
)
