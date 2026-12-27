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

import com.davils.kiro.ui.markdown.Limits

private const val OUTER: Int = 2

internal class OpenBlocks(start: Int, private val definitions: Definitions, val cells: CellBudget) {
    private val path = ArrayDeque<BlockNode>(listOf(DocumentNode(start)))
    private var matched: Int = 1
    private var countBefore: Int = 0
    private var isGoingOn: Boolean = false
    private var parts: Int = 0

    var line: SourceLine = SourceLine(text = "", start = start, end = start, number = 0)
        private set

    var previous: SourceLine = line
        private set

    val root: BlockNode get() = path.first()

    val container: BlockNode get() = path[matched - 1]

    val tip: BlockNode get() = path.last()

    val isDeep: Boolean get() = path.size > Limits.DEPTH

    val hasUnmatched: Boolean get() = matched < path.size

    private val isAtEdge: Boolean
        get() {
            val limit = Limits.BLOCKS.takeIf { matched <= OUTER } ?: (2 * Limits.BLOCKS)
            return hasUnmatched && parts >= limit
        }

    fun match(next: SourceLine, cursor: LineCursor): Continuation {
        previous = line
        line = next
        matched = 1
        val begin = cursor.mark()
        var result = Continuation.Matched
        while (matched < path.size && result == Continuation.Matched) {
            result = path[matched].continues(cursor)
            if (result == Continuation.Matched) matched += 1
        }
        if (result == Continuation.Unmatched && isAtEdge) {
            matched = 1
            cursor.reset(begin)
        }
        countBefore = root.children.size
        isGoingOn = tip is ParagraphNode || matched > 1
        val quoted = path.take(matched).dropLastWhile { node -> node !is QuoteNode }
        quoted.forEach { node -> node.reach(next) }
        if (result == Continuation.Finished) finish()
        return result
    }

    fun closeUnmatched() {
        while (hasUnmatched) closeTip()
    }

    fun open(node: BlockNode) {
        closeUnmatched()
        while (!tip.holds(node)) closeTip()
        parts = (parts + 1).takeIf { path.size > 1 } ?: 0
        tip.adopt(node)
        path.addLast(node)
        matched = path.size
        reach()
    }

    fun replaceTip(node: BlockNode) {
        val _ = path.removeLast()
        tip.abandonLast()
        tip.adopt(node)
        path.addLast(node)
        matched = path.size
        reach()
    }

    fun openTable(paragraph: ParagraphNode, table: TableNode) {
        if (paragraph.size == 1) return replaceTip(table)
        paragraph.giveLast(table)
        open(table)
    }

    fun openFootnote(label: String) {
        definitions.addFootnote(label)
        open(FootnoteNode(line = line, label = label))
    }

    fun textOf(paragraph: ParagraphNode): String {
        paragraph.close(definitions)
        return paragraph.text
    }

    fun write(text: String, target: BlockNode) {
        val isDone = target.add(text)
        if (text.isNotBlank()) reach()
        if (isDone) closeTip()
    }

    fun closeAll() {
        while (path.size > 1) closeTip()
    }

    fun settled(end: Int): Int {
        val nodes = root.children
        val isUnfinished = line.end >= end
        val isUndecided = isUnfinished && isGoingOn && nodes.size > countBefore
        val count = nodes.size - (2.takeIf { isUndecided } ?: 1)
        val isBound = nodes.getOrNull(count)?.isBound == true
        return (count - (1.takeIf { isBound } ?: 0)).coerceAtLeast(0)
    }

    private fun finish() {
        while (path.size > matched + 1) closeTip()
        reach()
        closeTip()
    }

    private fun reach() {
        path.forEach { node -> node.reach(line) }
    }

    private fun closeTip() {
        path.removeLast().close(definitions)
        matched = matched.coerceAtMost(path.size)
    }
}
