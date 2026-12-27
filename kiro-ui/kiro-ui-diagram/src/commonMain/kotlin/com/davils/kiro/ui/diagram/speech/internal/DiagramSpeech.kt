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

package com.davils.kiro.ui.diagram.speech.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.diagram.model.internal.DiagramModel
import com.davils.kiro.ui.diagram.model.internal.FlowKind
import com.davils.kiro.ui.diagram.model.internal.FlowLink
import com.davils.kiro.ui.diagram.model.internal.FlowModel
import com.davils.kiro.ui.diagram.model.internal.FlowPoint
import com.davils.kiro.ui.diagram.model.internal.FrameKind
import com.davils.kiro.ui.diagram.model.internal.LinkEnd
import com.davils.kiro.ui.diagram.model.internal.LinkLine
import com.davils.kiro.ui.diagram.model.internal.NodeShape
import com.davils.kiro.ui.diagram.model.internal.PieModel
import com.davils.kiro.ui.diagram.model.internal.SequenceModel
import com.davils.kiro.ui.diagram.model.internal.SequenceStep
import com.davils.kiro.ui.diagram.texts.DiagramTexts
import com.davils.kiro.ui.diagram.view.ParsedDiagram

internal class DiagramSpeech(private val formats: Formats) {
    private val texts = DiagramTexts.spoken
    private val frames = FrameNames(formats)

    fun of(diagram: ParsedDiagram): String {
        val content = diagram.description?.let(::listOf) ?: linesOf(diagram.model)
        val head = listOfNotNull(kindOf(diagram.model).text(formats), diagram.title)
        return (head + content).joinToString(". ") { line -> line.replace(oldChar = '\n', newChar = ' ') }
    }

    private fun kindOf(model: DiagramModel): Message = when (model) {
        is FlowModel -> {
            texts.states.takeIf { model.kind == FlowKind.States } ?: texts.flow
        }

        is SequenceModel -> {
            texts.sequence
        }

        is PieModel -> {
            texts.pie
        }
    }

    private fun linesOf(model: DiagramModel): List<String> = when (model) {
        is FlowModel -> {
            flowLines(model)
        }

        is SequenceModel -> {
            sequenceLines(model)
        }

        is PieModel -> {
            val slices = PieTexts(formats = formats, model = model)
            model.slices.map(slices::of)
        }
    }

    private fun flowLines(model: FlowModel): List<String> {
        val names = SpokenNames(namesOf(model))
        val points = model.nodes.indices.map { index -> FlowPoint(index = index, isGroup = false) }
        val groups = model.groups.mapIndexed { index, group ->
            val members = points.filter { point -> model.nodes[point.index].group == index }
            val listed = members.joinToString { point -> names.of(point.index) }
            texts.group(title = group.title, names = listed).text(formats)
        }
        val shown = model.links.filter { link -> link.stroke.line != LinkLine.Hidden }
        val ends = shown.flatMap { link -> listOf(link.from, link.to) }.toSet()
        val alone = points.filter { point -> point !in ends }
        return listOf(
            groups,
            alone.map { point -> names.of(point.index) },
            shown.map { link -> linkOf(link = link, ends = endsOf(model = model, link = link, names = names)) },
        ).flatten()
    }

    private fun endsOf(model: FlowModel, link: FlowLink, names: SpokenNames): List<String> =
        listOf(link.from, link.to).map { point ->
            val before = model.nodes.size.takeIf { point.isGroup } ?: 0
            names.of(before + point.index)
        }

    private fun linkOf(link: FlowLink, ends: List<String>): String {
        val isTurned = link.stroke.start != LinkEnd.None && link.stroke.end == LinkEnd.None
        val isBoth = link.stroke.start != LinkEnd.None && link.stroke.end != LinkEnd.None
        val [from, to] = ends.reversed().takeIf { isTurned } ?: ends
        val label = link.stroke.label
        val labeled = texts.labeledLink(from = from, to = to, label = label).takeIf { label.isNotEmpty() }
        val both = texts.both(from = from, to = to).takeIf { isBoth }
        return (labeled ?: both ?: texts.link(from = from, to = to)).text(formats)
    }

    private fun namesOf(model: FlowModel): List<String> {
        val nodes = model.nodes.map { node -> node.label.ifEmpty { shapeName(node.shape) } }
        return nodes + model.groups.map { group -> group.title }
    }

    private fun shapeName(shape: NodeShape): String {
        val names = mapOf(
            NodeShape.Start to texts.start,
            NodeShape.End to texts.end,
            NodeShape.Bar to texts.fork,
            NodeShape.Diamond to texts.choice,
        )
        return names[shape]?.text(formats).orEmpty()
    }

    private fun sequenceLines(model: SequenceModel): List<String> {
        val open = ArrayDeque<FrameKind>()
        val actors = model.actors.map { actor -> actor.label }
        val names = SpokenNames(actors)
        val lines = model.steps.mapNotNull { step -> stepOf(step = step, names = names, open = open) }
        return lines.ifEmpty { actors }
    }

    private fun stepOf(step: SequenceStep, names: SpokenNames, open: ArrayDeque<FrameKind>): String? = when (step) {
        is SequenceStep.Message -> messageOf(step = step, names = names)
        is SequenceStep.Note -> noteOf(step = step, names = names)
        is SequenceStep.Activation -> null
        is SequenceStep.Opening -> openingOf(step = step, open = open)
        is SequenceStep.Division -> say(texts.division(step.text))
        SequenceStep.Closing -> closingOf(open)
    }

    private fun noteOf(step: SequenceStep.Note, names: SpokenNames): String {
        val first = names.of(step.first)
        val last = first.takeIf { step.first == step.last } ?: names.of(step.last)
        val places = setOf(first, last)
        return say(texts.note(names = places.joinToString(), text = step.text))
    }

    private fun openingOf(step: SequenceStep.Opening, open: ArrayDeque<FrameKind>): String? {
        open.addLast(step.kind)
        val kind = frames.of(step.kind)
        return say(texts.frame(kind = kind, condition = step.text)).takeIf { kind.isNotEmpty() }
    }

    private fun closingOf(open: ArrayDeque<FrameKind>): String? {
        val kind = frames.of(open.removeLast())
        return say(texts.frameEnd(kind)).takeIf { kind.isNotEmpty() }
    }

    private fun say(message: Message): String = message.text(formats)

    private fun messageOf(step: SequenceStep.Message, names: SpokenNames): String {
        val from = names.of(step.from)
        val to = names.of(step.to)
        val text = step.stroke.label
        val message = texts.message(from = from, to = to, text = text).takeIf { text.isNotEmpty() }
        return say(message ?: texts.link(from = from, to = to))
    }
}

@Composable
internal fun rememberSpeech(diagram: ParsedDiagram): String {
    val formats = LocalFormats.current
    return remember(diagram, formats) { DiagramSpeech(formats).of(diagram) }
}
