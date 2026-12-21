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

package com.davils.kiro.ui.components.dial

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.typography.TextScale
import com.davils.kiro.ui.core.typography.TextSize

private const val DEFAULT_STEPS: Float = 24f
private const val SMALL_STEPS: Float = 16f
private const val LARGE_STEPS: Float = 32f
private const val TABULAR: String = "tnum"

private val stepsBySize: Map<DialSize, Float> = mapOf(
    DialSize.Default to DEFAULT_STEPS,
    DialSize.Sm to SMALL_STEPS,
    DialSize.Lg to LARGE_STEPS,
)

private val textBySize: Map<DialSize, (TextScale) -> TextSize> = mapOf(
    DialSize.Default to { scale -> scale.sm },
    DialSize.Sm to { scale -> scale.xs },
    DialSize.Lg to { scale -> scale.lg },
)

internal fun Theme.dialDiameter(size: DialSize, name: String): Dp {
    val steps = requireNotNull(stepsBySize[size]) { "No default style for the $name size $size." }
    return spacing(steps = steps)
}

internal fun Theme.dialValueStyle(size: DialSize, name: String): TextStyle {
    val text = requireNotNull(textBySize[size]) { "No default style for the $name size $size." }
    val style = textStyleOf(size = text(typography.scale), weight = FontWeight.Medium)
    return style.copy(fontFeatureSettings = TABULAR)
}
