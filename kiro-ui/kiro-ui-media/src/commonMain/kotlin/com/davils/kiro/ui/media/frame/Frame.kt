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

package com.davils.kiro.ui.media.frame

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.media.Framed

private val variants: Map<FrameVariant, (Theme, FrameStyle) -> FrameStyle> = mapOf(
    FrameVariant.Default to { _, style -> style },
    FrameVariant.Stacked to ::stacked,
)

/**
 * A bordered container that frames media or panels: an optional [FrameHeader] with a title and a description, one or
 * several [FramePanel]s and an optional [FrameFooter].
 *
 * The frame draws its border over its parts and clips them to its shape, so a picture in a panel never covers a
 * corner.
 *
 * @param modifier the modifier of the frame.
 * @param variant how the frame holds its parts.
 * @param style the look of the frame and of its parts.
 * @param content the parts of the frame, from top to bottom.
 * @since 1.0.0
 */
@Composable
public fun Frame(
    modifier: Modifier = Modifier,
    variant: FrameVariant = FrameVariant.Default,
    style: FrameStyle = frameStyle(variant),
    content: @Composable FrameScope.() -> Unit,
) {
    Framed(shape = style.shape, color = style.container, border = style.border, modifier = modifier) {
        CompositionLocalProvider(LocalContentColor provides style.content) {
            Column(
                modifier = Modifier.padding(style.padding),
                verticalArrangement = Arrangement.spacedBy(style.gap),
            ) { FrameScopeImpl(style = style).content() }
        }
    }
}

internal fun defaultFrameStyle(theme: Theme, variant: FrameVariant): FrameStyle {
    val shaped = requireNotNull(variants[variant]) { "No default style for the frame variant $variant." }
    val colors = theme.colors
    val scale = theme.typography.scale
    val hairline = Border(width = theme.borders.thin, color = colors.stroke.default)
    val base = FrameStyle(
        shape = theme.radii.shape(theme.radii.xl),
        container = colors.surface.sunken,
        border = hairline,
        content = colors.content.default,
        padding = theme.spacing(steps = 1.5f),
        gap = theme.spacing(steps = 1.5f),
        headerContainer = Color.Transparent,
        headerPadding = theme.spacing(steps = 2.5f),
        headerGap = theme.spacing(steps = 0.5f),
        titleStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.SemiBold),
        titleColor = colors.content.strong,
        descriptionStyle = theme.textStyleOf(size = scale.sm),
        descriptionColor = colors.content.subtle,
        panelShape = theme.radii.shape(theme.radii.md),
        panelContainer = colors.surface.raised,
        panelBorder = hairline,
        panelPadding = theme.spacing(steps = 4f),
        footerContainer = Color.Transparent,
        footerPadding = theme.spacing(steps = 2.5f),
        footerGap = theme.spacing(steps = 2f),
        footerStyle = theme.textStyleOf(size = scale.sm),
        footerColor = colors.content.subtle,
    )
    return shaped(theme, base)
}

private fun stacked(theme: Theme, style: FrameStyle): FrameStyle = style.copy(
    container = theme.colors.stroke.default,
    padding = Dp.Hairline,
    gap = theme.borders.thin,
    headerContainer = theme.colors.surface.sunken,
    headerPadding = theme.spacing(steps = 4f),
    panelShape = RectangleShape,
    panelBorder = Border(width = Dp.Hairline, color = Color.Transparent),
    footerContainer = theme.colors.surface.sunken,
    footerPadding = theme.spacing(steps = 4f),
)
