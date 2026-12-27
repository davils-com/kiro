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

package com.davils.kiro.ui.math.layout.internal

import com.davils.kiro.ui.math.tex.internal.MathLevel

internal class MathStyle(val level: MathLevel, val isCramped: Boolean = false) {
    val isDisplay: Boolean get() = level == MathLevel.Display

    val scale: Float
        get() = when (level) {
            MathLevel.Display, MathLevel.Text -> 1f
            MathLevel.Script -> GlyphBook.constant(MathConstant.ScriptPercentScaleDown)
            MathLevel.SmallScript -> GlyphBook.constant(MathConstant.ScriptScriptPercentScaleDown)
        }

    val isScript: Boolean get() = level == MathLevel.Script || level == MathLevel.SmallScript

    fun of(constant: MathConstant): Float = GlyphBook.constant(constant) * scale

    fun of(display: MathConstant, text: MathConstant): Float = of(display.takeIf { isDisplay } ?: text)

    fun at(level: MathLevel): MathStyle = MathStyle(level = level, isCramped = isCramped)

    fun cramped(): MathStyle = MathStyle(level = level, isCramped = true)

    fun above(): MathStyle = MathStyle(level = level.scripts, isCramped = isCramped)

    fun below(): MathStyle = MathStyle(level = level.scripts, isCramped = true)

    fun numerator(): MathStyle = MathStyle(level = level.fraction, isCramped = isCramped)

    fun denominator(): MathStyle = MathStyle(level = level.fraction, isCramped = true)
}
