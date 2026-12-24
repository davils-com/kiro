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

package com.davils.kiro.ui.diagram.sequence.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.davils.kiro.ui.diagram.model.internal.FrameKind
import com.davils.kiro.ui.diagram.model.internal.LinkLine
import com.davils.kiro.ui.diagram.model.internal.NodeShape
import com.davils.kiro.ui.diagram.model.internal.NoteSide
import com.davils.kiro.ui.diagram.model.internal.SequenceModel
import com.davils.kiro.ui.diagram.model.internal.SequenceStep
import com.davils.kiro.ui.diagram.picture.internal.Mark
import com.davils.kiro.ui.diagram.picture.internal.Measures
import com.davils.kiro.ui.diagram.picture.internal.Picture
import com.davils.kiro.ui.diagram.picture.internal.ShapeLook
import com.davils.kiro.ui.diagram.picture.internal.WordKind
import com.davils.kiro.ui.diagram.picture.internal.Words
import com.davils.kiro.ui.diagram.speech.internal.FrameNames

internal class SequencePicture(
    private val model: SequenceModel,
    private val measures: Measures,
    private val names: FrameNames,
) {
    private val columns = Columns(model = model, measures = measures)
    private val row = measures.gap / 2
    private val areas = mutableListOf<Mark>()
    private val bars = mutableListOf<Mark>()
    private val marks = mutableListOf<Mark>()
    private val frames = ArrayDeque<Frame>()
    private val active = List(model.actors.size) { ArrayDeque<Float>() }
    private var y = columns.height + row
    private var moment = y
    private var number = 0

    fun draw(): Picture {
        model.steps.forEachIndexed { index, step -> show(step = step, next = model.steps.getOrNull(index + 1)) }
        active.forEachIndexed { actor, starts ->
            while (starts.isNotEmpty()) bar(actor = actor, end = y)
        }
        val lives = columns.centers.map { x ->
            val points = listOf(Offset(x = x, y = columns.height), Offset(x = x, y = y + row))
            Mark.Line(points = points, line = LinkLine.Dotted)
        }
        val all = listOf(areas.asReversed(), lives, bars, marks, heads()).flatten()
        return Picture.of(marks = all, margin = measures.unit * 2)
    }

    private fun heads(): List<Mark> = model.actors.flatMapIndexed { index, actor ->
        val size = columns.sizes[index]
        val corner = Offset(x = columns.centers[index] - size.width / 2, y = columns.height - size.height)
        val bounds = Rect(offset = corner, size = size)
        val shape = NodeShape.Person.takeIf { actor.isPerson } ?: NodeShape.Rounded
        val words = Words(text = actor.label, kind = WordKind.Node)
        val text = measures.ruler.sizeOf(words)
        val low = bounds.bottom - text.height - measures.padding / 2
        val place = Rect(offset = Offset(x = bounds.center.x - text.width / 2, y = low), size = text)
        listOf(
            Mark.Shape(shape = shape, bounds = bounds, look = ShapeLook.Node),
            Mark.Text(words = words, place = place, look = ShapeLook.Node),
        )
    }

    private fun show(step: SequenceStep, next: SequenceStep?) {
        when (step) {
            is SequenceStep.Message -> message(message = step, next = next)
            is SequenceStep.Note -> note(step)
            is SequenceStep.Activation -> activate(step)
            is SequenceStep.Opening -> open(step)
            is SequenceStep.Division -> divide(step)
            SequenceStep.Closing -> close()
        }
    }

    private fun message(message: SequenceStep.Message, next: SequenceStep?) {
        number++
        val label = "$number. ".takeIf { model.isNumbered }.orEmpty() + message.stroke.label
        val words = Words(text = label, kind = WordKind.Link)
        val size = measures.ruler.sizeOf(words).takeIf { label.isNotEmpty() } ?: Size.Zero
        val isLoop = message.from == message.to
        val isStarting = next is SequenceStep.Activation && next.isStart && next.actor == message.to
        val isForward = message.from <= message.to
        val from = edgeOf(actor = message.from, isRight = isForward, isStarting = isLoop && isStarting)
        val to = edgeOf(actor = message.to, isRight = isLoop || !isForward, isStarting = isStarting)
        val line = y + size.height + measures.padding / 4
        val corner = Offset(x = (from + to - size.width) / 2, y = y)
        val beside = Offset(x = from + row, y = line)
        val place = Rect(offset = beside.takeIf { isLoop } ?: corner, size = size)
        val drop = (size.height + row / 2).takeIf { isLoop } ?: 0f
        val points = listOf(Offset(x = from, y = line), Offset(x = to, y = line))
        val around = listOf(
            Offset(x = from, y = line),
            Offset(x = from + row - measures.unit * 4, y = line),
            Offset(x = from + row - measures.unit * 4, y = line + drop),
            Offset(x = to, y = line + drop),
        )
        marks += Mark.Line(
            points = around.takeIf { isLoop } ?: points,
            line = message.stroke.line,
            start = message.stroke.start,
            end = message.stroke.end,
        )
        if (label.isNotEmpty()) marks += Mark.Text(words = words, place = place)
        touch(from = minOf(a = from, b = to, c = place.left), to = maxOf(a = from, b = to, c = place.right))
        moment = line + drop
        y = moment + row
    }

    private fun edgeOf(actor: Int, isRight: Boolean, isStarting: Boolean): Float {
        val depth = active[actor].size + (1.takeIf { isStarting } ?: 0)
        val half = (BAR / 2 + (depth - 1) * STEP) * measures.unit
        val left = -BAR / 2 * measures.unit
        val shift = (half.takeIf { isRight } ?: left).takeIf { depth > 0 } ?: 0f
        return columns.centers[actor] + shift
    }

    private fun activate(step: SequenceStep.Activation) {
        if (step.isStart) active[step.actor].addLast(moment)
        if (!step.isStart) bar(actor = step.actor, end = moment)
    }

    private fun bar(actor: Int, end: Float) {
        val start = active[actor].removeLast()
        val left = columns.centers[actor] + (active[actor].size * STEP - BAR / 2) * measures.unit
        val bounds = Rect(
            left = left,
            top = start,
            right = left + BAR * measures.unit,
            bottom = maxOf(a = end, b = start + BAR * measures.unit),
        )
        bars.add(index = 0, element = Mark.Shape(shape = NodeShape.Rectangle, bounds = bounds, look = ShapeLook.Node))
    }

    private fun note(note: SequenceStep.Note) {
        val size = columns.noteSize(note.text)
        val first = columns.centers[note.first]
        val last = columns.centers[note.last]
        val span = (last - first + measures.gap).takeIf { note.first != note.last } ?: 0f
        val width = maxOf(a = size.width, b = span)
        val left = when (note.side) {
            NoteSide.Left -> first - measures.gap / 2 - width
            NoteSide.Right -> last + measures.gap / 2
            NoteSide.Over -> (first + last - width) / 2
        }
        val bounds = Rect(offset = Offset(x = left, y = y), size = Size(width = width, height = size.height))
        val words = Words(text = note.text, kind = WordKind.Note)
        val text = measures.ruler.sizeOf(words)
        val corner = bounds.center - Offset(x = text.width / 2, y = text.height / 2)
        marks += Mark.Shape(shape = NodeShape.Note, bounds = bounds, look = ShapeLook.Note)
        marks += Mark.Text(words = words, place = Rect(offset = corner, size = text), look = ShapeLook.Note)
        touch(from = bounds.left, to = bounds.right)
        moment = bounds.bottom
        y = moment + row
    }

    private fun touch(from: Float, to: Float) {
        frames.lastOrNull()?.touch(from = from, to = to)
    }

    private fun open(step: SequenceStep.Opening) {
        frames.addLast(Frame(kind = step.kind, text = titleOf(step), top = y))
        val hasTitle = step.kind != FrameKind.Area
        val height = measures.ruler.sizeOf(Words(text = titleOf(step), kind = WordKind.Title)).height
        val bare = row / 2
        y += (height + measures.padding).takeIf { hasTitle } ?: bare
    }

    private fun titleOf(step: SequenceStep.Opening): String {
        val condition = "[${step.text}]".takeIf { step.text.isNotEmpty() }
        val name = names.of(step.kind).ifEmpty { null }
        return listOfNotNull(name, condition).joinToString("  ")
    }

    private fun divide(step: SequenceStep.Division) {
        val text = "[${step.text}]".takeIf { step.text.isNotEmpty() }.orEmpty()
        frames.last().divisions += Division(text = text, y = y)
        y += measures.ruler.sizeOf(Words(text = text, kind = WordKind.Title)).height + measures.padding
    }

    private fun close() {
        val frame = frames.removeLast()
        val texts = listOf(Division(text = frame.text, y = frame.top)) + frame.divisions
        val words = texts.map { part -> Words(text = part.text, kind = WordKind.Title) }
        val sizes = words.map(measures.ruler::sizeOf)
        val isEmpty = frame.right < frame.left
        val first = columns.centers.firstOrNull() ?: 0f
        val outer = frame.left - measures.padding
        val left = first.takeIf { isEmpty } ?: outer
        val wanted = left + sizes.maxOf { size -> size.width } + measures.padding * 2
        val right = maxOf(a = frame.right + measures.padding, b = wanted)
        val bounds = Rect(left = left, top = frame.top, right = right, bottom = y)
        areas += Mark.Shape(shape = NodeShape.Rounded, bounds = bounds, look = ShapeLook.Group)
        marks += frame.divisions.map { division ->
            val points = listOf(Offset(x = left, y = division.y), Offset(x = right, y = division.y))
            Mark.Line(points = points, line = LinkLine.Dotted)
        }
        marks += texts.indices.filter { index -> texts[index].text.isNotEmpty() }.map { index ->
            val corner = Offset(x = left + measures.padding, y = texts[index].y + measures.padding / 2)
            Mark.Text(words = words[index], place = Rect(offset = corner, size = sizes[index]))
        }
        touch(from = left, to = right)
        moment = y
        y += row
    }

    private companion object {
        const val BAR: Float = 10f
        const val STEP: Float = 5f
    }
}
