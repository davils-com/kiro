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

package com.davils.kiro.translation.compiler.type

import com.davils.kiro.translation.compiler.Limits

private val KEYWORDS: Set<String> = setOf(
    "as", "break", "class", "continue", "do", "else", "false", "for", "fun", "if", "in", "interface", "is", "null",
    "object", "package", "return", "super", "this", "throw", "true", "try", "typealias", "typeof", "val", "var", "when",
    "while",
)

internal object KotlinNames {
    fun isKey(key: String): Boolean {
        val isLetter = key.firstOrNull()?.let(::isLetter) == true
        val isWord = key.length <= Limits.MAX_KEY_LENGTH && key.all(::isPart)
        return isLetter && isWord && key.last() !in "-_"
    }

    fun isPackage(name: String): Boolean = name.split('.').all(::isIdentifier)

    fun isIdentifier(name: String): Boolean {
        val isWord = name.all { character -> character.isLetterOrDigit() || character == '_' }
        val isNamed = name.any(Char::isLetterOrDigit) && !name.first().isDigit()
        return isWord && isNamed && name !in KEYWORDS
    }

    fun camel(key: String): String {
        val parts = key.split('-', '_').filter(String::isNotEmpty)
        val rest = parts.drop(1).joinToString("") { part -> part.replaceFirstChar(Char::uppercaseChar) }
        return parts.first().replaceFirstChar(Char::lowercaseChar) + rest
    }

    fun pascal(key: String): String = camel(key).replaceFirstChar(Char::uppercaseChar)

    fun number(value: Long): String = "Long.MIN_VALUE".takeIf { value == Long.MIN_VALUE } ?: "${value}L"

    fun escaped(name: String): String = "`$name`".takeIf { name in KEYWORDS } ?: name

    private fun isLetter(character: Char): Boolean = character in 'a'..'z' || character in 'A'..'Z'

    private fun isPart(character: Char): Boolean = isLetter(character) || character in '0'..'9' || character in "-_"
}
