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
import androidx.compose.ui.graphics.luminance

private const val HALF: Float = 0.5f

private const val SELECTED: Float = 0.3f

internal fun matching(colors: Colors): TerminalColors {
    val content = colors.content
    val floor = colors.surface.canvas
    val isDark = floor.luminance() < content.strong.luminance()
    val greys = darkGreys(colors).takeIf { isDark } ?: lightGreys(colors)
    val hues = huesOf(colors)
    return TerminalColors(
        background = floor,
        foreground = content.strong,
        cursor = content.strong,
        cursorText = floor,
        selection = floor.mix(other = colors.accent.solid, amount = SELECTED),
        selectionText = content.strong,
        ansi = listOf(greys.black) + hues + greys.white + greys.brightBlack + hues + greys.brightWhite,
    )
}

private fun huesOf(colors: Colors): List<Color> = with(colors.status) {
    listOf(
        critical.content,
        success.content,
        warning.content,
        info.content,
        colors.accent.content,
        info.content.mix(other = success.content, amount = HALF),
    )
}

private fun darkGreys(colors: Colors): TerminalGreys = TerminalGreys(
    black = colors.fill.pressed,
    white = colors.content.default,
    brightBlack = colors.content.faint,
    brightWhite = colors.content.strong,
)

private fun lightGreys(colors: Colors): TerminalGreys = TerminalGreys(
    black = colors.content.strong,
    white = colors.content.faint,
    brightBlack = colors.content.subtle,
    brightWhite = colors.fill.pressed,
)
