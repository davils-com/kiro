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

package com.davils.kiro.ui.components.status

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import com.davils.kiro.ui.components.primitive.motion.millisOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke

private const val DEFAULT_STEPS: Float = 2.5f
private const val SMALL_STEPS: Float = 2f
private const val LARGE_STEPS: Float = 3f
private const val PULSE_SCALE: Float = 2.6f
private const val PULSE_ALPHA: Float = 0.45f
private const val PULSE_PERIODS: Int = 4

private val stepsBySize: Map<StatusSize, Float> = mapOf(
    StatusSize.Default to DEFAULT_STEPS,
    StatusSize.Sm to SMALL_STEPS,
    StatusSize.Lg to LARGE_STEPS,
)

private val colorsByTone: Map<StatusTone, (Theme) -> Color> = mapOf(
    StatusTone.Neutral to { theme -> theme.colors.content.subtle },
    StatusTone.Info to { theme -> theme.colors.status.info.solid },
    StatusTone.Success to { theme -> theme.colors.status.success.solid },
    StatusTone.Warning to { theme -> theme.colors.status.warning.solid },
    StatusTone.Critical to { theme -> theme.colors.status.critical.solid },
)

/**
 * A small colored dot that marks a state beside a label, such as a service that runs or a person who is away.
 *
 * The dot says nothing to a screen reader: the text beside it carries the meaning, so never show it alone. A pulsing
 * status sends a ring out of the dot again and again, to mark a state that is live.
 *
 * @param modifier the modifier of the status.
 * @param tone the tone of the state, which decides the color.
 * @param size the size of the dot.
 * @param isPulsing whether a ring pulses out of the dot; it rests when the motion is reduced.
 * @param style the look of the status.
 * @since 1.0.0
 */
@Composable
public fun Status(
    modifier: Modifier = Modifier,
    tone: StatusTone = StatusTone.Neutral,
    size: StatusSize = StatusSize.Default,
    isPulsing: Boolean = false,
    style: StatusStyle = statusStyle(tone, size),
) {
    val pulse = pulseOf(isPulsing = isPulsing, style = style)
    Box(
        modifier = modifier.then(
            Modifier
                .size(style.size.scaledWithText())
                .drawBehind {
                    pulse?.let { phase -> drawPulse(phase = phase.value, style = style) }
                    drawDot(style = style, alpha = 1f)
                },
        ),
    )
}

@Composable
private fun pulseOf(isPulsing: Boolean, style: StatusStyle): State<Float>? {
    if (!isPulsing || !style.isAnimated) return null
    val transition = rememberInfiniteTransition(label = "status")
    val pulse = tween<Float>(durationMillis = millisOf(style.pulseDuration), easing = style.pulseEasing)
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = pulse),
        label = "pulse",
    )
}

private fun DrawScope.drawPulse(phase: Float, style: StatusStyle) {
    val growth = 1f + (style.pulseScale - 1f) * phase
    scale(scale = growth) { drawDot(style = style, alpha = style.pulseAlpha * (1f - phase)) }
}

private fun DrawScope.drawDot(style: StatusStyle, alpha: Float) {
    val outline = style.shape.createOutline(size = size, layoutDirection = layoutDirection, density = this)
    drawOutline(outline = outline, color = style.color, alpha = alpha)
}

internal fun defaultStatusStyle(theme: Theme, tone: StatusTone, size: StatusSize): StatusStyle {
    val color = requireNotNull(colorsByTone[tone]) { "No default style for the status tone $tone." }
    val steps = requireNotNull(stepsBySize[size]) { "No default style for the status size $size." }
    return StatusStyle(
        size = theme.spacing(steps),
        shape = CircleShape,
        color = color(theme),
        pulseScale = PULSE_SCALE,
        pulseAlpha = PULSE_ALPHA,
        pulseDuration = theme.motion.durations.long * PULSE_PERIODS,
        pulseEasing = theme.motion.easings.enter,
        isAnimated = !theme.motion.isReduced,
    )
}
