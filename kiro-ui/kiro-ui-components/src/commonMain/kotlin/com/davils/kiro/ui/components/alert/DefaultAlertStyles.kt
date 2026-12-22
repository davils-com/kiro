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

package com.davils.kiro.ui.components.alert

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.StatusColor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border

private val colorsByVariant: Map<AlertVariant, (Theme) -> AlertColors> = mapOf(
    AlertVariant.Default to { theme ->
        AlertColors(
            content = theme.colors.content.strong,
            description = theme.colors.content.subtle,
            container = theme.colors.surface.raised,
            border = theme.colors.stroke.default,
        )
    },
    AlertVariant.Destructive to { theme ->
        val destructive = theme.colors.status.critical.content
        AlertColors(
            content = destructive,
            description = destructive,
            container = theme.colors.surface.raised,
            border = theme.colors.stroke.default,
        )
    },
    AlertVariant.Info to { theme -> statusColorsOf(theme.colors.status.info) },
    AlertVariant.Success to { theme -> statusColorsOf(theme.colors.status.success) },
    AlertVariant.Warning to { theme -> statusColorsOf(theme.colors.status.warning) },
)

private fun statusColorsOf(status: StatusColor): AlertColors = AlertColors(
    content = status.content,
    description = status.content,
    container = status.soft,
    border = status.stroke,
)

internal fun defaultAlertStyle(theme: Theme, variant: AlertVariant): AlertStyle {
    val colorsOf = requireNotNull(colorsByVariant[variant]) { "No default style for the alert variant $variant." }
    val colors = colorsOf(theme)
    val text = theme.typography.scale.sm
    val inset = theme.spacing(steps = 2f)
    val hairGap = theme.spacing(steps = 0.5f)
    return AlertStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        container = colors.container,
        content = colors.content,
        border = Border(width = theme.borders.thin, color = colors.border),
        horizontalPadding = theme.spacing(steps = 2.5f),
        verticalPadding = inset,
        gap = hairGap,
        iconGap = inset,
        iconSize = theme.sizes.md.icon,
        iconOffset = hairGap,
        textStyle = theme.textStyleOf(size = text),
        titleStyle = theme.textStyleOf(size = text, weight = FontWeight.Medium),
        descriptionStyle = theme.textStyleOf(size = text),
        descriptionColor = colors.description,
        actionInset = inset,
        actionGap = inset,
        contentMinWidth = theme.spacing(steps = 40f),
    )
}
