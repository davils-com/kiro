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

package com.davils.kiro.platform.web.drive.internal.windows

internal class JsonText(private val text: String) {
    private var place: Int = 0

    fun read(): Any? {
        val value = value(0)
        skipSpaces()
        check(place == text.length) { "There is something after the end" }
        return value
    }

    private fun value(depth: Int): Any? {
        check(depth < DEEPEST) { "The answer is nested too deeply" }
        skipSpaces()
        val reader = readers[text.getOrNull(place)]
        return reader?.invoke(this, depth) ?: plain()
    }

    private fun fields(depth: Int): Map<String, Any?> {
        val fields = mutableMapOf<String, Any?>()
        while (hasNext(end = '}', isFirst = fields.isEmpty())) {
            skipSpaces()
            val name = string()
            skipSpaces()
            expect(':')
            fields[name] = value(depth + 1)
        }
        return fields
    }

    private fun items(depth: Int): List<Any?> {
        val items = mutableListOf<Any?>()
        while (hasNext(end = ']', isFirst = items.isEmpty())) items += value(depth + 1)
        return items
    }

    private fun hasNext(end: Char, isFirst: Boolean): Boolean {
        if (isFirst) place += 1
        skipSpaces()
        val isEnd = text.getOrNull(place) == end
        if (isEnd) place += 1
        if (!isEnd && !isFirst) expect(',')
        return !isEnd
    }

    private fun string(): String {
        expect('"')
        val written = StringBuilder()
        while (true) {
            val letter = next()
            if (letter == '"') return written.toString()
            val _ = written.append(letter.takeUnless { it == '\\' } ?: escaped())
        }
    }

    private fun escaped(): Char {
        val letter = next()
        if (letter != 'u') return checkNotNull(escapes[letter]) { "There is no such escape" }
        val digits = text.substring(startIndex = place, endIndex = place + HEX)
        place += HEX
        return digits.hexToInt().toChar()
    }

    private fun plain(): Any? {
        val start = place
        while (text.getOrNull(place)?.let { letter -> letter.isLetterOrDigit() || letter in "+-." } == true) place += 1
        val word = text.substring(startIndex = start, endIndex = place)
        check(word.isNotEmpty()) { "There is no value" }
        return word.takeUnless(words::containsKey)?.toDouble() ?: words[word]
    }

    private fun next(): Char = text[place++]

    private fun expect(letter: Char) {
        check(next() == letter) { "There is no '$letter'" }
    }

    private fun skipSpaces() {
        while (text.getOrNull(place)?.isWhitespace() == true) place += 1
    }

    private companion object {
        const val DEEPEST: Int = 32
        const val HEX: Int = 4
        val escapes: Map<Char, Char> = mapOf(
            '"' to '"',
            '\\' to '\\',
            '/' to '/',
            'b' to '\b',
            'f' to '\u000C',
            'n' to '\n',
            'r' to '\r',
            't' to '\t',
        )
        val words: Map<String, Any?> = mapOf("true" to true, "false" to false, "null" to null)
        val readers: Map<Char, JsonText.(Int) -> Any?> = mapOf(
            '{' to { depth -> fields(depth) },
            '[' to { depth -> items(depth) },
            '"' to { string() },
        )
    }
}
