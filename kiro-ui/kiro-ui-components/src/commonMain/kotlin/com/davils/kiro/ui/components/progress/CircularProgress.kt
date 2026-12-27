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

package com.davils.kiro.ui.components.progress

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.ui.components.primitive.number.fraction
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.motion.millisOf
import com.davils.kiro.ui.core.motion.sizeTransition
import com.davils.kiro.ui.core.typography.textStyleOf
import kotlin.math.roundToInt

private const val PERCENT: Float = 100f
private const val FULL_TURN: Float = 360f
private const val TOP: Float = -90f
private const val SPIN_SWEEP: Float = 0.3f
private const val SPIN_PERIODS: Int = 4
private const val THICKNESS_DIVISOR: Int = 8

/**
 * A ring that fills clockwise to show how far a task has come, or turns while the progress is unknown.
 *
 * The ring announces its value as a progress bar. Its centre is a slot, which shows the rounded percentage when
 * [isValueShown] is set and the ring is large enough for it.
 *
 * @param value the progress as a fraction from `0` to `1`, clamped to that range, or `null` or `Float.NaN` if it is
 * unknown, which
 * turns a short arc and announces the progress as indeterminate.
 * @param modifier the modifier of the progress.
 * @param isValueShown whether the default centre shows the value as a rounded percentage; an unknown value shows none.
 * @param style the look of the progress.
 * @param content the centre of the ring, by default the percentage.
 * @since 1.0.0
 */
@Composable
public fun CircularProgress(
    value: Float?,
    modifier: Modifier = Modifier,
    isValueShown: Boolean = false,
    style: CircularProgressStyle = circularProgressStyle(),
    content: @Composable () -> Unit = { CircularProgressValue(value = value, isShown = isValueShown) },
) {
    val fraction = value?.takeUnless(Float::isNaN)?.fraction()
    val animated = animateFloatAsState(targetValue = fraction ?: 0f, animationSpec = style.animation)
    val turn = turnOf(isSpinning = fraction == null, style = style)
    Box(
        modifier = modifier.then(
            Modifier
                .size(style.size.scaledWithText())
                .then(semanticsOf(fraction))
                .drawBehind {
                    drawRing(sweep = FULL_TURN, start = 0f, style = style, isTrack = true)
                    val sweep = (fraction?.let { _ -> animated.value } ?: style.spinSweep) * FULL_TURN
                    drawRing(sweep = sweep, start = style.startAngle + turn.value, style = style, isTrack = false)
                },
        ),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides style.valueColor,
            LocalTextStyle provides style.valueStyle,
        ) {
            content()
        }
    }
}

/**
 * The percentage in the centre of a [CircularProgress], rounded and written as the language of the theme writes it, in
 * the text style and color the ring hands down.
 *
 * @param value the progress as a fraction from `0` to `1`, or `null` or `Float.NaN` if it is unknown, which shows
 * nothing.
 * @param modifier the modifier of the text.
 * @param isShown whether the percentage is shown.
 * @since 1.0.0
 */
@Composable
public fun CircularProgressValue(value: Float?, modifier: Modifier = Modifier, isShown: Boolean = true) {
    val fraction = value?.takeUnless(Float::isNaN)?.fraction()
    val shown = fraction?.takeIf { isShown } ?: return
    val ratio = Decimal.of(value = (shown * PERCENT).roundToInt() / PERCENT.toDouble())
    Text(text = theme.formats.percent(ratio), modifier = modifier)
}

@Composable
private fun turnOf(isSpinning: Boolean, style: CircularProgressStyle): State<Float> {
    if (!isSpinning || !style.isAnimated) return animateFloatAsState(targetValue = 0f)
    val transition = rememberInfiniteTransition(label = "circularProgress")
    val spin = tween<Float>(durationMillis = millisOf(style.spinDuration), easing = LinearEasing)
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = FULL_TURN,
        animationSpec = infiniteRepeatable(animation = spin),
        label = "turn",
    )
}

private fun semanticsOf(fraction: Float?): Modifier {
    if (fraction == null) return Modifier.progressSemantics()
    return Modifier.progressSemantics(value = fraction)
}

private fun DrawScope.drawRing(sweep: Float, start: Float, style: CircularProgressStyle, isTrack: Boolean) {
    if (sweep <= 0f) return
    val width = style.thickness.toPx()
    val extent = size.minDimension - width
    val origin = Offset(x = (size.width - extent) / 2f, y = (size.height - extent) / 2f)
    drawArc(
        color = style.trackColor.takeIf { isTrack } ?: style.indicatorColor,
        startAngle = start,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = origin,
        size = Size(width = extent, height = extent),
        style = Stroke(width = width, cap = StrokeCap.Butt.takeIf { isTrack } ?: style.cap),
    )
}

internal fun defaultCircularProgressStyle(theme: Theme): CircularProgressStyle {
    val size = theme.sizes.lg.height
    return CircularProgressStyle(
        size = size,
        thickness = size / THICKNESS_DIVISOR,
        trackColor = theme.colors.fill.soft,
        indicatorColor = theme.colors.accent.solid,
        cap = StrokeCap.Round,
        startAngle = TOP,
        valueStyle = theme
            .textStyleOf(size = theme.typography.scale.xs, weight = FontWeight.Medium)
            .copy(fontFeatureSettings = "tnum"),
        valueColor = theme.colors.content.strong,
        animation = theme.sizeTransition(),
        spinSweep = SPIN_SWEEP,
        spinDuration = theme.motion.durations.long * SPIN_PERIODS,
        isAnimated = !theme.motion.isReduced,
    )
}
