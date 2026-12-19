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

package com.davils.kiro.translation.core.tag.internal

private val LETTERS: CharRange = 'a'..'z'

private val DIGITS: CharRange = '0'..'9'

private val LANGUAGE_LENGTHS: IntRange = 2..8

private val EXTENSIBLE_LENGTHS: IntRange = 2..3

private val VARIANT_LENGTHS: IntRange = 5..8

private val EXTENSION_LENGTHS: IntRange = 2..8

private val PRIVATE_LENGTHS: IntRange = 1..8

private const val SCRIPT_LENGTH: Int = 4

private const val SHORT_LENGTH: Int = 3

private const val COUNTRY_LENGTH: Int = 2

internal object Subtags {
    fun isTagCharacter(character: Char): Boolean = character == '-' || isAlphanumeric(character.lowercaseChar())

    fun isLanguage(subtag: String): Boolean = subtag.length in LANGUAGE_LENGTHS && subtag.all(LETTERS::contains)

    fun isExtensible(language: String): Boolean = language.length in EXTENSIBLE_LENGTHS

    fun isExtendedLanguage(subtag: String): Boolean = subtag.length == SHORT_LENGTH && subtag.all(LETTERS::contains)

    fun isScript(subtag: String): Boolean = subtag.length == SCRIPT_LENGTH && subtag.all(LETTERS::contains)

    fun isRegion(subtag: String): Boolean {
        val isCountry = subtag.length == COUNTRY_LENGTH && subtag.all(LETTERS::contains)
        val isArea = subtag.length == SHORT_LENGTH && subtag.all(DIGITS::contains)
        return isCountry || isArea
    }

    fun isVariant(subtag: String): Boolean {
        val isShort = subtag.length == SCRIPT_LENGTH && subtag.first() in DIGITS
        return (isShort || subtag.length in VARIANT_LENGTHS) && subtag.all(::isAlphanumeric)
    }

    fun isSingleton(subtag: String): Boolean = subtag.length == 1 && subtag != "x" && subtag.all(::isAlphanumeric)

    fun isExtensionPart(subtag: String): Boolean = subtag.length in EXTENSION_LENGTHS && subtag.all(::isAlphanumeric)

    fun isPrivatePart(subtag: String): Boolean = subtag.length in PRIVATE_LENGTHS && subtag.all(::isAlphanumeric)

    private fun isAlphanumeric(character: Char): Boolean = character in LETTERS || character in DIGITS
}
