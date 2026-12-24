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

private const val FENCE: String = "---"
private const val COMMENT: String = "%%"

internal class DiagramSource private constructor(
    val title: String?,
    val description: String?,
    val lines: List<Statement>,
) {
    companion object {
        fun read(source: String): DiagramSource {
            val lines = linesOf(source)
            val end = headEnd(lines)
            val head = lines.take(end)
            val [names, body] = lines.drop(end).partition { line -> isName(line.text) }
            return DiagramSource(
                title = valueOf(lines = head, key = "title:") ?: valueOf(lines = names, key = "accTitle:"),
                description = valueOf(lines = names, key = "accDescr:"),
                lines = body,
            )
        }

        private fun linesOf(source: String): List<Statement> {
            var position = 0
            val lines = source.split('\n').map { line ->
                val whole = Statement(text = line, position = position)
                position += line.length + 1
                whole.part(start = 0, end = line.length)
            }
            return lines.filterNot { line -> line.text.isEmpty() || line.text.startsWith(COMMENT) }
        }

        private fun headEnd(lines: List<Statement>): Int {
            val isHead = lines.firstOrNull()?.text == FENCE
            val end = lines.drop(1).indexOfFirst { line -> line.text == FENCE }
            return (end + 2).takeIf { isHead && end >= 0 } ?: 0
        }

        private fun isName(text: String): Boolean = text.startsWith("accTitle:") || text.startsWith("accDescr:")

        private fun valueOf(lines: List<Statement>, key: String): String? {
            val line = lines.firstOrNull { line -> line.text.startsWith(key) } ?: return null
            val value = line.text.removePrefix(key)
            return value.trim().removeSurrounding("\"")
        }
    }
}
