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

internal object UnderlineStart : BlockStart {
    override fun open(cursor: LineCursor, blocks: OpenBlocks): Boolean {
        val paragraph = blocks.container as? ParagraphNode
        val level = levelOf(cursor.text.substring(cursor.next).trimEnd(' ', '\t'))
        val text = paragraph?.takeIf { level != null && !cursor.isIndented }?.let(blocks::textOf)
        if (paragraph == null || level == null || text.isNullOrBlank()) return false
        val node = HeadingNode(start = paragraph.start, firstLine = paragraph.firstLine, level = level, text = text)
        blocks.replaceTip(node)
        cursor.skip(cursor.text.length)
        return true
    }

    private fun levelOf(line: String): Int? {
        val isFirst = line.isNotEmpty() && line.all { character -> character == '=' }
        val isSecond = line.isNotEmpty() && line.all { character -> character == '-' }
        return 1.takeIf { isFirst } ?: 2.takeIf { isSecond }
    }
}
