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

private const val TINT_HUE: Double = 290.0

internal fun neutral(lightness: Double, alpha: Double = 1.0): Color =
    oklch(lightness = lightness, chroma = 0.0, hue = 0.0, alpha = alpha)

internal fun tinted(lightness: Double, chroma: Double = 0.006, alpha: Double = 1.0): Color =
    oklch(lightness = lightness, chroma = chroma, hue = TINT_HUE, alpha = alpha)
