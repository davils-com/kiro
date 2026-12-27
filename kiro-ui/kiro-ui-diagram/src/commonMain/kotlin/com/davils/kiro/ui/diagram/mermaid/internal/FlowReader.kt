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
import com.davils.kiro.ui.diagram.model.internal.FlowDirection
import com.davils.kiro.ui.diagram.model.internal.FlowKind
import com.davils.kiro.ui.diagram.model.internal.FlowModel

internal class FlowReader(private val problem: Problem) {
    private val builder = FlowBuilder(kind = FlowKind.Chart, problem = problem)
    private val links = FlowLinkReader(problem)

    fun read(header: Statement, body: List<Statement>): FlowModel? {
        val [first, more] = header.parts().partition { part -> part.position == header.position }
        val name = first.single().rest
        if (name.isNotEmpty()) turn(name = name, position = header.position)
        val statements = more + body.flatMap(Statement::parts)
        statements.forEach { statement -> if (problem.isNone) read(statement) }
        return builder.build(statements.lastOrNull()?.position ?: header.position)
    }

    private fun turn(name: String, position: Int) {
        FlowDirection.of(name)?.let(builder::turn) ?: problem.unexpected(position)
    }

    private fun read(statement: Statement) {
        if (statement.text == "end") return builder.close(statement.position)
        when (statement.word) {
            in Looks -> Unit
            "subgraph" -> open(statement)
            "direction" -> turn(name = statement.rest, position = statement.position)
            !in Commands -> chain(Cursor(statement))
        }
    }

    private fun open(statement: Statement) {
        val name = statement.rest
        val id = name.substringBefore('[').trim()
        val hasTitle = name.endsWith(']') && name.contains('[')
        val within = name.substringAfter('[').removeSuffix("]")
        val title = within.takeIf { hasTitle } ?: name
        builder.open(id = id.removeSurrounding("\""), title = Labels.clean(title), position = statement.position)
    }

    private fun chain(cursor: Cursor) {
        var from = nodes(cursor)
        while (!cursor.isAtEnd && problem.isNone) {
            val position = cursor.position
            val stroke = links.read(cursor) ?: return
            val to = nodes(cursor)
            builder.links(from = from, to = to, stroke = stroke, position = position)
            from = to
        }
    }

    private fun nodes(cursor: Cursor): List<String> {
        val ids = mutableListOf<String>()
        do {
            ids += node(cursor)
            if (ids.size > Limits.LINKS) problem.tooComplex(cursor.position)
        } while (problem.isNone && cursor.take("&"))
        return ids
    }

    private fun node(cursor: Cursor): String {
        cursor.skipSpaces()
        val position = cursor.position
        val id = cursor.takeWhile { char -> isName(char) }
        if (id.isEmpty() && cursor.isAtEnd) problem.incomplete(position)
        if (id.isEmpty()) problem.unexpected(position)
        val isOpen = NodeBracket.entries.any { bracket -> cursor.startsWith(bracket.open) }
        val match = BracketMatch.at(cursor)
        if (isOpen && match == null) problem.incomplete(cursor.position)
        match?.let { found -> cursor.moveTo(found.end) }
        val shape = match?.run { bracket.shape }
        if (cursor.take(":::")) cursor.takeWhile { char -> isName(char) }
        cursor.skipSpaces()
        builder.node(id = id, position = position, shape = shape, label = match?.label)
        return id
    }

    private fun Cursor.isName(char: Char): Boolean {
        val isJoint = char == '-' || char == '.'
        val isJoined = isJoint && peek(1)?.isLetterOrDigit() == true
        return char.isLetterOrDigit() || char == '_' || isJoined
    }

    private companion object {
        val Looks: Set<String> = setOf("classDef", "class", "style", "linkStyle", "click")
        val Commands: Set<String> = Looks + setOf("subgraph", "direction")
    }
}
