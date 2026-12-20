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

package com.davils.kiro.ui.window.accessibility.windows.internal

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.accessibility.SystemPalette
import java.awt.SystemColor

private const val PERCENT: Float = 100f

private val percents: IntRange = 100..225

internal fun windowsPreferencesOf(
    isContrastHigh: Boolean,
    isAnimated: Boolean?,
    textPercent: Int?,
    color: (SystemColor) -> Int,
): AccessibilityPreferences {
    val percent = textPercent?.takeIf { found -> found in percents } ?: percents.first
    return AccessibilityPreferences(
        contrast = Contrast.High.takeIf { isContrastHigh } ?: Contrast.Standard,
        isMotionReduced = isAnimated == false,
        textScale = percent / PERCENT,
        palette = paletteOf(color).takeIf { isContrastHigh },
    )
}

private fun paletteOf(color: (SystemColor) -> Int): SystemPalette = SystemPalette(
    background = Color(color(SystemColor.window)),
    foreground = Color(color(SystemColor.windowText)),
    control = Color(color(SystemColor.control)),
    controlForeground = Color(color(SystemColor.controlText)),
    highlight = Color(color(SystemColor.textHighlight)),
    highlightForeground = Color(color(SystemColor.textHighlightText)),
    disabledForeground = Color(color(SystemColor.textInactiveText)),
)
