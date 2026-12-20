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
    val status = StatusColor(foreground = text, surface = palette.background, border = text)
    return base.copy(
        background = palette.background,
        foreground = text,
        card = palette.background,
        cardForeground = text,
        popover = palette.background,
        popoverForeground = text,
        primary = palette.highlight,
        primaryForeground = palette.highlightForeground,
        secondary = palette.control,
        secondaryForeground = palette.controlForeground,
        muted = palette.background,
        mutedForeground = text,
        accent = palette.highlight,
        accentForeground = palette.highlightForeground,
        destructive = text,
        border = text,
        input = text,
        ring = palette.highlight,
        brand = text,
        line = text,
        knob = text,
        chart = ChartColors(first = text, second = text, third = text, fourth = text, fifth = text),
        sidebar = SidebarColors(
            background = palette.background,
            foreground = text,
            primary = palette.highlight,
            primaryForeground = palette.highlightForeground,
            accent = palette.highlight,
            accentForeground = palette.highlightForeground,
            border = text,
            ring = palette.highlight,
        ),
        status = StatusColors(info = status, success = status, warning = status, error = status),
    )
}
