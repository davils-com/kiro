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

internal class Cursor(private val statement: Statement) {
    val text: String get() = statement.text

    var index: Int = 0
        private set

    val position: Int get() = statement.position + index

    val isAtEnd: Boolean get() = index >= text.length

    fun startsWith(mark: String): Boolean = text.startsWith(mark, startIndex = index)

    fun peek(offset: Int = 0): Char? = text.getOrNull(index + offset)

    fun moveTo(index: Int) {
        this.index = index
    }

    fun skipSpaces() {
        while (peek()?.isWhitespace() == true) index++
    }

    fun take(mark: String): Boolean {
        val isThere = startsWith(mark)
        if (isThere) index += mark.length
        return isThere
    }

    fun run(char: Char): Int {
        val start = index
        while (peek() == char) index++
        return index - start
    }

    fun takeWhile(isPart: Cursor.(Char) -> Boolean): String {
        val start = index
        while (peek()?.let { char -> isPart(char) } == true) index++
        return text.substring(startIndex = start, endIndex = index)
    }

    fun until(mark: String): String? {
        val end = text.indexOf(string = mark, startIndex = index)
        if (end < 0) return null
        val found = text.substring(startIndex = index, endIndex = end)
        index = end + mark.length
        return found
    }
}
