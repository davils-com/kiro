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

package com.davils.kiro.ui.ai.disclosure

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import kotlin.time.Duration

@Composable
internal fun ShimmerText(
    text: String,
    style: TextStyle,
    color: Color,
    shimmer: Shimmer?,
    modifier: Modifier = Modifier,
) {
    val phase = shimmer?.let { active -> phaseOf(period = active.period, easing = active.easing) }
    BasicText(
        text = text,
        modifier = modifier,
        style = style,
        color = {
            val target = shimmer?.color ?: color
            lerp(start = color, stop = target, fraction = phase?.value ?: 0f)
        },
    )
}

@Composable
private fun phaseOf(period: Duration, easing: Easing): State<Float> {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val swing = tween<Float>(durationMillis = period.inWholeMilliseconds.toInt(), easing = easing)
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = swing, repeatMode = RepeatMode.Reverse),
        label = "phase",
    )
}
