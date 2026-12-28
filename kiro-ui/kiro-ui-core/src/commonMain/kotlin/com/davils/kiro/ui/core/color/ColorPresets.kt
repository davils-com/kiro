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

private const val HAIRLINE_ALPHA: Float = 0.14f
private const val FAINT_ALPHA: Float = 0.5f
private const val SCRIM_ALPHA: Float = 0.5f

internal object ColorPresets {
    private val brand = oklch(lightness = 0.539128, chroma = 0.287217, hue = 294.099)

    private val black = Color.Black

    private val white = Color.White

    private val onAccent = oklch(lightness = 0.977, chroma = 0.014, hue = 308.299)

    private val gold = oklch(lightness = 0.83, chroma = 0.17, hue = 86.0)

    private val chart = ChartColors(
        first = oklch(lightness = 0.827, chroma = 0.119, hue = 306.383),
        second = oklch(lightness = 0.627, chroma = 0.265, hue = 303.9),
        third = oklch(lightness = 0.558, chroma = 0.288, hue = 302.321),
        fourth = oklch(lightness = 0.496, chroma = 0.265, hue = 301.924),
        fifth = oklch(lightness = 0.438, chroma = 0.218, hue = 303.724),
    )

    val light: Colors by lazy {
        val strong = tinted(lightness = 0.145, chroma = 0.012)
        Colors(
            surface = SurfaceColors(
                canvas = tinted(lightness = 0.968, chroma = 0.004),
                sunken = tinted(lightness = 0.95, chroma = 0.005),
                raised = white,
                overlay = white,
            ),
            content = ContentColors(
                strong = strong,
                default = tinted(lightness = 0.3, chroma = 0.012),
                subtle = tinted(lightness = 0.44, chroma = 0.012),
                faint = tinted(lightness = 0.58, chroma = 0.01),
            ),
            accent = AccentColors(
                solid = oklch(lightness = 0.496, chroma = 0.265, hue = 301.924),
                onSolid = onAccent,
                hover = oklch(lightness = 0.46, chroma = 0.255, hue = 301.924),
                pressed = oklch(lightness = 0.42, chroma = 0.24, hue = 301.924),
                soft = oklch(lightness = 0.955, chroma = 0.03, hue = 303.0),
                content = oklch(lightness = 0.45, chroma = 0.25, hue = 301.924),
            ),
            fill = FillColors(
                faint = tinted(lightness = 0.915).copy(alpha = FAINT_ALPHA),
                soft = tinted(lightness = 0.915),
                hover = tinted(lightness = 0.9),
                pressed = tinted(lightness = 0.875),
            ),
            stroke = StrokeColors(
                hairline = strong.copy(alpha = HAIRLINE_ALPHA),
                default = tinted(lightness = 0.885),
                strong = tinted(lightness = 0.78),
                field = tinted(lightness = 0.58),
                focus = tinted(lightness = 0.5),
            ),
            status = StatusColors(
                info = StatusColor(
                    solid = oklch(lightness = 0.488, chroma = 0.243, hue = 264.376),
                    onSolid = white,
                    soft = oklch(lightness = 0.97, chroma = 0.014, hue = 254.604),
                    content = oklch(lightness = 0.488, chroma = 0.243, hue = 264.376),
                    stroke = oklch(lightness = 0.882, chroma = 0.059, hue = 254.128),
                ),
                success = StatusColor(
                    solid = oklch(lightness = 0.5, chroma = 0.15, hue = 150.069),
                    onSolid = white,
                    soft = oklch(lightness = 0.982, chroma = 0.018, hue = 155.826),
                    content = oklch(lightness = 0.47, chroma = 0.15, hue = 150.069),
                    stroke = oklch(lightness = 0.925, chroma = 0.084, hue = 155.995),
                ),
                warning = StatusColor(
                    solid = oklch(lightness = 0.55, chroma = 0.16, hue = 48.998),
                    onSolid = white,
                    soft = oklch(lightness = 0.987, chroma = 0.022, hue = 95.277),
                    content = oklch(lightness = 0.5, chroma = 0.15, hue = 48.998),
                    stroke = oklch(lightness = 0.924, chroma = 0.12, hue = 95.746),
                ),
                critical = StatusColor(
                    solid = oklch(lightness = 0.51, chroma = 0.22, hue = 27.325),
                    onSolid = white,
                    soft = oklch(lightness = 0.971, chroma = 0.013, hue = 17.38),
                    content = oklch(lightness = 0.51, chroma = 0.22, hue = 27.325),
                    stroke = oklch(lightness = 0.885, chroma = 0.062, hue = 18.334),
                ),
            ),
            scrim = black,
            scrimAlpha = SCRIM_ALPHA,
            shadow = black,
            knob = white,
            media = black,
            brand = brand,
            chart = chart,
            rating = RatingColors(
                fill = gold,
                outline = oklch(lightness = 0.6, chroma = 0.125, hue = 78.0),
            ),
        )
    }

    val dark: Colors by lazy {
        val strong = tinted(lightness = 0.985, chroma = 0.003)
        Colors(
            surface = SurfaceColors(
                canvas = tinted(lightness = 0.158, chroma = 0.008),
                sunken = tinted(lightness = 0.125, chroma = 0.008),
                raised = tinted(lightness = 0.205, chroma = 0.01),
                overlay = tinted(lightness = 0.205, chroma = 0.01),
            ),
            content = ContentColors(
                strong = strong,
                default = tinted(lightness = 0.87),
                subtle = tinted(lightness = 0.708, chroma = 0.01),
                faint = tinted(lightness = 0.58, chroma = 0.01),
            ),
            accent = AccentColors(
                solid = oklch(lightness = 0.54, chroma = 0.28, hue = 302.321),
                onSolid = onAccent,
                hover = oklch(lightness = 0.58, chroma = 0.27, hue = 302.321),
                pressed = oklch(lightness = 0.5, chroma = 0.27, hue = 302.321),
                soft = oklch(lightness = 0.3, chroma = 0.1, hue = 302.321),
                content = oklch(lightness = 0.78, chroma = 0.15, hue = 304.0),
            ),
            fill = FillColors(
                faint = tinted(lightness = 0.269, chroma = 0.01).copy(alpha = FAINT_ALPHA),
                soft = tinted(lightness = 0.269, chroma = 0.01),
                hover = tinted(lightness = 0.295, chroma = 0.01),
                pressed = tinted(lightness = 0.33, chroma = 0.01),
            ),
            stroke = StrokeColors(
                hairline = strong.copy(alpha = HAIRLINE_ALPHA),
                default = neutral(lightness = 1.0, alpha = 0.1),
                strong = neutral(lightness = 1.0, alpha = 0.2),
                field = neutral(lightness = 1.0, alpha = 0.36),
                focus = tinted(lightness = 0.58),
            ),
            status = StatusColors(
                info = StatusColor(
                    solid = oklch(lightness = 0.5, chroma = 0.2, hue = 262.0),
                    onSolid = white,
                    soft = oklch(lightness = 0.282, chroma = 0.091, hue = 267.935),
                    content = oklch(lightness = 0.707, chroma = 0.165, hue = 254.624),
                    stroke = oklch(lightness = 0.379, chroma = 0.146, hue = 265.522),
                ),
                success = StatusColor(
                    solid = oklch(lightness = 0.48, chroma = 0.13, hue = 151.0),
                    onSolid = white,
                    soft = oklch(lightness = 0.266, chroma = 0.065, hue = 152.934),
                    content = oklch(lightness = 0.792, chroma = 0.209, hue = 151.711),
                    stroke = oklch(lightness = 0.393, chroma = 0.095, hue = 152.535),
                ),
                warning = StatusColor(
                    solid = oklch(lightness = 0.5, chroma = 0.13, hue = 55.0),
                    onSolid = white,
                    soft = oklch(lightness = 0.279, chroma = 0.077, hue = 45.635),
                    content = oklch(lightness = 0.828, chroma = 0.189, hue = 84.429),
                    stroke = oklch(lightness = 0.414, chroma = 0.112, hue = 45.904),
                ),
                critical = StatusColor(
                    solid = oklch(lightness = 0.5, chroma = 0.2, hue = 26.0),
                    onSolid = white,
                    soft = oklch(lightness = 0.258, chroma = 0.092, hue = 26.042),
                    content = oklch(lightness = 0.704, chroma = 0.191, hue = 22.216),
                    stroke = oklch(lightness = 0.396, chroma = 0.141, hue = 25.723),
                ),
            ),
            scrim = black,
            scrimAlpha = SCRIM_ALPHA,
            shadow = black,
            knob = white,
            media = black,
            brand = brand,
            chart = chart,
            rating = RatingColors(fill = gold, outline = gold),
        )
    }
}
