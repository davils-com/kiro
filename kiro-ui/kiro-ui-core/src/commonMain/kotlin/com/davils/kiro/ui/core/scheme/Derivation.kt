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

package com.davils.kiro.ui.core.scheme

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.core.color.AccentColors
import com.davils.kiro.ui.core.color.ChartColors
import com.davils.kiro.ui.core.color.Colors
import com.davils.kiro.ui.core.color.ContentColors
import com.davils.kiro.ui.core.color.FillColors
import com.davils.kiro.ui.core.color.StatusColor
import com.davils.kiro.ui.core.color.StatusColors
import com.davils.kiro.ui.core.color.StrokeColors
import com.davils.kiro.ui.core.color.SurfaceColors
import com.davils.kiro.ui.core.color.contrastTo
import com.davils.kiro.ui.core.color.mix
import com.davils.kiro.ui.core.color.roles
import com.davils.kiro.ui.core.color.toColor
import com.davils.kiro.ui.core.color.toOklch
import com.davils.kiro.ui.core.color.with

private const val DEFAULT_TEXT: Float = 0.45f
private const val FAINT_TEXT: Float = 0.25f
private const val FAINT_FILL_ALPHA: Float = 0.5f
private const val SOFT_FILL: Float = 0.09f
private const val HOVER_FILL: Float = 0.12f
private const val PRESSED_FILL: Float = 0.16f
private const val HAIRLINE_ALPHA: Float = 0.14f
private const val STRONG_STROKE: Float = 0.15f
private const val LIGHTNESS_STEP: Double = 0.01
private const val LIGHTNESS_STEPS: Int = 100

internal class Derivation(private val preset: Colors, private val isDark: Boolean) {
    private val amounts: DerivationAmounts = DerivationAmounts.of(isDark)

    fun colorsOf(base: (BaseColor) -> Color): Colors {
        val known = preset.roles()
        val own = derived { color -> known.getValue(color.role) }.roles()
        val wanted = derived(base).roles()
        return preset.with(wanted.filter { [role, color] -> color != own[role] })
    }

    private fun derived(base: (BaseColor) -> Color): Colors {
        val surface = surfaceOf(base)
        val content = contentOf(base)
        return preset.copy(
            surface = surface,
            content = content,
            accent = accentOf(base = base, surface = surface),
            fill = fillOf(surface = surface.raised, text = content.strong),
            stroke = strokeOf(base = base, surface = surface, content = content),
            status = statusOf(base = base, surface = surface),
            chart = chartOf(base(BaseColor.Accent)),
        )
    }

    private fun surfaceOf(base: (BaseColor) -> Color): SurfaceColors = SurfaceColors(
        canvas = base(BaseColor.Background),
        sunken = base(BaseColor.Sunken),
        raised = base(BaseColor.Surface),
        overlay = base(BaseColor.Surface),
    )

    private fun contentOf(base: (BaseColor) -> Color): ContentColors {
        val text = base(BaseColor.Text)
        val subtle = base(BaseColor.Subtle)
        return ContentColors(
            strong = text,
            default = text.mix(other = subtle, amount = DEFAULT_TEXT),
            subtle = subtle,
            faint = subtle.mix(other = base(BaseColor.Background), amount = FAINT_TEXT),
        )
    }

    private fun accentOf(base: (BaseColor) -> Color, surface: SurfaceColors): AccentColors {
        val solid = base(BaseColor.Accent)
        val soft = amounts.accentSoft.of(surface = surface.raised, color = solid)
        return AccentColors(
            solid = solid,
            onSolid = base(BaseColor.OnAccent),
            hover = solid.shifted(amounts.hover),
            pressed = solid.shifted(amounts.pressed),
            soft = soft,
            content = solid.readable(backs = surface.all() + soft, contrast = TEXT_CONTRAST),
        )
    }

    private fun fillOf(surface: Color, text: Color): FillColors {
        val soft = surface.mix(other = text, amount = SOFT_FILL)
        return FillColors(
            faint = soft.copy(alpha = FAINT_FILL_ALPHA),
            soft = soft,
            hover = surface.mix(other = text, amount = HOVER_FILL),
            pressed = surface.mix(other = text, amount = PRESSED_FILL),
        )
    }

    private fun strokeOf(base: (BaseColor) -> Color, surface: SurfaceColors, content: ContentColors): StrokeColors {
        val border = base(BaseColor.Border)
        val visible = content.faint.readable(backs = surface.all(), contrast = MARK_CONTRAST)
        return StrokeColors(
            hairline = content.strong.copy(alpha = HAIRLINE_ALPHA),
            default = border,
            strong = border.mix(other = content.strong, amount = STRONG_STROKE),
            field = visible,
            focus = visible,
        )
    }

    private fun statusOf(base: (BaseColor) -> Color, surface: SurfaceColors): StatusColors {
        val status = { color: BaseColor -> statusColorOf(color = base(color), surface = surface) }
        return StatusColors(
            info = status(BaseColor.Info),
            success = status(BaseColor.Success),
            warning = status(BaseColor.Warning),
            critical = status(BaseColor.Critical),
        )
    }

    private fun statusColorOf(color: Color, surface: SurfaceColors): StatusColor {
        val soft = amounts.statusSoft.of(surface = surface.raised, color = color)
        return StatusColor(
            solid = color,
            onSolid = listOf(Color.White, Color.Black).maxBy { text -> text.contrastTo(color) },
            soft = soft,
            content = color.readable(backs = surface.all() + soft, contrast = TEXT_CONTRAST),
            stroke = amounts.statusStroke.of(surface = surface.raised, color = color),
        )
    }

    private fun chartOf(accent: Color): ChartColors {
        val tint = accent.toOklch()
        val series = { color: Color ->
            val tone = color.toOklch()
            tone.copy(chroma = tone.chroma.coerceAtMost(tint.chroma), hue = tint.hue).toColor()
        }
        return ChartColors(
            first = series(preset.chart.first),
            second = series(preset.chart.second),
            third = series(preset.chart.third),
            fourth = series(preset.chart.fourth),
            fifth = series(preset.chart.fifth),
        )
    }

    private fun Color.shifted(amount: Double): Color {
        val tone = toOklch()
        val lightness = (tone.lightness + amount).coerceIn(0.0..1.0)
        return tone.copy(lightness = lightness).toColor()
    }

    private fun Color.readable(backs: List<Color>, contrast: Float): Color {
        val step = LIGHTNESS_STEP.takeIf { isDark } ?: -LIGHTNESS_STEP
        val tones = (0..LIGHTNESS_STEPS).asSequence().map { count -> shifted(step * count) }
        val extreme = Color.White.takeIf { isDark } ?: Color.Black
        return tones.firstOrNull { tone -> backs.all { back -> tone.contrastTo(back) >= contrast } } ?: extreme
    }

    private fun SurfaceColors.all(): List<Color> = listOf(canvas, raised, sunken, overlay)
}
