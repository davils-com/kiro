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

package com.davils.kiro.ui.diagram.mermaid.internal

internal class Statement(val text: String, val position: Int) {
    val word: String get() = text.substringBefore(' ')

    val rest: String get() = text.substringAfter(delimiter = ' ', missingDelimiterValue = "").trim()

    fun parts(): List<Statement> {
        val parts = mutableListOf<Statement>()
        var isQuoted = false
        var start = 0
        text.forEachIndexed { index, char ->
            if (char == '"') isQuoted = !isQuoted
            if (char == ';' && !isQuoted && !isEntity(index)) {
                parts += part(start = start, end = index)
                start = index + 1
            }
        }
        parts += part(start = start, end = text.length)
        return parts.filter { part -> part.text.isNotEmpty() }
    }

    fun part(start: Int, end: Int): Statement {
        val piece = text.substring(startIndex = start, endIndex = end)
        val lead = piece.length - piece.trimStart().length
        return Statement(text = piece.trim(), position = position + start + lead)
    }

    private fun isEntity(end: Int): Boolean {
        val before = text.substring(startIndex = 0, endIndex = end)
        val name = before.substringAfterLast(delimiter = '#', missingDelimiterValue = " ")
        return name.isNotEmpty() && name.all(Char::isLetterOrDigit)
    }
}
