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

private const val SIGN: Char = '¤'

private const val SPACE: String = "\u00A0"

private val UNSPACED: Set<CharCategory> = setOf(
    CharCategory.CURRENCY_SYMBOL,
    CharCategory.MATH_SYMBOL,
    CharCategory.MODIFIER_SYMBOL,
    CharCategory.OTHER_SYMBOL,
    CharCategory.SPACE_SEPARATOR,
)

internal class CurrencyText(private val symbol: String) {
    fun prefix(affix: String): String {
        val text = affix.replace(oldValue = SIGN.toString(), newValue = symbol)
        val isTouching = affix.endsWith(SIGN) && isSpaced(symbol.last())
        return text + SPACE.takeIf { isTouching }.orEmpty()
    }

    fun suffix(affix: String): String {
        val text = affix.replace(oldValue = SIGN.toString(), newValue = symbol)
        val isTouching = affix.startsWith(SIGN) && isSpaced(symbol.first())
        return SPACE.takeIf { isTouching }.orEmpty() + text
    }

    private fun isSpaced(character: Char): Boolean = character.category !in UNSPACED
}
