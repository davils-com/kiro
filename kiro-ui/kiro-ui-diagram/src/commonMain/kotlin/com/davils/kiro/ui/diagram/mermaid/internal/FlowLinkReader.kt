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

import com.davils.kiro.ui.diagram.Limits
import com.davils.kiro.ui.diagram.model.internal.FlowStroke
import com.davils.kiro.ui.diagram.model.internal.LinkEnd

private const val DOTTED_CLOSE: String = ".-"

internal class FlowLinkReader(private val problem: Problem) {
    fun read(cursor: Cursor): FlowStroke? {
        cursor.skipSpaces()
        val start = startOf(cursor)
        val family = LinkFamily.at(cursor) ?: return problem.unexpected(cursor.position)
        val stroke = strokeOf(cursor = cursor, family = family, start = start)
        cursor.skipSpaces()
        val label = labelBehind(cursor)
        return stroke?.let { found -> found.takeIf { label == null } ?: found.labeled(label.orEmpty()) }
    }

    private fun startOf(cursor: Cursor): LinkEnd {
        val end = cursor.peek()?.let { char -> Starts[char] }
        val isStart = end != null && LinkFamily.at(cursor = cursor, offset = 1) != null
        if (isStart) cursor.moveTo(cursor.index + 1)
        return end.takeIf { isStart } ?: LinkEnd.None
    }

    private fun strokeOf(cursor: Cursor, family: LinkFamily, start: LinkEnd): FlowStroke? {
        if (family == LinkFamily.Dotted) return dotted(cursor = cursor, start = start)
        val count = cursor.run(family.char)
        val end = endOf(cursor)
        val isClosed = end != LinkEnd.None || count > 2
        return stroke(family = family, start = start, end = end, count = count).takeIf { isClosed }
            ?: labeled(cursor = cursor, family = family, start = start)
    }

    private fun labeled(cursor: Cursor, family: LinkFamily, start: LinkEnd): FlowStroke? {
        val text = cursor.until(family.open) ?: return problem.incomplete(cursor.position)
        val count = family.open.length + cursor.run(family.char)
        val stroke = stroke(family = family, start = start, end = endOf(cursor), count = count)
        return stroke.labeled(Labels.clean(text))
    }

    private fun dotted(cursor: Cursor, start: LinkEnd): FlowStroke? {
        cursor.take("-")
        val dots = cursor.run('.')
        val isClosed = cursor.take("-")
        val text = "".takeIf { isClosed } ?: cursor.until(DOTTED_CLOSE) ?: return problem.incomplete(cursor.position)
        val trailing = text.length - text.trimEnd('.').length
        return FlowStroke(
            line = LinkFamily.Dotted.line,
            start = start,
            end = endOf(cursor),
            span = spanOf(maxOf(a = dots, b = trailing + 1)),
            label = Labels.clean(text.trimEnd('.')),
        )
    }

    private fun stroke(family: LinkFamily, start: LinkEnd, end: LinkEnd, count: Int): FlowStroke {
        val marks = 2.takeIf { end == LinkEnd.None } ?: 1
        return FlowStroke(line = family.line, start = start, end = end, span = spanOf(count - marks))
    }

    private fun spanOf(count: Int): Int = count.coerceIn(minimumValue = 1, maximumValue = Limits.SPAN)

    private fun endOf(cursor: Cursor): LinkEnd {
        val end = cursor.peek()?.let { char -> Ends[char] } ?: return LinkEnd.None
        cursor.moveTo(cursor.index + 1)
        return end
    }

    private fun labelBehind(cursor: Cursor): String? {
        if (!cursor.take("|")) return null
        return cursor.until("|")?.let(Labels::clean) ?: problem.incomplete(cursor.position)
    }

    private fun FlowStroke.labeled(label: String): FlowStroke =
        FlowStroke(line = line, start = start, end = end, span = span, label = label)

    private companion object {
        val Ends: Map<Char, LinkEnd> = mapOf('>' to LinkEnd.Arrow, 'x' to LinkEnd.Cross, 'o' to LinkEnd.Circle)
        val Starts: Map<Char, LinkEnd> = mapOf('<' to LinkEnd.Arrow, 'x' to LinkEnd.Cross, 'o' to LinkEnd.Circle)
    }
}
