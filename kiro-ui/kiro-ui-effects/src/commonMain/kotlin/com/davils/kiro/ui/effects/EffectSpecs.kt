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

package com.davils.kiro.ui.effects

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.motion.Motion
import com.davils.kiro.ui.core.motion.MotionSpring
import com.davils.kiro.ui.core.typography.TextSize
import kotlin.time.Duration

internal fun <T> Motion.tweenOf(duration: Duration, easing: Easing): FiniteAnimationSpec<T> {
    if (isReduced) return snap()
    return tween(durationMillis = duration.inWholeMilliseconds.toInt(), easing = easing)
}

internal fun <T> Motion.springOf(token: MotionSpring): FiniteAnimationSpec<T> {
    if (isReduced) return snap()
    return spring(dampingRatio = token.dampingRatio, stiffness = token.stiffness)
}

internal fun Theme.textStyleOf(size: TextSize, weight: FontWeight = FontWeight.Normal): TextStyle = TextStyle(
    fontFamily = typography.families.sans,
    fontSize = size.fontSize,
    lineHeight = size.lineHeight,
    fontWeight = weight,
    lineHeightStyle = LineHeightStyle(alignment = LineHeightStyle.Alignment.Center, trim = LineHeightStyle.Trim.None),
)
