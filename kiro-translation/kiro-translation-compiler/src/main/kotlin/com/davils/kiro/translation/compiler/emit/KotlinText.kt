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

package com.davils.kiro.translation.compiler.emit

private const val HEXADECIMAL: Int = 16

private const val CHUNK: Int = 16_000

private const val WIDTH: Int = 4

internal object KotlinText {
    private val escapes: Map<Char, String> =
        mapOf('\\' to "\\\\", '"' to "\\\"", '$' to "\\$", '\n' to "\\n", '\t' to "\\t")

    private val marks: Map<String, String> =
        mapOf("*/" to "*&#47;", "/*" to "&#47;*", "@" to "&#64;", "[" to "\\[", "]" to "\\]")

    private val hidden: Set<CharCategory> = setOf(
        CharCategory.CONTROL,
        CharCategory.FORMAT,
        CharCategory.SURROGATE,
        CharCategory.LINE_SEPARATOR,
        CharCategory.PARAGRAPH_SEPARATOR,
        CharCategory.SPACE_SEPARATOR,
        CharCategory.PRIVATE_USE,
        CharCategory.UNASSIGNED,
    )

    fun literal(text: String): String = "\"${escaped(text)}\""

    fun chunks(text: String): List<String> = text.chunked(CHUNK).map(::literal)

    fun comment(text: String): String {
        val safe = text.filterNot { character -> character.category in hidden && character != ' ' }
        return marks.entries.fold(safe) { shown, (mark, entity) -> shown.replace(oldValue = mark, newValue = entity) }
    }

    private fun escaped(text: String): String = buildString {
        text.forEach { character -> append(escapes[character] ?: shown(character)) }
    }

    private fun shown(character: Char): String {
        val isPlain = character == ' ' || character.category !in hidden
        val code = character.code.toString(HEXADECIMAL)
        return character.toString().takeIf { isPlain } ?: "\\u${code.padStart(WIDTH, '0')}"
    }
}
