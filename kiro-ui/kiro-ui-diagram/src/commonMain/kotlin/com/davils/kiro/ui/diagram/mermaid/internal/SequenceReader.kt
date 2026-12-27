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
import com.davils.kiro.ui.diagram.model.internal.FrameKind
import com.davils.kiro.ui.diagram.model.internal.NoteSide
import com.davils.kiro.ui.diagram.model.internal.SequenceActor
import com.davils.kiro.ui.diagram.model.internal.SequenceModel
import com.davils.kiro.ui.diagram.model.internal.SequenceStep

private const val AS: String = " as "

internal class SequenceReader(private val problem: Problem) {
    private val actors = LinkedHashMap<String, SequenceActor>()
    private val places = HashMap<String, Int>()
    private val steps = mutableListOf<SequenceStep>()
    private val frames = ArrayDeque<FrameKind>()
    private val active = HashMap<Int, Int>()
    private var isNumbered = false

    var title: String? = null
        private set

    fun read(header: Statement, body: List<Statement>): SequenceModel? {
        body.forEach { statement -> if (problem.isNone) limited(statement) }
        if (frames.isNotEmpty()) problem.incomplete(body.lastOrNull()?.position ?: header.position)
        val model = SequenceModel(actors = actors.values.toList(), steps = steps, isNumbered = isNumbered)
        return model.takeIf { problem.isNone }
    }

    private fun limited(statement: Statement) {
        read(statement)
        if (steps.size > Limits.LINKS || actors.size > Limits.NODES) problem.tooComplex(statement.position)
    }

    private fun read(statement: Statement) {
        val frame = FrameKind.entries.firstOrNull { kind -> kind.word == statement.word }
        val isDivision = statement.word == frames.lastOrNull()?.divider
        if (frame != null) return open(frame = frame, statement = statement)
        if (statement.text == "end") return close(statement)
        if (isDivision) steps += SequenceStep.Division(Labels.clean(statement.rest))
        if (!isDivision) setting(statement)
    }

    private fun setting(statement: Statement) {
        if (statement.word.lowercase() == "note") return note(statement)
        when (statement.word) {
            "participant" -> declare(statement = statement, isPerson = false)
            "actor" -> declare(statement = statement, isPerson = true)
            "activate" -> activate(name = statement.rest, isStart = true, position = statement.position)
            "deactivate" -> activate(name = statement.rest, isStart = false, position = statement.position)
            "autonumber" -> isNumbered = true
            "title", "title:" -> title = Labels.clean(statement.rest)
            !in Settings -> message(statement)
        }
    }

    private fun open(frame: FrameKind, statement: Statement) {
        frames.addLast(frame)
        if (frames.size > Limits.DEPTH) problem.tooComplex(statement.position)
        val text = Labels.clean(statement.rest).takeUnless { frame == FrameKind.Area }
        steps += SequenceStep.Opening(kind = frame, text = text.orEmpty())
    }

    private fun close(statement: Statement) {
        val _ = frames.removeLastOrNull() ?: problem.unexpected(statement.position)
        steps += SequenceStep.Closing
    }

    private fun declare(statement: Statement, isPerson: Boolean) {
        val id = statement.rest.substringBefore(AS).trim()
        if (id.isEmpty()) problem.incomplete(statement.position)
        val label = Labels.clean(statement.rest.substringAfter(AS))
        add(id = id, actor = SequenceActor(label = label, isPerson = isPerson))
    }

    private fun add(id: String, actor: SequenceActor) {
        actors[id] = actor
        val _ = places.getOrPut(id) { places.size }
    }

    private fun actorOf(name: String, position: Int): Int {
        val id = name.trim()
        if (id.isEmpty()) problem.incomplete(position)
        if (id !in actors) add(id = id, actor = SequenceActor(label = Labels.clean(id), isPerson = false))
        return places.getValue(id)
    }

    private fun activate(name: String, isStart: Boolean, position: Int) {
        val actor = actorOf(name = name, position = position)
        val change = 1.takeIf { isStart } ?: -1
        val count = active.getOrElse(actor) { 0 } + change
        if (count < 0) problem.unexpected(position)
        active[actor] = count
        steps += SequenceStep.Activation(actor = actor, isStart = isStart)
    }

    private fun message(statement: Statement) {
        val text = statement.text
        val places = SequenceArrow.entries.map { arrow -> arrow to text.indexOf(arrow.mark) }
        val found = places.filter { [_, place] -> place > 0 }.minByOrNull { [_, place] -> place }
        val [arrow, place] = found ?: return unexpected(statement)
        val behind = text.substring(place + arrow.mark.length).trimStart()
        val change = behind.firstOrNull()?.takeIf { char -> char == '+' || char == '-' }
        val from = actorOf(name = text.substring(startIndex = 0, endIndex = place), position = statement.position)
        val target = behind.substringBefore(':').removePrefix(change?.toString().orEmpty())
        val to = actorOf(name = target, position = statement.position)
        val label = Labels.clean(behind.substringAfter(delimiter = ":", missingDelimiterValue = ""))
        val stroke = FlowStroke(line = arrow.line, start = arrow.start, end = arrow.end, label = label)
        steps += SequenceStep.Message(from = from, to = to, stroke = stroke)
        val isStart = change == '+'
        val turned = actors.keys.elementAt(to.takeIf { isStart } ?: from)
        if (change != null) activate(name = turned, isStart = isStart, position = statement.position)
    }

    private fun unexpected(statement: Statement) {
        problem.unexpected(statement.position)
    }

    private fun note(statement: Statement) {
        val place = statement.rest.substringBefore(':')
        val side = Sides.entries.firstOrNull { side -> place.startsWith(side.key, ignoreCase = true) }
        if (side == null || !statement.rest.contains(':')) return unexpected(statement)
        val names = place.drop(side.key.length).split(',')
        if (names.size > Limits.NODES) problem.tooComplex(statement.position)
        val indices = names.take(Limits.NODES).map { name -> actorOf(name = name, position = statement.position) }
        steps += SequenceStep.Note(
            side = side.value,
            first = indices.min(),
            last = indices.max(),
            text = Labels.clean(statement.rest.substringAfter(':')),
        )
    }

    private companion object {
        val Sides: Map<String, NoteSide> =
            mapOf("left of" to NoteSide.Left, "right of" to NoteSide.Right, "over" to NoteSide.Over)
        val Settings: Set<String> =
            setOf("participant", "actor", "activate", "deactivate", "autonumber", "title", "title:")
    }
}
