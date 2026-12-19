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

package com.davils.kiro.translation.core.number.internal

import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.SignDisplay

private const val MINUS: String = "-"

internal class SignedPattern(pattern: String) {
    private val parts: List<String> = pattern.split(';')

    val positive: NumberPattern = NumberPattern.parse(parts.first())

    private val implicit: String = MINUS + parts.first()

    private val negative: NumberPattern = NumberPattern.parse(parts.getOrNull(1) ?: implicit)

    private val plus: NumberPattern by lazy {
        val isSigned = MINUS in negative.prefix + negative.suffix
        val source = parts.getOrNull(1)?.takeIf { isSigned } ?: implicit
        NumberPattern.parse(source.replace(oldValue = MINUS, newValue = "+"))
    }

    fun patternOf(number: Decimal, sign: SignDisplay): NumberPattern = when (signOf(number, sign)) {
        Sign.None -> positive
        Sign.Minus -> negative
        Sign.Plus -> plus
    }

    private fun signOf(number: Decimal, sign: SignDisplay): Sign {
        val shown = Sign.Minus.takeIf { number.isNegative } ?: Sign.Plus
        val isVisible = when (sign) {
            SignDisplay.Auto -> number.isNegative
            SignDisplay.Always -> true
            SignDisplay.ExceptZero -> !number.isZero
            SignDisplay.Negative -> number.isNegative && !number.isZero
            SignDisplay.Never -> false
        }
        return shown.takeIf { isVisible } ?: Sign.None
    }

    private enum class Sign {
        None,
        Minus,
        Plus,
    }
}
