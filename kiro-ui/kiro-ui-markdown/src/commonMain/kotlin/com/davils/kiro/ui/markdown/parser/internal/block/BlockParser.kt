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

import com.davils.kiro.ui.markdown.extension.BlockSyntax
import com.davils.kiro.ui.markdown.parser.MarkdownDialect

internal class BlockParser(syntaxes: List<BlockSyntax>, dialect: MarkdownDialect) {
    private val starts: List<BlockStart> = buildList {
        syntaxes.forEach { syntax -> add(CustomStart(syntax)) }
        if (dialect == MarkdownDialect.GitHub) add(FootnoteStart)
        add(QuoteStart)
        add(HeadingStart)
        add(FenceStart)
        add(HtmlStart)
        add(UnderlineStart)
        add(RuleStart)
        add(ListStart)
        add(IndentedCodeStart)
        if (dialect == MarkdownDialect.GitHub) add(TableStart)
    }

    fun parse(source: CharSequence, range: IntRange, definitions: Definitions, cells: Int): ParsedBlocks {
        val blocks = OpenBlocks(start = range.first, definitions = definitions, cells = CellBudget(cells))
        linesOf(source = source, range = range).forEach { line -> read(line = line, blocks = blocks) }
        blocks.closeAll()
        return ParsedBlocks(nodes = blocks.root.children, settled = blocks.settled(range.last + 1))
    }

    private fun read(line: SourceLine, blocks: OpenBlocks) {
        val cursor = LineCursor(line.text)
        if (blocks.match(next = line, cursor = cursor) == Continuation.Finished) return
        var isOpen = !blocks.container.isOpaque
        while (isOpen) isOpen = isStarted(cursor = cursor, blocks = blocks) && !blocks.container.isOpaque
        write(cursor = cursor, blocks = blocks)
    }

    private fun isStarted(cursor: LineCursor, blocks: OpenBlocks): Boolean =
        !cursor.isBlank && starts.any { start -> start.open(cursor = cursor, blocks = blocks) }

    private fun write(cursor: LineCursor, blocks: OpenBlocks) {
        val isLazy = blocks.hasUnmatched && !cursor.isBlank && blocks.tip is ParagraphNode
        if (!isLazy) blocks.closeUnmatched()
        val target = blocks.tip
        if (!target.isOpaque) cursor.skipIndent()
        when {
            target.isText -> blocks.write(text = cursor.rest(), target = target)
            !cursor.isBlank -> paragraph(cursor = cursor, blocks = blocks)
        }
    }

    private fun paragraph(cursor: LineCursor, blocks: OpenBlocks) {
        val node = ParagraphNode(blocks.line)
        blocks.open(node)
        blocks.write(text = cursor.rest(), target = node)
    }
}
