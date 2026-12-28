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

private const val SOFT_CHROMA: Double = 0.02

internal object HighContrastPresets {
    private val black = Color.Black

    private val white = Color.White

    val light: Colors by lazy {
        val raised = neutral(lightness = 0.955)
        val line = neutral(lightness = 0.45)
        val accent = oklch(lightness = 0.4, chroma = 0.21, hue = 302.0)
        ColorPresets.light.copy(
            surface = SurfaceColors(canvas = white, sunken = raised, raised = white, overlay = white),
            content = ContentColors(
                strong = black,
                default = black,
                subtle = neutral(lightness = 0.38),
                faint = neutral(lightness = 0.45),
            ),
            accent = AccentColors(
                solid = accent,
                onSolid = white,
                hover = oklch(lightness = 0.34, chroma = 0.2, hue = 302.0),
                pressed = oklch(lightness = 0.3, chroma = 0.18, hue = 302.0),
                soft = raised,
                content = accent,
            ),
            fill = FillColors(
                faint = raised,
                soft = raised,
                hover = neutral(lightness = 0.9),
                pressed = neutral(lightness = 0.85),
            ),
            stroke = StrokeColors(hairline = line, default = line, strong = black, field = line, focus = black),
            status = StatusColors(
                info = statusOf(lightness = 0.4, chroma = 0.2, hue = 264.0, soft = 0.97, onSolid = white),
                success = statusOf(lightness = 0.38, chroma = 0.1, hue = 150.0, soft = 0.97, onSolid = white),
                warning = statusOf(lightness = 0.4, chroma = 0.1, hue = 49.0, soft = 0.97, onSolid = white),
                critical = statusOf(lightness = 0.4, chroma = 0.16, hue = 27.0, soft = 0.97, onSolid = white),
            ),
            chart = ChartColors(
                first = oklch(lightness = 0.4, chroma = 0.21, hue = 302.0),
                second = oklch(lightness = 0.42, chroma = 0.1, hue = 150.0),
                third = oklch(lightness = 0.45, chroma = 0.12, hue = 49.0),
                fourth = oklch(lightness = 0.42, chroma = 0.2, hue = 264.0),
                fifth = oklch(lightness = 0.42, chroma = 0.16, hue = 27.0),
            ),
            rating = ColorPresets.light.rating.copy(outline = black),
        )
    }

    val dark: Colors by lazy {
        val raised = neutral(lightness = 0.269)
        val line = neutral(lightness = 0.7)
        val accent = oklch(lightness = 0.827, chroma = 0.119, hue = 306.383)
        ColorPresets.dark.copy(
            surface = SurfaceColors(canvas = black, sunken = black, raised = black, overlay = black),
            content = ContentColors(
                strong = white,
                default = white,
                subtle = neutral(lightness = 0.87),
                faint = line,
            ),
            accent = AccentColors(
                solid = accent,
                onSolid = black,
                hover = oklch(lightness = 0.88, chroma = 0.09, hue = 306.383),
                pressed = oklch(lightness = 0.92, chroma = 0.06, hue = 306.383),
                soft = raised,
                content = accent,
            ),
            fill = FillColors(
                faint = raised,
                soft = raised,
                hover = neutral(lightness = 0.35),
                pressed = neutral(lightness = 0.42),
            ),
            stroke = StrokeColors(hairline = line, default = line, strong = white, field = line, focus = white),
            status = StatusColors(
                info = statusOf(lightness = 0.82, chroma = 0.1, hue = 254.0, soft = 0.2, onSolid = black),
                success = statusOf(lightness = 0.82, chroma = 0.16, hue = 150.0, soft = 0.2, onSolid = black),
                warning = statusOf(lightness = 0.84, chroma = 0.15, hue = 84.0, soft = 0.2, onSolid = black),
                critical = statusOf(lightness = 0.82, chroma = 0.1, hue = 27.0, soft = 0.2, onSolid = black),
            ),
            chart = ChartColors(
                first = accent,
                second = oklch(lightness = 0.82, chroma = 0.16, hue = 150.0),
                third = oklch(lightness = 0.84, chroma = 0.15, hue = 84.0),
                fourth = oklch(lightness = 0.8, chroma = 0.1, hue = 254.0),
                fifth = oklch(lightness = 0.82, chroma = 0.1, hue = 27.0),
            ),
        )
    }

    private fun statusOf(lightness: Double, chroma: Double, hue: Double, soft: Double, onSolid: Color): StatusColor {
        val content = oklch(lightness = lightness, chroma = chroma, hue = hue)
        return StatusColor(
            solid = content,
            onSolid = onSolid,
            soft = oklch(lightness = soft, chroma = SOFT_CHROMA, hue = hue),
            content = content,
            stroke = content,
        )
    }
}
