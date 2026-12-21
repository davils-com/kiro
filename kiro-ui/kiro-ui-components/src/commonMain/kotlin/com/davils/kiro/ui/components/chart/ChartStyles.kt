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

package com.davils.kiro.ui.components.chart

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

private const val HALF: Float = 0.5f
private const val BAND_PADDING: Float = 0.1f
private const val OUTER_RADIUS: Float = 0.8f
private const val ASPECT_VIDEO: Float = 16f / 9f
private const val ANIMATION_MILLIS: Int = 1500
private const val TABULAR: String = "tnum"

/**
 * Derives the style of the charts in a [ChartContainer] from the tokens of a theme.
 *
 * Register an implementation under [ChartStyleKey] in the components of a theme to change how every chart looks.
 *
 * @since 1.0.0
 */
public fun interface ChartStyles {
    /**
     * Returns the style of a chart for a theme.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of the chart.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ChartStyle

    /**
     * Holds the default [ChartStyles].
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default style of a chart, with the five chart colors of the theme as its palette.
         *
         * @since 1.0.0
         */
        public val Default: ChartStyles = ChartStyles(::defaultChartStyle)
    }
}

/**
 * Returns the style of a chart in the current theme, with the overrides of its components.
 *
 * @return the style of the chart.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun chartStyle(): ChartStyle = ChartStyleKey.current.resolve(theme)

internal fun defaultChartStyle(theme: Theme): ChartStyle {
    val colors = theme.colors
    val chart = colors.chart
    val xs = theme.textStyleOf(size = theme.typography.scale.xs)
    return ChartStyle(
        palette = listOf(chart.first, chart.second, chart.third, chart.fourth, chart.fifth),
        dashes = dashesOf(theme),
        textStyle = xs,
        tickColor = colors.content.subtle,
        labelColor = colors.content.strong,
        gridColor = colors.stroke.default.copy(alpha = HALF),
        polarGridColor = colors.stroke.default,
        cursorFill = colors.fill.soft,
        cursorLine = colors.stroke.default,
        trackColor = colors.fill.soft,
        tickMargin = theme.spacing(steps = 2f),
        margin = theme.spacing(steps = 1.25f),
        barGap = theme.spacing(steps = 1f),
        bandPadding = BAND_PADDING,
        dotRadius = theme.spacing(steps = 0.75f),
        activeDotRadius = theme.spacing(steps = 1f),
        outerRadius = OUTER_RADIUS,
        labelOffset = theme.spacing(steps = 5f),
        pointInset = theme.spacing(steps = 3f),
        aspectRatio = ASPECT_VIDEO,
        animationMillis = ANIMATION_MILLIS,
        animationEasing = theme.motion.easings.ease,
        tooltip = defaultTooltipStyle(theme),
        legend = defaultLegendStyle(theme),
    )
}

private fun dashesOf(theme: Theme): List<Dp> {
    if (theme.contrast != Contrast.High) return emptyList()
    return listOf(
        0.dp,
        theme.spacing(steps = 2f),
        theme.spacing(steps = 0.75f),
        theme.spacing(steps = 3.5f),
        theme.spacing(steps = 1.25f),
    )
}

private fun markShapeOf(theme: Theme): Shape = RoundedCornerShape(theme.spacing(steps = 0.5f))

private fun defaultLegendStyle(theme: Theme): ChartLegendStyle = ChartLegendStyle(
    gap = theme.spacing(steps = 4f),
    itemGap = theme.spacing(steps = 1.5f),
    swatchSize = theme.spacing(steps = 2f),
    swatchShape = markShapeOf(theme),
    spacing = theme.spacing(steps = 3f),
    iconSize = theme.sizes.xs.icon,
    iconColor = theme.colors.content.subtle,
    textStyle = theme.textStyleOf(size = theme.typography.scale.xs),
)

private fun defaultTooltipStyle(theme: Theme): ChartTooltipStyle {
    val colors = theme.colors
    val xs = theme.textStyleOf(size = theme.typography.scale.xs)
    val mono = theme.textStyleOf(
        size = theme.typography.scale.xs,
        weight = FontWeight.Medium,
        lineHeight = theme.typography.leading.none,
        family = theme.typography.families.mono,
    )
    val edge = theme.spacing(steps = 2.5f)
    val gap = theme.spacing(steps = 1.5f)
    return ChartTooltipStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        container = colors.surface.canvas,
        border = colors.stroke.default.copy(alpha = HALF),
        shadow = theme.shadows.xl,
        padding = PaddingValues(horizontal = edge, vertical = gap),
        gap = gap,
        minWidth = theme.spacing(steps = 32f),
        labelStyle = theme.textStyleOf(size = theme.typography.scale.xs, weight = FontWeight.Medium),
        nameStyle = xs.copy(lineHeight = theme.typography.leading.none),
        nameColor = colors.content.subtle,
        valueStyle = mono.copy(fontFeatureSettings = TABULAR),
        valueColor = colors.content.strong,
        indicatorSize = edge,
        lineWidth = theme.spacing(steps = 1f),
        dashWidth = theme.spacing(steps = 0.375f),
        indicatorShape = markShapeOf(theme),
        iconSize = edge,
        offset = edge,
    )
}

/**
 * The key of the styles of a chart in the components of a theme, with [ChartStyles.Default] as its default.
 *
 * @since 1.0.0
 */
public val ChartStyleKey: StyleKey<ChartStyles> = StyleKey(name = "chart") { _ -> ChartStyles.Default }
