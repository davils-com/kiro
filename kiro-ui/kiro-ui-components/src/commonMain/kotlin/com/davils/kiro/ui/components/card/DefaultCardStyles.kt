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

package com.davils.kiro.ui.components.card

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.primitive.outlineColor
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.TextSize

private const val RING_ALPHA: Float = 0.1f
private const val FOOTER_ALPHA: Float = 0.5f

private const val DEFAULT_STEPS: Float = 4f
private const val SMALL_STEPS: Float = 3f

private val stepsBySize: Map<CardSize, Float> = mapOf(
    CardSize.Default to DEFAULT_STEPS,
    CardSize.Sm to SMALL_STEPS,
)

internal fun defaultCardStyle(theme: Theme, size: CardSize): CardStyle {
    val steps = requireNotNull(stepsBySize[size]) { "No default style for the card size $size." }
    val scale = theme.typography.scale
    val colors = theme.colors
    val titleSize = titleSizeOf(theme, size)
    return CardStyle(
        shape = RoundedCornerShape(theme.radii.xl),
        container = colors.surface.raised,
        content = colors.content.strong,
        ring = Border(width = theme.borders.thin, color = theme.outlineColor(RING_ALPHA)),
        spacing = theme.spacing(steps),
        textStyle = theme.textStyleOf(size = scale.sm),
        headerGap = theme.spacing(steps = 1f),
        titleStyle = theme.textStyleOf(
            size = titleSize,
            weight = FontWeight.Medium,
            lineHeight = theme.typography.leading.snug,
            family = theme.typography.families.heading,
        ),
        descriptionStyle = theme.textStyleOf(size = scale.sm),
        descriptionColor = colors.content.subtle,
        footerContainer = colors.fill.soft.copy(alpha = FOOTER_ALPHA),
        footerBorder = Border(width = theme.borders.thin, color = colors.stroke.default),
    )
}

private fun titleSizeOf(theme: Theme, size: CardSize): TextSize {
    if (size == CardSize.Sm) return theme.typography.scale.sm
    return theme.typography.scale.base
}
