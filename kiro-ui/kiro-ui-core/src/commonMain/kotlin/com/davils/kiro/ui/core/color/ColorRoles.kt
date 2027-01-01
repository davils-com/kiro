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

package com.davils.kiro.ui.core.color

import androidx.compose.ui.graphics.Color

/**
 * Returns the color of every role.
 *
 * @return the colors by their roles, complete and in the order of [ColorRole].
 * @since 1.0.0
 */
public fun Colors.roles(): Map<ColorRole, Color> = mapOf(
    ColorRole.SurfaceCanvas to surface.canvas,
    ColorRole.SurfaceSunken to surface.sunken,
    ColorRole.SurfaceRaised to surface.raised,
    ColorRole.SurfaceOverlay to surface.overlay,
    ColorRole.ContentStrong to content.strong,
    ColorRole.ContentDefault to content.default,
    ColorRole.ContentSubtle to content.subtle,
    ColorRole.ContentFaint to content.faint,
    ColorRole.AccentSolid to accent.solid,
    ColorRole.AccentOnSolid to accent.onSolid,
    ColorRole.AccentHover to accent.hover,
    ColorRole.AccentPressed to accent.pressed,
    ColorRole.AccentSoft to accent.soft,
    ColorRole.AccentContent to accent.content,
    ColorRole.FillFaint to fill.faint,
    ColorRole.FillSoft to fill.soft,
    ColorRole.FillHover to fill.hover,
    ColorRole.FillPressed to fill.pressed,
    ColorRole.StrokeHairline to stroke.hairline,
    ColorRole.StrokeDefault to stroke.default,
    ColorRole.StrokeStrong to stroke.strong,
    ColorRole.StrokeField to stroke.field,
    ColorRole.StrokeFocus to stroke.focus,
    ColorRole.InfoSolid to status.info.solid,
    ColorRole.InfoOnSolid to status.info.onSolid,
    ColorRole.InfoSoft to status.info.soft,
    ColorRole.InfoContent to status.info.content,
    ColorRole.InfoStroke to status.info.stroke,
    ColorRole.SuccessSolid to status.success.solid,
    ColorRole.SuccessOnSolid to status.success.onSolid,
    ColorRole.SuccessSoft to status.success.soft,
    ColorRole.SuccessContent to status.success.content,
    ColorRole.SuccessStroke to status.success.stroke,
    ColorRole.WarningSolid to status.warning.solid,
    ColorRole.WarningOnSolid to status.warning.onSolid,
    ColorRole.WarningSoft to status.warning.soft,
    ColorRole.WarningContent to status.warning.content,
    ColorRole.WarningStroke to status.warning.stroke,
    ColorRole.CriticalSolid to status.critical.solid,
    ColorRole.CriticalOnSolid to status.critical.onSolid,
    ColorRole.CriticalSoft to status.critical.soft,
    ColorRole.CriticalContent to status.critical.content,
    ColorRole.CriticalStroke to status.critical.stroke,
    ColorRole.Scrim to scrim,
    ColorRole.Shadow to shadow,
    ColorRole.Knob to knob,
    ColorRole.Media to media,
    ColorRole.Brand to brand,
    ColorRole.ChartFirst to chart.first,
    ColorRole.ChartSecond to chart.second,
    ColorRole.ChartThird to chart.third,
    ColorRole.ChartFourth to chart.fourth,
    ColorRole.ChartFifth to chart.fifth,
    ColorRole.RatingFill to rating.fill,
    ColorRole.RatingOutline to rating.outline,
)

/**
 * Returns a copy of these colors with single roles replaced.
 *
 * @param roles the new colors by their roles; a role that is missing keeps its color.
 * @return the copy, or these colors when [roles] is empty.
 * @since 1.0.0
 */
public fun Colors.with(roles: Map<ColorRole, Color>): Colors {
    if (roles.isEmpty()) return this
    val all = roles() + roles
    val color = { role: ColorRole -> all.getValue(role) }
    return copy(
        surface = surfaceOf(color),
        content = contentOf(color),
        accent = accentOf(color),
        fill = fillOf(color),
        stroke = strokeOf(color),
        status = statusOf(color),
        scrim = color(ColorRole.Scrim),
        shadow = color(ColorRole.Shadow),
        knob = color(ColorRole.Knob),
        media = color(ColorRole.Media),
        brand = color(ColorRole.Brand),
        chart = chartOf(color),
        rating = RatingColors(fill = color(ColorRole.RatingFill), outline = color(ColorRole.RatingOutline)),
    )
}

private fun surfaceOf(color: (ColorRole) -> Color): SurfaceColors = SurfaceColors(
    canvas = color(ColorRole.SurfaceCanvas),
    sunken = color(ColorRole.SurfaceSunken),
    raised = color(ColorRole.SurfaceRaised),
    overlay = color(ColorRole.SurfaceOverlay),
)

private fun contentOf(color: (ColorRole) -> Color): ContentColors = ContentColors(
    strong = color(ColorRole.ContentStrong),
    default = color(ColorRole.ContentDefault),
    subtle = color(ColorRole.ContentSubtle),
    faint = color(ColorRole.ContentFaint),
)

private fun accentOf(color: (ColorRole) -> Color): AccentColors = AccentColors(
    solid = color(ColorRole.AccentSolid),
    onSolid = color(ColorRole.AccentOnSolid),
    hover = color(ColorRole.AccentHover),
    pressed = color(ColorRole.AccentPressed),
    soft = color(ColorRole.AccentSoft),
    content = color(ColorRole.AccentContent),
)

private fun fillOf(color: (ColorRole) -> Color): FillColors = FillColors(
    faint = color(ColorRole.FillFaint),
    soft = color(ColorRole.FillSoft),
    hover = color(ColorRole.FillHover),
    pressed = color(ColorRole.FillPressed),
)

private fun strokeOf(color: (ColorRole) -> Color): StrokeColors = StrokeColors(
    hairline = color(ColorRole.StrokeHairline),
    default = color(ColorRole.StrokeDefault),
    strong = color(ColorRole.StrokeStrong),
    field = color(ColorRole.StrokeField),
    focus = color(ColorRole.StrokeFocus),
)

private fun chartOf(color: (ColorRole) -> Color): ChartColors = ChartColors(
    first = color(ColorRole.ChartFirst),
    second = color(ColorRole.ChartSecond),
    third = color(ColorRole.ChartThird),
    fourth = color(ColorRole.ChartFourth),
    fifth = color(ColorRole.ChartFifth),
)

private fun statusOf(color: (ColorRole) -> Color): StatusColors = StatusColors(
    info = StatusColor(
        solid = color(ColorRole.InfoSolid),
        onSolid = color(ColorRole.InfoOnSolid),
        soft = color(ColorRole.InfoSoft),
        content = color(ColorRole.InfoContent),
        stroke = color(ColorRole.InfoStroke),
    ),
    success = StatusColor(
        solid = color(ColorRole.SuccessSolid),
        onSolid = color(ColorRole.SuccessOnSolid),
        soft = color(ColorRole.SuccessSoft),
        content = color(ColorRole.SuccessContent),
        stroke = color(ColorRole.SuccessStroke),
    ),
    warning = StatusColor(
        solid = color(ColorRole.WarningSolid),
        onSolid = color(ColorRole.WarningOnSolid),
        soft = color(ColorRole.WarningSoft),
        content = color(ColorRole.WarningContent),
        stroke = color(ColorRole.WarningStroke),
    ),
    critical = StatusColor(
        solid = color(ColorRole.CriticalSolid),
        onSolid = color(ColorRole.CriticalOnSolid),
        soft = color(ColorRole.CriticalSoft),
        content = color(ColorRole.CriticalContent),
        stroke = color(ColorRole.CriticalStroke),
    ),
)
