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

internal class IndentedCodeNode(line: SourceLine) : BlockNode(start = line.start, firstLine = line.number) {
    private val lines = mutableListOf<String>()

    val code: String get() = lines.dropLastWhile { line -> line.isBlank() }.joinToString(separator = "\n")

    override val isText: Boolean = true

    override val isOpaque: Boolean = true

    override fun continues(cursor: LineCursor): Continuation {
        if (!cursor.isIndented && !cursor.isBlank) return Continuation.Unmatched
        enter(cursor)
        return Continuation.Matched
    }

    override fun add(line: String): Boolean {
        lines += line
        return false
    }

    companion object {
        private const val INDENT: Int = 4

        fun enter(cursor: LineCursor) {
            if (cursor.isIndented) return cursor.skipColumns(INDENT)
            cursor.skipIndent()
        }
    }
}
