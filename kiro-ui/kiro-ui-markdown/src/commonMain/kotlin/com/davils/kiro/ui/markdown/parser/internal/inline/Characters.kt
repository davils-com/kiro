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

package com.davils.kiro.ui.markdown.parser.internal.inline

private const val FIRST_SYMBOL_PLANE: Char = '\uD83C'
private const val LAST_SYMBOL_PLANE: Char = '\uD83E'

private val SymbolCategories: Set<CharCategory> = setOf(
    CharCategory.CONNECTOR_PUNCTUATION,
    CharCategory.DASH_PUNCTUATION,
    CharCategory.START_PUNCTUATION,
    CharCategory.END_PUNCTUATION,
    CharCategory.INITIAL_QUOTE_PUNCTUATION,
    CharCategory.FINAL_QUOTE_PUNCTUATION,
    CharCategory.OTHER_PUNCTUATION,
    CharCategory.MATH_SYMBOL,
    CharCategory.CURRENCY_SYMBOL,
    CharCategory.MODIFIER_SYMBOL,
    CharCategory.OTHER_SYMBOL,
)

internal fun isAsciiPunctuation(character: Char): Boolean =
    character in '!'..'/' || character in ':'..'@' || character in '['..'`' || character in '{'..'~'

internal fun isPunctuation(character: Char): Boolean {
    val isEmoji = character in FIRST_SYMBOL_PLANE..LAST_SYMBOL_PLANE
    return isEmoji || character.category in SymbolCategories
}

internal fun isAsciiLetter(character: Char): Boolean = character in 'a'..'z' || character in 'A'..'Z'

internal fun isAsciiLetterOrDigit(character: Char): Boolean = isAsciiLetter(character) || character in '0'..'9'
