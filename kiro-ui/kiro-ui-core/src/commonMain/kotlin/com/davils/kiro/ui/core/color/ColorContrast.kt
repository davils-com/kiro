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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance

private const val GLARE: Float = 0.05f

/**
 * Returns how strongly this color stands out from the one behind it, as the WCAG measures it: `4.5` is enough for text
 * and `3` for the border of a control.
 *
 * @param back the color behind this one. A translucent color is taken as it looks over [back].
 * @return the contrast, from `1` for the same color to `21` for black on white.
 * @since 1.0.0
 */
public fun Color.contrastTo(back: Color): Float {
    val lights = listOf(compositeOver(back), back).map { color -> color.luminance() + GLARE }
    return lights.max() / lights.min()
}
