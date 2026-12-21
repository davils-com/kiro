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

package com.davils.kiro.ui.components.item

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.core.typography.TextSize

private const val MUTED_ALPHA: Float = 0.5f

private val metricsBySize: Map<ItemSize, (Theme) -> ItemMetrics> = mapOf(
    ItemSize.Default to { theme -> regular(theme = theme, imageSteps = 10f) },
    ItemSize.Sm to { theme -> regular(theme = theme, imageSteps = 8f) },
    ItemSize.Xs to ::compact,
)

private val colorsByVariant: Map<ItemVariant, (Theme) -> StateColors> = mapOf(
    ItemVariant.Default to { theme ->
        colorsOf(
            theme = theme,
            container = Color.Transparent,
            border = Color.Transparent,
        )
    },
    ItemVariant.Outline to { theme ->
        colorsOf(
            theme = theme,
            container = Color.Transparent,
            border = theme.colors.stroke.default,
        )
    },
    ItemVariant.Muted to { theme ->
        colorsOf(
            theme = theme,
            container = theme.colors.fill.soft
                .copy(alpha = MUTED_ALPHA),
            border = Color.Transparent,
        )
    },
)

internal fun defaultItemStyle(theme: Theme, variant: ItemVariant, size: ItemSize): ItemStyle {
    val measured = requireNotNull(metricsBySize[size]) { "No default style for the item size $size." }
    val colors = requireNotNull(colorsByVariant[variant]) { "No default style for the item variant $variant." }
    val metrics = measured(theme)
    val scale = theme.typography.scale
    val partGap = theme.spacing(steps = 2f)
    return ItemStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        colors = colors(theme),
        borderWidth = theme.borders.thin,
        ringWidth = theme.focusRing.width,
        gap = metrics.gap,
        horizontalPadding = metrics.horizontalPadding,
        verticalPadding = metrics.verticalPadding,
        textStyle = theme.textStyleOf(size = scale.sm),
        mediaGap = partGap,
        imageSize = metrics.imageSize,
        imageShape = RoundedCornerShape(theme.radii.sm),
        iconSize = theme.sizes.md.icon,
        contentGap = metrics.contentGap,
        titleStyle = theme.textStyleOf(
            size = scale.sm,
            weight = FontWeight.Medium,
            lineHeight = theme.typography.leading.snug,
        ),
        descriptionStyle = theme.textStyleOf(
            size = descriptionSizeOf(theme, metrics),
            lineHeight = theme.typography.leading.normal,
        ),
        descriptionColor = theme.colors.content.subtle,
        actionsGap = partGap,
        colorAnimation = theme.colorTransition(),
    )
}

private fun regular(theme: Theme, imageSteps: Float): ItemMetrics = ItemMetrics(
    gap = theme.spacing(steps = 2.5f),
    horizontalPadding = theme.spacing(steps = 3f),
    verticalPadding = theme.spacing(steps = 2.5f),
    imageSize = theme.spacing(imageSteps),
    contentGap = theme.spacing(steps = 1f),
    isCompact = false,
)

private fun compact(theme: Theme): ItemMetrics = ItemMetrics(
    gap = theme.spacing(steps = 2f),
    horizontalPadding = theme.spacing(steps = 2.5f),
    verticalPadding = theme.spacing(steps = 2f),
    imageSize = theme.spacing(steps = 6f),
    contentGap = 0.dp,
    isCompact = true,
)

private fun descriptionSizeOf(theme: Theme, metrics: ItemMetrics): TextSize {
    if (metrics.isCompact) return theme.typography.scale.xs
    return theme.typography.scale.sm
}

private fun colorsOf(theme: Theme, container: Color, border: Color): StateColors = theme.controlColors(
    container = StateValue(default = container, hovered = theme.colors.fill.soft),
    content = StateValue(default = theme.colors.content.strong),
    border = border,
)
