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

internal class BracketMatch(val bracket: NodeBracket, val label: String, val end: Int) {
    companion object {
        fun at(cursor: Cursor): BracketMatch? {
            val open = NodeBracket.entries.filter { bracket -> cursor.startsWith(bracket.open) }
            val matches = open.mapNotNull { bracket -> match(cursor = cursor, bracket = bracket) }
            val longest = matches.maxOfOrNull { found -> found.bracket.open.length }
            val nearest = matches.filter { found -> found.bracket.open.length == longest }
            return nearest.minByOrNull { found -> found.end }
        }

        private fun match(cursor: Cursor, bracket: NodeBracket): BracketMatch? {
            val text = cursor.text
            val from = cursor.index + bracket.open.length
            val first = (from..<text.length).firstOrNull { index -> !text[index].isWhitespace() }
            val quote = first?.takeIf { index -> text[index] == '"' }
            val behind = quote?.let { index -> text.indexOf(char = '"', startIndex = index + 1) } ?: from
            val end = text.indexOf(string = bracket.close, startIndex = maxOf(a = behind, b = from))
            if (end < 0) return null
            val label = text.substring(startIndex = from, endIndex = end)
            return BracketMatch(bracket = bracket, label = Labels.clean(label), end = end + bracket.close.length)
        }
    }
}
