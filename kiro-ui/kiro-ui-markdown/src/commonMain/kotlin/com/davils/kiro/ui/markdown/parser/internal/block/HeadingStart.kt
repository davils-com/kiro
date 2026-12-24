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

private const val LEVELS: Int = 6
private const val MARK: Char = '#'

internal object HeadingStart : BlockStart {
    override fun open(cursor: LineCursor, blocks: OpenBlocks): Boolean {
        val line = cursor.text.substring(cursor.next)
        val level = line.takeWhile { character -> character == MARK }.length
        val isEnded = level == line.length || isSpace(line[level])
        if (cursor.isIndented || level !in 1..LEVELS || !isEnded) return false
        val source = blocks.line
        val node = HeadingNode(
            start = source.start,
            firstLine = source.number,
            level = level,
            text = contentOf(line.substring(level)),
        )
        cursor.skip(cursor.text.length)
        blocks.open(node)
        return true
    }

    private fun contentOf(line: String): String {
        val text = line.trim(' ', '\t')
        val open = text.trimEnd(MARK)
        val isClosed = open.isEmpty() || isSpace(open.last())
        return open.trimEnd(' ', '\t').takeIf { isClosed } ?: text
    }
}
