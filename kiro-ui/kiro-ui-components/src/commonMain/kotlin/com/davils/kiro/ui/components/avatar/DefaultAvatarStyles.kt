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

package com.davils.kiro.ui.components.avatar

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.BlendMode
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.TextSize

private val metricsBySize: Map<AvatarSize, (Theme) -> AvatarMetrics> = mapOf(
    AvatarSize.Default to { theme ->
        AvatarMetrics(
            size = theme.spacing(steps = 8f),
            badgeSize = theme.spacing(steps = 2.5f),
            badgeIconSize = theme.spacing(steps = 2f),
            countIconSize = theme.spacing(steps = 4f),
        )
    },
    AvatarSize.Sm to { theme ->
        AvatarMetrics(
            size = theme.spacing(steps = 6f),
            badgeSize = theme.spacing(steps = 2f),
            badgeIconSize = null,
            countIconSize = theme.spacing(steps = 3f),
        )
    },
    AvatarSize.Lg to { theme ->
        AvatarMetrics(
            size = theme.spacing(steps = 10f),
            badgeSize = theme.spacing(steps = 3f),
            badgeIconSize = theme.spacing(steps = 2f),
            countIconSize = theme.spacing(steps = 5f),
        )
    },
)

internal fun defaultAvatarStyle(theme: Theme, size: AvatarSize): AvatarStyle {
    val measured = requireNotNull(metricsBySize[size]) { "No default style for the avatar size $size." }
    val metrics = measured(theme)
    val colors = theme.colors
    val ring = Border(width = theme.borders.thick, color = colors.surface.canvas)
    val text = textSizeOf(theme, size)
    return AvatarStyle(
        size = metrics.size,
        shape = CircleShape,
        outline = Border(width = theme.borders.thin, color = colors.stroke.default),
        outlineBlendMode = blendModeOf(theme),
        fallbackContainer = colors.fill.soft,
        fallbackContent = colors.content.subtle,
        fallbackTextStyle = theme.textStyleOf(size = text),
        badgeSize = metrics.badgeSize,
        badgeIconSize = metrics.badgeIconSize,
        badgeContainer = colors.accent.solid,
        badgeContent = colors.accent.onSolid,
        badgeRing = ring,
        groupRing = ring,
        groupOverlap = theme.spacing(steps = 2f),
        countIconSize = metrics.countIconSize,
    )
}

private fun textSizeOf(theme: Theme, size: AvatarSize): TextSize {
    if (size == AvatarSize.Sm) return theme.typography.scale.xs
    return theme.typography.scale.sm
}

private fun blendModeOf(theme: Theme): BlendMode {
    if (theme.isDark) return BlendMode.Lighten
    return BlendMode.Darken
}
