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

package com.davils.kiro.ui.math.speech.internal

import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.math.texts.MathTexts

internal object SpokenSigns {
    const val PRIME: Int = 0x2032

    val Symbols: Map<Int, Message> = mapOf(
        '+'.code to MathTexts.symbol.plus,
        0x2212 to MathTexts.symbol.minus,
        0xB1 to MathTexts.symbol.plusMinus,
        0xD7 to MathTexts.symbol.times,
        0x22C5 to MathTexts.symbol.times,
        0xF7 to MathTexts.symbol.divided,
        '='.code to MathTexts.symbol.equal,
        0x2260 to MathTexts.symbol.unequal,
        '<'.code to MathTexts.symbol.less,
        '>'.code to MathTexts.symbol.greater,
        0x2264 to MathTexts.symbol.atMost,
        0x2265 to MathTexts.symbol.atLeast,
        0x2248 to MathTexts.symbol.about,
        0x221E to MathTexts.symbol.infinity,
        0x2211 to MathTexts.symbol.sum,
        0x220F to MathTexts.symbol.product,
        0x222B to MathTexts.symbol.integral,
        0x2202 to MathTexts.symbol.partial,
        0x2207 to MathTexts.symbol.nabla,
        0x2208 to MathTexts.symbol.element,
        0x2282 to MathTexts.symbol.subset,
        0x2192 to MathTexts.symbol.to,
        0x21D2 to MathTexts.symbol.implies,
        0x2200 to MathTexts.symbol.all,
        0x2203 to MathTexts.symbol.exists,
        PRIME to MathTexts.symbol.prime,
    )

    val Accents: Map<Int, Message> = mapOf(
        0x302 to MathTexts.accent.hat,
        0x303 to MathTexts.accent.tilde,
        0x304 to MathTexts.accent.bar,
        0x307 to MathTexts.accent.dot,
        0x308 to MathTexts.accent.twoDots,
        0x20D7 to MathTexts.accent.vector,
    )
}
