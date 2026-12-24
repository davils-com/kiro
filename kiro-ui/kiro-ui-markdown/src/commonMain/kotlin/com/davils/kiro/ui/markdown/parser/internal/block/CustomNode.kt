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

import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.SourceRange
import com.davils.kiro.ui.markdown.extension.BlockProgress
import com.davils.kiro.ui.markdown.extension.BlockReader
import com.davils.kore.core.failure.isolated

internal class CustomNode(line: SourceLine, private val reader: BlockReader) : BlockNode(line.start, line.number) {
    private val lines = mutableListOf<String>()

    val source: String get() = lines.joinToString(separator = "\n")

    var block: MarkdownBlock? = null
        private set

    override val isText: Boolean = true

    override val isOpaque: Boolean = true

    override fun continues(cursor: LineCursor): Continuation {
        val line = cursor.rest()
        val progress = isolated { reader.read(line) }.getOrDefault(BlockProgress.Refuse)
        if (progress == BlockProgress.End) lines += line
        return when (progress) {
            BlockProgress.Continue -> Continuation.Matched
            BlockProgress.End -> Continuation.Finished
            BlockProgress.Refuse -> Continuation.Unmatched
        }
    }

    override fun add(line: String): Boolean {
        lines += line
        return false
    }

    override fun close(definitions: Definitions) {
        val range = SourceRange(start = start, end = end)
        block = isolated { reader.close(source = source, range = range) }.getOrNull()
    }
}
