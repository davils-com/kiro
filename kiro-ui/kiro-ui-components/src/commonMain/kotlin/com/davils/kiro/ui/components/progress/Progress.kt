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

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.ui.components.primitive.number.fraction
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.motion.millisOf
import com.davils.kiro.ui.core.motion.sizeTransition
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.typography.textStyleOf
import kotlin.math.roundToInt

private const val PERCENT: Float = 100f

private const val MIDDLE: Float = 0.5f

private const val SLIDE_WIDTH: Float = 0.4f

private const val SLIDE_PERIODS: Int = 4

/**
 * A horizontal bar that shows how far a task has come, with an optional label and percentage above it.
 *
 * The indicator fills the track from the start edge, following the layout direction, and animates between values.
 *
 * @param value the progress as a fraction from `0` to `1`, clamped to that range, or `null` or `Float.NaN` if it is
 * unknown, which
 * slides the indicator through the track and announces the progress as indeterminate.
 * @param modifier the modifier of the progress.
 * @param label the text above the start of the bar, or `null` for none.
 * @param isValueShown whether the value is shown as a rounded percentage above the end of the bar; an unknown value
 * shows none.
 * @param style the look of the progress.
 * @since 1.0.0
 */
@Composable
public fun Progress(
    value: Float?,
    modifier: Modifier = Modifier,
    label: String? = null,
    isValueShown: Boolean = false,
    style: ProgressStyle = progressStyle(),
) {
    val fraction = value?.takeUnless(Float::isNaN)?.fraction()
    val animated = animateFloatAsState(targetValue = fraction ?: 0f, animationSpec = style.animation)
    val slide = slideOf(isSliding = fraction == null, style = style)
    Column(modifier = modifier.semanticsOf(fraction), verticalArrangement = Arrangement.spacedBy(style.gap)) {
        ProgressHeader(fraction = fraction, label = label, isValueShown = isValueShown, style = style)
        val track = Modifier.surface(shape = style.trackShape, color = style.trackColor)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(style.trackHeight)
                .then(track)
                .clip(style.trackShape)
                .drawBehind {
                    val width = fraction?.let { _ -> animated.value } ?: style.slideWidth
                    val start = fraction?.let { _ -> 0f } ?: slide.value * (1f + width) - width
                    drawIndicator(start = start, width = width, style = style)
                },
        )
    }
}

@Composable
private fun ProgressHeader(fraction: Float?, label: String?, isValueShown: Boolean, style: ProgressStyle) {
    val valueText = percentOf(fraction = fraction, isValueShown = isValueShown, formats = theme.formats)
    if (label == null && valueText == null) return
    Row(modifier = Modifier.fillMaxWidth()) {
        label?.let { text -> Text(text = text, style = style.labelStyle) }
        Spacer(modifier = Modifier.weight(1f))
        valueText?.let { text -> Text(text = text, style = style.valueStyle, color = style.valueColor) }
    }
}

@Composable
private fun slideOf(isSliding: Boolean, style: ProgressStyle): State<Float> {
    if (!isSliding || !style.isAnimated) return remember { mutableFloatStateOf(MIDDLE) }
    val transition = rememberInfiniteTransition(label = "progress")
    val once = tween<Float>(durationMillis = millisOf(style.slideDuration), easing = LinearEasing)
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = once),
        label = "slide",
    )
}

private fun percentOf(fraction: Float?, isValueShown: Boolean, formats: Formats): String? {
    val shown = fraction?.takeIf { isValueShown } ?: return null
    val ratio = Decimal.of(value = (shown * PERCENT).roundToInt() / PERCENT.toDouble())
    return formats.percent(ratio)
}

private fun Modifier.semanticsOf(fraction: Float?): Modifier {
    if (fraction == null) return progressSemantics()
    return progressSemantics(value = fraction)
}

internal fun defaultProgressStyle(theme: Theme): ProgressStyle {
    val text = theme.typography.scale.sm
    return ProgressStyle(
        gap = theme.spacing(steps = 3f),
        trackHeight = theme.spacing(steps = 1f),
        trackShape = CircleShape,
        trackColor = theme.colors.fill.soft,
        indicatorColor = theme.colors.accent.solid,
        labelStyle = theme.textStyleOf(size = text, weight = FontWeight.Medium),
        valueStyle = theme.textStyleOf(size = text).copy(fontFeatureSettings = "tnum"),
        valueColor = theme.colors.content.subtle,
        animation = animationOf(theme),
        slideWidth = SLIDE_WIDTH,
        slideDuration = theme.motion.durations.long * SLIDE_PERIODS,
        isAnimated = !theme.motion.isReduced,
    )
}

private fun animationOf(theme: Theme): AnimationSpec<Float> = theme.sizeTransition()

private fun DrawScope.drawIndicator(start: Float, width: Float, style: ProgressStyle) {
    if (width <= 0f) return
    val left = (1f - start - width).takeIf { layoutDirection == LayoutDirection.Rtl } ?: start
    val outline = style.trackShape.createOutline(
        size = Size(width = size.width * width, height = size.height),
        layoutDirection = layoutDirection,
        density = this,
    )
    translate(left = size.width * left) { drawOutline(outline = outline, color = style.indicatorColor) }
}
