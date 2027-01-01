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

import com.davils.kiro.ui.core.color.ColorRole
import com.davils.kiro.ui.core.color.Colors
import com.davils.kiro.ui.core.color.contrastTo
import com.davils.kiro.ui.core.color.roles

internal const val TEXT_CONTRAST: Float = 4.5f

internal const val MARK_CONTRAST: Float = 3f

private val surfaces: List<ColorRole> = listOf(
    ColorRole.SurfaceCanvas,
    ColorRole.SurfaceRaised,
    ColorRole.SurfaceSunken,
    ColorRole.SurfaceOverlay,
)

private val fills: List<ColorRole> = listOf(ColorRole.FillSoft, ColorRole.FillHover)

private val texts: Map<ColorRole, List<ColorRole>> = mapOf(
    ColorRole.ContentStrong to surfaces + fills + ColorRole.FillPressed,
    ColorRole.ContentDefault to surfaces,
    ColorRole.ContentSubtle to surfaces + fills,
    ColorRole.AccentContent to surfaces + ColorRole.AccentSoft,
    ColorRole.AccentOnSolid to listOf(ColorRole.AccentSolid, ColorRole.AccentHover, ColorRole.AccentPressed),
    ColorRole.InfoContent to surfaces + ColorRole.InfoSoft,
    ColorRole.InfoOnSolid to listOf(ColorRole.InfoSolid),
    ColorRole.SuccessContent to surfaces + ColorRole.SuccessSoft,
    ColorRole.SuccessOnSolid to listOf(ColorRole.SuccessSolid),
    ColorRole.WarningContent to surfaces + ColorRole.WarningSoft,
    ColorRole.WarningOnSolid to listOf(ColorRole.WarningSolid),
    ColorRole.CriticalContent to surfaces + ColorRole.CriticalSoft,
    ColorRole.CriticalOnSolid to listOf(ColorRole.CriticalSolid),
)

private val marks: Map<ColorRole, List<ColorRole>> = mapOf(
    ColorRole.StrokeField to listOf(ColorRole.SurfaceCanvas, ColorRole.SurfaceRaised),
    ColorRole.StrokeFocus to listOf(ColorRole.SurfaceCanvas, ColorRole.SurfaceRaised),
)

internal fun weaknessesOf(colors: Colors): List<WeakContrast> =
    weakOf(colors = colors, pairs = texts, required = TEXT_CONTRAST) +
        weakOf(colors = colors, pairs = marks, required = MARK_CONTRAST)

private fun weakOf(colors: Colors, pairs: Map<ColorRole, List<ColorRole>>, required: Float): List<WeakContrast> {
    val roles = colors.roles()
    val measured = pairs.flatMap { [front, backs] ->
        backs.map { back ->
            val contrast = roles.getValue(front).contrastTo(roles.getValue(back))
            WeakContrast(front = front, back = back, contrast = contrast, required = required)
        }
    }
    return measured.filter { pair -> pair.contrast < required }
}
