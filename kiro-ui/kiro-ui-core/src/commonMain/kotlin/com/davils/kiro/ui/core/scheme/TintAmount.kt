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
import com.davils.kiro.ui.core.color.toColor
import com.davils.kiro.ui.core.color.toOklch

internal class TintAmount(private val lightness: Double, private val chroma: Double) {
    fun of(surface: Color, color: Color): Color {
        val from = surface.toOklch().lightness
        val tint = color.toOklch()
        val tinted = tint.copy(
            lightness = from + (tint.lightness - from) * lightness,
            chroma = tint.chroma * chroma,
            alpha = 1.0,
        )
        return tinted.toColor()
    }
}
