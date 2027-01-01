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

internal class DerivationAmounts(
    val hover: Double,
    val pressed: Double,
    val accentSoft: TintAmount,
    val statusSoft: TintAmount,
    val statusStroke: TintAmount,
) {
    companion object {
        private val light: DerivationAmounts = DerivationAmounts(
            hover = -0.036,
            pressed = -0.076,
            accentSoft = TintAmount(lightness = 0.09, chroma = 0.12),
            statusSoft = TintAmount(lightness = 0.06, chroma = 0.1),
            statusStroke = TintAmount(lightness = 0.24, chroma = 0.35),
        )

        private val dark: DerivationAmounts = DerivationAmounts(
            hover = 0.04,
            pressed = -0.04,
            accentSoft = TintAmount(lightness = 0.2, chroma = 0.45),
            statusSoft = TintAmount(lightness = 0.14, chroma = 0.4),
            statusStroke = TintAmount(lightness = 0.36, chroma = 0.6),
        )

        fun of(isDark: Boolean): DerivationAmounts = dark.takeIf { isDark } ?: light
    }
}
