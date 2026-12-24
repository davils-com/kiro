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

import androidx.compose.ui.geometry.Size
import com.davils.kiro.ui.diagram.model.internal.FlowNode
import com.davils.kiro.ui.diagram.model.internal.NodeShape
import com.davils.kiro.ui.diagram.model.internal.NoteSide
import com.davils.kiro.ui.diagram.model.internal.SequenceModel
import com.davils.kiro.ui.diagram.model.internal.SequenceStep
import com.davils.kiro.ui.diagram.picture.internal.Measures
import com.davils.kiro.ui.diagram.picture.internal.WordKind
import com.davils.kiro.ui.diagram.picture.internal.Words

internal class Columns(private val model: SequenceModel, private val measures: Measures) {
    val sizes: List<Size> = model.actors.map { actor ->
        val shape = NodeShape.Person.takeIf { actor.isPerson } ?: NodeShape.Rectangle
        measures.sizeOf(node = FlowNode(label = actor.label, shape = shape, group = null), isSideways = false)
    }

    val height: Float = sizes.maxOfOrNull { size -> size.height } ?: 0f

    val centers: List<Float>

    init {
        val needs = model.steps.flatMap(::needsOf).groupBy { need -> need.right }
        val places = mutableListOf<Float>()
        sizes.forEachIndexed { index, size ->
            val before = sizes.getOrNull(index - 1)
            val beside = before?.let { left -> places[index - 1] + (left.width + size.width) / 2 + measures.gap } ?: 0f
            val asked = needs[index].orEmpty().maxOfOrNull { need -> places[need.left] + need.distance } ?: 0f
            places += maxOf(a = beside, b = asked)
        }
        centers = places
    }

    private fun widthOf(label: String): Float = measures.ruler.sizeOf(Words(text = label, kind = WordKind.Link)).width

    fun noteSize(text: String): Size {
        val size = measures.ruler.sizeOf(Words(text = text, kind = WordKind.Note))
        return Size(width = size.width + measures.padding * 2, height = size.height + measures.padding)
    }

    private fun needsOf(step: SequenceStep): List<Need> {
        val needs = when (step) {
            is SequenceStep.Message -> messageNeeds(step)
            is SequenceStep.Note -> noteNeeds(step)
            is SequenceStep.Activation, is SequenceStep.Opening, is SequenceStep.Division -> emptyList()
            SequenceStep.Closing -> emptyList()
        }
        return needs.filter { need -> need.left >= 0 && need.right < model.actors.size && need.left < need.right }
    }

    private fun messageNeeds(message: SequenceStep.Message): List<Need> {
        val number = NUMBER.takeIf { model.isNumbered }.orEmpty()
        val width = widthOf(number + message.stroke.label)
        val first = minOf(a = message.from, b = message.to)
        val last = maxOf(a = message.from, b = message.to)
        val loop = Need(left = first, right = first + 1, distance = width + measures.gap + measures.padding * 2)
        val direct = Need(left = first, right = last, distance = width + measures.padding * 2 + measures.gap / 2)
        return listOf(loop.takeIf { first == last } ?: direct)
    }

    private fun noteNeeds(note: SequenceStep.Note): List<Need> {
        val width = noteSize(note.text).width
        val beside = width + measures.gap
        val left = Need(left = note.first - 1, right = note.first, distance = beside)
        val right = Need(left = note.last, right = note.last + 1, distance = beside)
        return when (note.side) {
            NoteSide.Left -> listOf(left)
            NoteSide.Right -> listOf(right)
            NoteSide.Over -> overNeeds(note = note, width = width)
        }
    }

    private fun overNeeds(note: SequenceStep.Note, width: Float): List<Need> {
        val half = width / 2 + measures.gap / 2
        val sides = listOf(
            Need(left = note.first - 1, right = note.first, distance = half),
            Need(left = note.last, right = note.last + 1, distance = half),
        )
        return sides.takeIf { note.first == note.last }
            ?: listOf(Need(left = note.first, right = note.last, distance = width - measures.gap))
    }

    private companion object {
        const val NUMBER: String = "000. "
    }
}
