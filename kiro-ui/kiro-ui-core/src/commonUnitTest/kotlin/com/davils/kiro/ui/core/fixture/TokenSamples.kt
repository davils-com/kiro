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

package com.davils.kiro.ui.core.fixture

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.core.IconTokens
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.SystemPalette
import com.davils.kiro.ui.core.color.ColorRole
import com.davils.kiro.ui.core.color.Colors
import com.davils.kiro.ui.core.color.Oklch
import com.davils.kiro.ui.core.color.TerminalColors
import com.davils.kiro.ui.core.elevation.ShadowLayer
import com.davils.kiro.ui.core.elevation.ShadowStrength
import com.davils.kiro.ui.core.elevation.Shadows
import com.davils.kiro.ui.core.focus.FocusRing
import com.davils.kiro.ui.core.motion.AmbientMotion
import com.davils.kiro.ui.core.motion.Durations
import com.davils.kiro.ui.core.motion.Easings
import com.davils.kiro.ui.core.motion.IndicatorMotion
import com.davils.kiro.ui.core.motion.MorphMotion
import com.davils.kiro.ui.core.motion.Motion
import com.davils.kiro.ui.core.motion.MotionSpring
import com.davils.kiro.ui.core.motion.MotionSprings
import com.davils.kiro.ui.core.motion.OverlayMotion
import com.davils.kiro.ui.core.motion.PressMotion
import com.davils.kiro.ui.core.motion.StaggerMotion
import com.davils.kiro.ui.core.scheme.BaseColor
import com.davils.kiro.ui.core.scheme.ColorScheme
import com.davils.kiro.ui.core.scheme.WeakContrast
import com.davils.kiro.ui.core.shape.Radii
import com.davils.kiro.ui.core.shape.RadiusFactors
import com.davils.kiro.ui.core.spacing.ControlDensity
import com.davils.kiro.ui.core.spacing.ControlSizes
import com.davils.kiro.ui.core.spacing.Spacing
import com.davils.kiro.ui.core.state.InteractionState
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.BorderWidths
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.core.typography.FontFamilies
import com.davils.kiro.ui.core.typography.Leading
import com.davils.kiro.ui.core.typography.TextScale
import com.davils.kiro.ui.core.typography.Tracking
import com.davils.kiro.ui.core.typography.Typography

private val defaults: Theme = Theme.light()

private val red: StateValue<Color> = StateValue(default = Color.Red)

internal fun tokenSamples(): List<TokenSample> = colorSamples() +
    schemeSamples() +
    roleSamples() +
    accessibilitySamples() +
    elevationSamples() +
    motionSamples() +
    sizeSamples() +
    shapeSamples() +
    stateSamples() +
    typographySamples()

private fun accessibilitySamples(): List<TokenSample> {
    val preferences = AccessibilityPreferences()
    val palette = SystemPalette(
        background = Color.Black,
        foreground = Color.White,
        control = Color.Black,
        controlForeground = Color.White,
        highlight = Color.Yellow,
        highlightForeground = Color.Black,
        disabledForeground = Color.Gray,
    )
    return listOf(
        TokenSample(
            name = "AccessibilityPreferences",
            value = preferences,
            copy = preferences.copy(),
            changed = preferences.copy(isMotionReduced = true),
        ),
        TokenSample(
            name = "SystemPalette",
            value = palette,
            copy = palette.copy(),
            changed = palette.copy(highlight = Color.Red),
        ),
    )
}

private fun colorSamples(): List<TokenSample> {
    val colors = Colors.light()
    val chart = colors.chart
    val status = colors.status
    val terminal = TerminalColors.of(colors)
    val oklch = Oklch(lightness = 1.0, chroma = 0.0, hue = 0.0)
    return listOf(
        TokenSample(
            name = "Colors",
            value = colors,
            copy = colors.copy(),
            changed = colors.copy(scrim = Color.Red),
        ),
        TokenSample(
            name = "ChartColors",
            value = chart,
            copy = chart.copy(),
            changed = chart.copy(first = Color.Red),
        ),
        TokenSample(
            name = "StatusColors",
            value = status,
            copy = status.copy(),
            changed = status.copy(info = status.critical),
        ),
        TokenSample(
            name = "StatusColor",
            value = status.info,
            copy = status.info.copy(),
            changed = status.info.copy(stroke = Color.Red),
        ),
        TokenSample(
            name = "TerminalColors",
            value = terminal,
            copy = terminal.copy(),
            changed = terminal.copy(cursor = Color.Red),
        ),
        TokenSample(
            name = "Oklch",
            value = oklch,
            copy = oklch.copy(),
            changed = oklch.copy(alpha = 0.0),
        ),
    )
}

private const val LARGE_TEXT: Float = 3f

private const val SMALL_TEXT: Float = 4.5f

private fun schemeSamples(): List<TokenSample> {
    val scheme = ColorScheme(name = "Meadow", isDark = true, base = mapOf(BaseColor.Accent to Color.Green))
    val weak = { required: Float ->
        WeakContrast(
            front = ColorRole.ContentStrong,
            back = ColorRole.SurfaceCanvas,
            contrast = 2f,
            required = required,
        )
    }
    return listOf(
        TokenSample(
            name = "ColorScheme",
            value = scheme,
            copy = scheme.copy(),
            changed = scheme.copy(isDark = false),
        ),
        TokenSample(
            name = "WeakContrast",
            value = weak(LARGE_TEXT),
            copy = weak(LARGE_TEXT),
            changed = weak(SMALL_TEXT),
        ),
    )
}

private fun roleSamples(): List<TokenSample> {
    val colors = Colors.light()
    return listOf(
        TokenSample(
            name = "SurfaceColors",
            value = colors.surface,
            copy = colors.surface.copy(),
            changed = colors.surface.copy(canvas = Color.Red),
        ),
        TokenSample(
            name = "ContentColors",
            value = colors.content,
            copy = colors.content.copy(),
            changed = colors.content.copy(strong = Color.Red),
        ),
        TokenSample(
            name = "AccentColors",
            value = colors.accent,
            copy = colors.accent.copy(),
            changed = colors.accent.copy(solid = Color.Red),
        ),
        TokenSample(
            name = "FillColors",
            value = colors.fill,
            copy = colors.fill.copy(),
            changed = colors.fill.copy(soft = Color.Red),
        ),
        TokenSample(
            name = "StrokeColors",
            value = colors.stroke,
            copy = colors.stroke.copy(),
            changed = colors.stroke.copy(focus = Color.Red),
        ),
    )
}

private fun elevationSamples(): List<TokenSample> {
    val layer = ShadowLayer(offsetY = defaults.borders.thin, blur = defaults.borders.thick, color = Color.Black)
    val shadows = Shadows.from(Color.Black)
    val strength = ShadowStrength()
    return listOf(
        TokenSample(
            name = "ShadowLayer",
            value = layer,
            copy = layer.copy(),
            changed = layer.copy(spread = defaults.borders.thick),
        ),
        TokenSample(
            name = "ShadowStrength",
            value = strength,
            copy = strength.copy(),
            changed = strength.copy(deep = strength.faint),
        ),
        TokenSample(
            name = "Shadows",
            value = shadows,
            copy = shadows.copy(),
            changed = shadows.copy(xs = shadows.xl),
        ),
        TokenSample(
            name = "FocusRing",
            value = FocusRing(),
            copy = FocusRing().copy(),
            changed = FocusRing().copy(width = defaults.borders.thin),
        ),
    )
}

private fun motionSamples(): List<TokenSample> {
    val spring = MotionSpring(dampingRatio = 1f, stiffness = 1f)
    val durations = Durations()
    return listOf(
        TokenSample(
            name = "AmbientMotion",
            value = AmbientMotion(),
            copy = AmbientMotion().copy(),
            changed = AmbientMotion().copy(speed = 0f),
        ),
        TokenSample(
            name = "Durations",
            value = durations,
            copy = durations.copy(),
            changed = durations.copy(long = durations.short),
        ),
        TokenSample(
            name = "Easings",
            value = Easings(),
            copy = Easings().copy(),
            changed = Easings().copy(enter = Easings().exit),
        ),
        TokenSample(
            name = "MotionSpring",
            value = spring,
            copy = spring.copy(),
            changed = spring.copy(stiffness = 0f),
        ),
        TokenSample(
            name = "MotionSprings",
            value = MotionSprings(),
            copy = MotionSprings().copy(),
            changed = MotionSprings().copy(effects = spring),
        ),
        TokenSample(
            name = "OverlayMotion",
            value = OverlayMotion(),
            copy = OverlayMotion().copy(),
            changed = OverlayMotion().copy(initialScale = 1f),
        ),
        TokenSample(
            name = "Motion",
            value = Motion(),
            copy = Motion().copy(),
            changed = Motion().copy(isReduced = true),
        ),
    )
}

private fun sizeSamples(): List<TokenSample> {
    val sizes = ControlSizes.from()
    return listOf(
        TokenSample(
            name = "ControlSizes",
            value = sizes,
            copy = sizes.copy(),
            changed = sizes.copy(md = sizes.lg),
        ),
        TokenSample(
            name = "ControlSize",
            value = sizes.md,
            copy = sizes.md.copy(),
            changed = sizes.md.copy(icon = sizes.xs.icon),
        ),
        TokenSample(
            name = "ControlDensity",
            value = ControlDensity.Regular,
            copy = ControlDensity.Regular.copy(),
            changed = ControlDensity.Regular.copy(scale = 2f),
        ),
        TokenSample(
            name = "PressMotion",
            value = PressMotion(),
            copy = PressMotion().copy(),
            changed = PressMotion().copy(scale = 1f),
        ),
        TokenSample(
            name = "IndicatorMotion",
            value = IndicatorMotion(),
            copy = IndicatorMotion().copy(),
            changed = IndicatorMotion().copy(leading = IndicatorMotion().trailing),
        ),
        TokenSample(
            name = "MorphMotion",
            value = MorphMotion(),
            copy = MorphMotion().copy(),
            changed = MorphMotion().copy(initialScale = 1f),
        ),
        TokenSample(
            name = "StaggerMotion",
            value = StaggerMotion(),
            copy = StaggerMotion().copy(),
            changed = StaggerMotion().copy(limit = 0),
        ),
    )
}

private fun shapeSamples(): List<TokenSample> {
    val radii = Radii.from()
    val factors = RadiusFactors()
    val borders = BorderWidths()
    val border = Border(width = borders.thin, color = Color.Red)
    return listOf(
        TokenSample(
            name = "Radii",
            value = radii,
            copy = radii.copy(),
            changed = radii.copy(sm = radii.xl4),
        ),
        TokenSample(
            name = "RadiusFactors",
            value = factors,
            copy = factors.copy(),
            changed = factors.copy(xl4 = factors.sm),
        ),
        TokenSample(
            name = "Spacing",
            value = Spacing(),
            copy = Spacing().copy(),
            changed = Spacing().copy(unit = borders.thin),
        ),
        TokenSample(
            name = "BorderWidths",
            value = borders,
            copy = borders.copy(),
            changed = borders.copy(thick = borders.thin),
        ),
        TokenSample(
            name = "Border",
            value = border,
            copy = border.copy(),
            changed = border.copy(width = borders.thick),
        ),
        TokenSample(
            name = "IconTokens",
            value = IconTokens(),
            copy = IconTokens().copy(),
            changed = IconTokens().copy(isNonScalingStroke = true),
        ),
    )
}

private fun stateSamples(): List<TokenSample> {
    val colors = StateColors(container = red, content = red, border = red, ring = red)
    val state = InteractionState()
    val value = StateValue(default = true)
    return listOf(
        TokenSample(
            name = "StateColors",
            value = colors,
            copy = colors.copy(),
            changed = colors.copy(ring = StateValue(default = Color.Blue)),
        ),
        TokenSample(
            name = "InteractionState",
            value = state,
            copy = state.copy(),
            changed = state.copy(isHovered = true),
        ),
        TokenSample(
            name = "StateValue",
            value = value,
            copy = value.copy(),
            changed = value.copy(hovered = false),
        ),
        TokenSample(
            name = "Theme",
            value = defaults,
            copy = defaults.copy(),
            changed = defaults.copy(isDark = true),
        ),
    )
}

private fun typographySamples(): List<TokenSample> {
    val scale = TextScale()
    val families = FontFamilies.System
    return listOf(
        TokenSample(
            name = "Leading",
            value = Leading(),
            copy = Leading().copy(),
            changed = Leading().copy(none = Leading().loose),
        ),
        TokenSample(
            name = "TextSize",
            value = scale.xs,
            copy = scale.xs.copy(),
            changed = scale.xs.copy(lineHeight = scale.xl9.lineHeight),
        ),
        TokenSample(
            name = "TextScale",
            value = scale,
            copy = scale.copy(),
            changed = scale.copy(xs = scale.xl9),
        ),
        TokenSample(
            name = "Tracking",
            value = Tracking(),
            copy = Tracking().copy(),
            changed = Tracking().copy(normal = Tracking().wide),
        ),
        TokenSample(
            name = "Typography",
            value = Typography(),
            copy = Typography().copy(),
            changed = Typography().copy(families = families),
        ),
        TokenSample(
            name = "FontFamilies",
            value = families,
            copy = families.copy(),
            changed = FontFamilies.Bundled,
        ),
    )
}
