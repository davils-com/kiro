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

package com.davils.kiro.ui.data

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.typography.TextSize
import kotlin.time.Duration

private const val DISABLED_ALPHA: Float = 0.5f
private const val STRONG_DISABLED_ALPHA: Float = 0.65f

internal fun Theme.textStyleOf(
    size: TextSize,
    weight: FontWeight = FontWeight.Normal,
    family: FontFamily = typography.families.sans,
): TextStyle = TextStyle(
    fontFamily = family,
    fontSize = size.fontSize,
    lineHeight = size.lineHeight,
    fontWeight = weight,
    lineHeightStyle = LineHeightStyle(alignment = LineHeightStyle.Alignment.Center, trim = LineHeightStyle.Trim.None),
)

internal val Theme.disabledAlpha: Float
    get() = STRONG_DISABLED_ALPHA.takeIf { contrast == Contrast.High } ?: DISABLED_ALPHA

internal fun <T> Theme.fadeTransition(): FiniteAnimationSpec<T> =
    tweenOf(duration = motion.durations.short, easing = motion.easings.standard)

internal fun <T> Theme.sizeTransition(): FiniteAnimationSpec<T> =
    tweenOf(duration = motion.durations.medium, easing = motion.easings.emphasized)

internal fun <T> Theme.tweenOf(duration: Duration, easing: Easing): FiniteAnimationSpec<T> {
    if (motion.isReduced) return snap()
    return tween(durationMillis = duration.inWholeMilliseconds.toInt(), easing = easing)
}

internal fun Modifier.pressableCursor(enabled: Boolean = true): Modifier {
    if (!enabled) return this
    return pointerHoverIcon(PointerIcon.Hand)
}
