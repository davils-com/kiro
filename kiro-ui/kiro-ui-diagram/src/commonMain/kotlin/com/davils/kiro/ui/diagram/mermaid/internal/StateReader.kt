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

import com.davils.kiro.ui.diagram.model.internal.FlowDirection
import com.davils.kiro.ui.diagram.model.internal.FlowKind
import com.davils.kiro.ui.diagram.model.internal.FlowModel
import com.davils.kiro.ui.diagram.model.internal.FlowStroke
import com.davils.kiro.ui.diagram.model.internal.LinkEnd
import com.davils.kiro.ui.diagram.model.internal.LinkLine
import com.davils.kiro.ui.diagram.model.internal.NodeShape

private const val POINT: String = "[*]"
private const val ARROW: String = "-->"
private const val AS: String = " as "
private const val NOTE_END: String = "end note"

internal class StateReader(private val problem: Problem) {
    private val builder = FlowBuilder(kind = FlowKind.States, problem = problem)
    private var note: String? = null
    private val noteLines = mutableListOf<String>()
    private var notes = 0

    fun read(header: Statement, body: List<Statement>): FlowModel? {
        body.forEach { statement -> if (problem.isNone) read(statement) }
        val last = body.lastOrNull()?.position ?: header.position
        if (note != null) problem.incomplete(last)
        return builder.build(last)
    }

    private fun read(statement: Statement) {
        if (note != null) return noteLine(statement)
        if (statement.text == "}") return builder.close(statement.position)
        when (statement.word) {
            in Looks -> Unit
            "direction" -> turn(statement)
            "note" -> note(statement)
            "state" -> state(statement)
            !in Commands -> content(statement)
        }
    }

    private fun content(statement: Statement) {
        val isTransition = statement.text.contains(ARROW)
        if (isTransition) transition(statement)
        if (!isTransition) description(statement)
    }

    private fun turn(statement: Statement) {
        FlowDirection.of(statement.rest)?.let(builder::turn) ?: problem.unexpected(statement.position)
    }

    private fun state(statement: Statement) {
        val isOpen = statement.rest.endsWith('{')
        val name = statement.rest.removeSuffix("{").trim()
        val kind = name.substringAfter(delimiter = "<<", missingDelimiterValue = "").removeSuffix(">>")
        val plain = name.substringBefore("<<").trim()
        val id = plain.substringAfterLast(AS).trim()
        val label = Labels.clean(plain.substringBeforeLast(AS))
        val shape = Kinds[kind]
        val isNamed = id.isNotEmpty() && id.none(Char::isWhitespace)
        val isKnown = kind.isEmpty() || shape != null
        if (!isNamed || !isKnown) return unexpected(statement)
        if (isOpen) return builder.open(id = id, title = label, position = statement.position)
        val text = label.takeIf { shape == null }.orEmpty()
        builder.node(id = id, position = statement.position, shape = shape, label = text)
    }

    private fun unexpected(statement: Statement) {
        problem.unexpected(statement.position)
    }

    private fun transition(statement: Statement) {
        val behind = statement.text.substringAfter(ARROW)
        val from = pointOf(name = statement.text.substringBefore(ARROW), statement = statement, isStart = true)
        val to = pointOf(name = behind.substringBefore(':'), statement = statement, isStart = false)
        val label = Labels.clean(behind.substringAfter(delimiter = ":", missingDelimiterValue = ""))
        val stroke = FlowStroke(line = LinkLine.Solid, end = LinkEnd.Arrow, label = label)
        builder.link(from = from, to = to, stroke = stroke, position = statement.position)
    }

    private fun pointOf(name: String, statement: Statement, isStart: Boolean): String {
        val id = name.substringBefore(":::").trim()
        if (id != POINT) {
            if (id.isEmpty() || id.any(Char::isWhitespace)) problem.unexpected(statement.position)
            builder.node(id = id, position = statement.position)
            return id
        }
        val shape = NodeShape.Start.takeIf { isStart } ?: NodeShape.End
        val place = builder.current?.toString().orEmpty()
        val point = "$POINT $shape $place"
        builder.node(id = point, position = statement.position, shape = shape, label = "")
        return point
    }

    private fun description(statement: Statement) {
        val id = statement.text.substringBefore(':').trim()
        val text = statement.text.substringAfter(delimiter = ":", missingDelimiterValue = "")
        if (id.isEmpty() || id.any(Char::isWhitespace) || id == "--") problem.unexpected(statement.position)
        val label = Labels.clean(text).ifEmpty { null }
        builder.node(id = id, position = statement.position, label = label)
    }

    private fun note(statement: Statement) {
        val place = statement.rest.substringBefore(':')
        val id = place.substringAfter(delimiter = " of ", missingDelimiterValue = "").trim()
        val isShort = statement.rest.contains(':')
        if (id.isEmpty()) problem.unexpected(statement.position)
        note = id
        if (isShort) finish(text = statement.rest.substringAfter(':'), position = statement.position)
    }

    private fun noteLine(statement: Statement) {
        val isEnd = statement.text == NOTE_END
        if (!isEnd) noteLines += statement.text
        if (isEnd) finish(text = noteLines.joinToString("\n"), position = statement.position)
    }

    private fun finish(text: String, position: Int) {
        val id = "$NOTE_END ${notes++}"
        val state = note.orEmpty()
        note = null
        noteLines.clear()
        builder.node(id = state, position = position)
        builder.node(id = id, position = position, shape = NodeShape.Note, label = Labels.clean(text))
        builder.link(from = state, to = id, stroke = FlowStroke(line = LinkLine.Dotted), position = position)
    }

    private companion object {
        val Looks: Set<String> = setOf("classDef", "class", "style", "hide", "scale")
        val Commands: Set<String> = Looks + setOf("direction", "note", "state")
        val Kinds: Map<String, NodeShape> =
            mapOf("choice" to NodeShape.Diamond, "fork" to NodeShape.Bar, "join" to NodeShape.Bar)
    }
}
