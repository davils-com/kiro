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

import com.davils.kiro.ui.core.accessibility.SystemPalette

internal fun colorsOf(palette: SystemPalette, base: Colors): Colors {
    val text = palette.foreground
    val status = StatusColor(
        solid = palette.highlight,
        onSolid = palette.highlightForeground,
        soft = palette.background,
        content = text,
        stroke = text,
    )
    return base.copy(
        surface = SurfaceColors(
            canvas = palette.background,
            sunken = palette.background,
            raised = palette.background,
            overlay = palette.background,
        ),
        content = ContentColors(strong = text, default = text, subtle = text, faint = palette.disabledForeground),
        accent = AccentColors(
            solid = palette.highlight,
            onSolid = palette.highlightForeground,
            hover = palette.highlight,
            pressed = palette.highlight,
            soft = palette.background,
            content = text,
        ),
        fill = FillColors(
            faint = palette.background,
            soft = palette.background,
            hover = palette.background,
            pressed = palette.background,
        ),
        stroke = StrokeColors(hairline = text, default = text, strong = text, field = text, focus = palette.highlight),
        status = StatusColors(info = status, success = status, warning = status, critical = status),
        knob = text,
        media = palette.background,
        brand = text,
        chart = ChartColors(first = text, second = text, third = text, fourth = text, fifth = text),
        rating = RatingColors(fill = text, outline = text),
    )
}
