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

package com.davils.kiro.ui.components.tagsinput

internal class TagEditor(private val options: TagsInputOptions) {
    fun isSplit(text: String, before: String): Boolean = text.count(::isDelimiter) > before.count(::isDelimiter)

    fun joined(pieces: List<String>): String = pieces.joinToString(separator = "${options.delimiter}")

    fun pieces(text: String): List<String> {
        val parts = text.split(options.delimiter, '\n', '\r')
        return parts.map(String::trim).filter(String::isNotEmpty)
    }

    fun merged(tags: List<String>, pieces: List<String>): Pair<List<String>, List<String>> {
        val taken = tags.toMutableList()
        val refused = pieces.filterNot { piece -> take(tags = taken, piece = piece) }
        return taken.toList() to refused
    }

    fun stepped(highlighted: Int?, count: Int, isForward: Boolean): Int? {
        val back = ((highlighted ?: count) - 1).coerceAtLeast(minimumValue = 0)
        val forth = highlighted?.let { index -> (index + 1).takeIf { next -> next < count } }
        val next = forth.takeIf { isForward } ?: back.takeUnless { isForward }
        return next.takeIf { count > 0 }
    }

    fun afterRemoval(index: Int, count: Int): Int? = minOf(a = index, b = count - 2).takeIf { next -> next >= 0 }

    private fun isDelimiter(sign: Char): Boolean = sign == options.delimiter || sign == '\n' || sign == '\r'

    private fun take(tags: MutableList<String>, piece: String): Boolean {
        val isTaken = piece !in tags && tags.size < options.max && options.validate(piece)
        if (isTaken) tags += piece
        return isTaken
    }
}
