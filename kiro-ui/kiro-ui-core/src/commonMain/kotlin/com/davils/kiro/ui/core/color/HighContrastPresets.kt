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

private const val SURFACE_CHROMA: Double = 0.02

internal object HighContrastPresets {
    private val black = Color.Black

    private val white = Color.White

    val light: Colors by lazy {
        val raised = neutral(lightness = 0.955)
        val subdued = neutral(lightness = 0.38)
        val line = neutral(lightness = 0.45)
        val primary = oklch(lightness = 0.4, chroma = 0.21, hue = 302.0)
        val error = oklch(lightness = 0.4, chroma = 0.16, hue = 27.0)
        ColorPresets.light.copy(
            foreground = black,
            cardForeground = black,
            popoverForeground = black,
            primary = primary,
            primaryForeground = white,
            secondary = raised,
            secondaryForeground = black,
            muted = raised,
            mutedForeground = subdued,
            accent = neutral(lightness = 0.9),
            accentForeground = black,
            destructive = error,
            border = line,
            input = line,
            ring = black,
            line = line,
            chart = ChartColors(
                first = oklch(lightness = 0.4, chroma = 0.21, hue = 302.0),
                second = oklch(lightness = 0.42, chroma = 0.1, hue = 150.0),
                third = oklch(lightness = 0.45, chroma = 0.12, hue = 49.0),
                fourth = oklch(lightness = 0.42, chroma = 0.2, hue = 264.0),
                fifth = oklch(lightness = 0.42, chroma = 0.16, hue = 27.0),
            ),
            sidebar = SidebarColors(
                background = white,
                foreground = black,
                primary = primary,
                primaryForeground = white,
                accent = neutral(lightness = 0.9),
                accentForeground = black,
                border = line,
                ring = black,
            ),
            status = StatusColors(
                info = statusOf(lightness = 0.4, chroma = 0.2, hue = 264.0, surface = 0.97),
                success = statusOf(lightness = 0.38, chroma = 0.1, hue = 150.0, surface = 0.97),
                warning = statusOf(lightness = 0.4, chroma = 0.1, hue = 49.0, surface = 0.97),
                error = statusOf(lightness = 0.4, chroma = 0.16, hue = 27.0, surface = 0.97),
            ),
        )
    }

    val dark: Colors by lazy {
        val raised = neutral(lightness = 0.269)
        val line = neutral(lightness = 0.7)
        val primary = oklch(lightness = 0.827, chroma = 0.119, hue = 306.383)
        ColorPresets.dark.copy(
            background = black,
            foreground = white,
            card = black,
            cardForeground = white,
            popover = black,
            popoverForeground = white,
            primary = primary,
            primaryForeground = black,
            secondary = raised,
            secondaryForeground = white,
            muted = raised,
            mutedForeground = neutral(lightness = 0.87),
            accent = neutral(lightness = 0.35),
            accentForeground = white,
            destructive = oklch(lightness = 0.82, chroma = 0.1, hue = 27.0),
            border = line,
            input = line,
            ring = white,
            line = line,
            chart = ChartColors(
                first = primary,
                second = oklch(lightness = 0.82, chroma = 0.16, hue = 150.0),
                third = oklch(lightness = 0.84, chroma = 0.15, hue = 84.0),
                fourth = oklch(lightness = 0.8, chroma = 0.1, hue = 254.0),
                fifth = oklch(lightness = 0.82, chroma = 0.1, hue = 27.0),
            ),
            sidebar = SidebarColors(
                background = black,
                foreground = white,
                primary = primary,
                primaryForeground = black,
                accent = neutral(lightness = 0.35),
                accentForeground = white,
                border = line,
                ring = white,
            ),
            status = StatusColors(
                info = statusOf(lightness = 0.82, chroma = 0.1, hue = 254.0, surface = 0.2),
                success = statusOf(lightness = 0.82, chroma = 0.16, hue = 150.0, surface = 0.2),
                warning = statusOf(lightness = 0.84, chroma = 0.15, hue = 84.0, surface = 0.2),
                error = statusOf(lightness = 0.82, chroma = 0.1, hue = 27.0, surface = 0.2),
            ),
        )
    }

    private fun statusOf(lightness: Double, chroma: Double, hue: Double, surface: Double): StatusColor {
        val foreground = oklch(lightness = lightness, chroma = chroma, hue = hue)
        return StatusColor(
            foreground = foreground,
            surface = oklch(lightness = surface, chroma = SURFACE_CHROMA, hue = hue),
            border = foreground,
        )
    }
}
