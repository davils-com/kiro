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

private const val ESCAPE: Char = '\\'
private const val ENTITY: Char = '&'

internal fun unescaped(text: String): String {
    if (text.none { character -> character == ESCAPE || character == ENTITY }) return text
    return buildString {
        var index = 0
        while (index < text.length) {
            val escaped = text.getOrNull(index + 1).takeIf { isEscapeAt(text = text, index = index) }
            val entity = Entities.at(text = text, start = index)
            append(escaped?.toString() ?: entity?.value ?: text[index].toString())
            index = index.plus(2).takeIf { escaped != null } ?: entity?.end ?: index.inc()
        }
    }
}

internal fun normalized(label: String): String {
    val words = label.split(' ', '\t', '\n').filter { word -> word.isNotEmpty() }
    val name = words.joinToString(separator = " ")
    return name.lowercase().uppercase()
}

private fun isEscapeAt(text: String, index: Int): Boolean =
    text[index] == ESCAPE && text.getOrNull(index + 1)?.let(::isAsciiPunctuation) == true
