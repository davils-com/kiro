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

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.IconStyle
import kotlin.time.Duration

private const val FULL_TURN: Float = 360f

@Composable
internal fun StateMark(icon: IconGraphic, color: Color, size: Dp, spin: Duration?, modifier: Modifier = Modifier) {
    val angle = spin?.let { period -> spinOf(period) }
    Icon(
        icon = icon,
        contentDescription = null,
        modifier = modifier.graphicsLayer { rotationZ = angle?.value ?: 0f },
        style = IconStyle(size = size.scaledWithText(), color = color),
    )
}

@Composable
private fun spinOf(period: Duration): State<Float> {
    val transition = rememberInfiniteTransition(label = "spin")
    val turn = tween<Float>(durationMillis = period.inWholeMilliseconds.toInt(), easing = LinearEasing)
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = FULL_TURN,
        animationSpec = infiniteRepeatable(animation = turn),
        label = "turn",
    )
}
