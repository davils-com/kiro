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

package com.davils.kiro.ui.markdown.parser.internal.block

internal class FencedCodeNode(line: SourceLine, val fence: Fence) : BlockNode(line.start, line.number) {
    private val lines = mutableListOf<String>()
    private var isOpening: Boolean = true

    val code: String get() = lines.joinToString(separator = "\n")

    override val isText: Boolean = true

    override val isOpaque: Boolean = true

    override fun continues(cursor: LineCursor): Continuation {
        if (isEnd(cursor)) return Continuation.Finished
        var left = fence.indent
        while (left > 0 && cursor.isAtSpace()) {
            cursor.skipColumns(1)
            left -= 1
        }
        return Continuation.Matched
    }

    override fun add(line: String): Boolean {
        if (!isOpening) lines += line
        isOpening = false
        return false
    }

    private fun isEnd(cursor: LineCursor): Boolean {
        val rest = cursor.text.substring(cursor.next).trimEnd(' ', '\t')
        return !cursor.isIndented && rest.length >= fence.length && rest.all { character -> character == fence.mark }
    }
}
