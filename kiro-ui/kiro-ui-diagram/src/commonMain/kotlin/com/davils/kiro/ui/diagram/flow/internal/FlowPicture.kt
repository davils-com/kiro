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

package com.davils.kiro.ui.diagram.flow.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.davils.kiro.ui.diagram.model.internal.FlowLink
import com.davils.kiro.ui.diagram.model.internal.FlowModel
import com.davils.kiro.ui.diagram.model.internal.FlowNode
import com.davils.kiro.ui.diagram.model.internal.FlowPoint
import com.davils.kiro.ui.diagram.model.internal.LinkLine
import com.davils.kiro.ui.diagram.model.internal.NodeShape
import com.davils.kiro.ui.diagram.picture.internal.Borders
import com.davils.kiro.ui.diagram.picture.internal.Mark
import com.davils.kiro.ui.diagram.picture.internal.Measures
import com.davils.kiro.ui.diagram.picture.internal.Picture
import com.davils.kiro.ui.diagram.picture.internal.ShapeLook
import com.davils.kiro.ui.diagram.picture.internal.WordKind
import com.davils.kiro.ui.diagram.picture.internal.Words

internal class FlowPicture(private val model: FlowModel, private val measures: Measures) {
    private val block = BlockLayout(model = model, measures = measures).whole()

    fun draw(): Picture {
        val groups = model.groups.flatMapIndexed { index, group ->
            groupOf(title = group.title, bounds = placeOf(FlowPoint(index = index, isGroup = true)))
        }
        val nodes = model.nodes.flatMapIndexed { index, node ->
            nodeOf(node = node, bounds = placeOf(FlowPoint(index = index, isGroup = false)))
        }
        val lines = model.links.mapIndexedNotNull { index, link -> lineOf(link = link, points = block.strands[index]) }
        val labels = block.labels.map { label ->
            val words = Words(text = model.links[label.key].stroke.label, kind = WordKind.Link)
            Mark.Text(words = words, place = label.value)
        }
        return Picture.of(marks = listOf(groups, lines, nodes, labels).flatten(), margin = measures.unit * 2)
    }

    private fun placeOf(point: FlowPoint): Rect = block.places.getValue(point)

    private fun groupOf(title: String, bounds: Rect): List<Mark> {
        val words = Words(text = title, kind = WordKind.Title)
        val size = measures.ruler.sizeOf(words)
        val corner = Offset(x = bounds.center.x - size.width / 2, y = bounds.top + measures.padding / 2)
        return listOf(
            Mark.Shape(shape = NodeShape.Rounded, bounds = bounds, look = ShapeLook.Group),
            Mark.Text(words = words, place = Rect(offset = corner, size = size), look = ShapeLook.Group),
        )
    }

    private fun nodeOf(node: FlowNode, bounds: Rect): List<Mark> {
        val isNote = node.shape == NodeShape.Note
        val look = Looks[node.shape] ?: ShapeLook.Node
        val shape = Mark.Shape(shape = node.shape, bounds = bounds, look = look)
        val words = Words(text = node.label, kind = WordKind.Note.takeIf { isNote } ?: WordKind.Node)
        val size = measures.ruler.sizeOf(words)
        val center = bounds.center + shiftOf(shape = node.shape, bounds = bounds)
        val corner = center - Offset(x = size.width / 2, y = size.height / 2)
        val text = Mark.Text(words = words, place = Rect(offset = corner, size = size), look = look)
        return listOfNotNull(shape, text.takeIf { node.label.isNotEmpty() })
    }

    private fun shiftOf(shape: NodeShape, bounds: Rect): Offset {
        val shifts = mapOf(
            NodeShape.Cylinder to Offset(x = 0f, y = Measures.CAP * measures.unit / 2),
            NodeShape.Flag to Offset(x = bounds.height / 4, y = 0f),
        )
        return shifts[shape] ?: Offset.Zero
    }

    private fun lineOf(link: FlowLink, points: List<Offset>?): Mark.Line? {
        val isShown = link.stroke.line != LinkLine.Hidden
        val route = points?.takeIf { isShown } ?: return null
        val started = clipped(points = route, point = link.from)
        return Mark.Line(
            points = clipped(points = started.reversed(), point = link.to).reversed(),
            line = link.stroke.line,
            start = link.stroke.start,
            end = link.stroke.end,
            isCurved = true,
        )
    }

    private fun clipped(points: List<Offset>, point: FlowPoint): List<Offset> {
        val node = model.nodes.getOrNull(point.index).takeUnless { point.isGroup }
        val shape = node?.shape ?: NodeShape.Rectangle
        return Borders.clipped(points = points, shape = shape, bounds = placeOf(point))
    }

    private companion object {
        val Looks: Map<NodeShape, ShapeLook> = mapOf(
            NodeShape.Start to ShapeLook.Solid,
            NodeShape.End to ShapeLook.Solid,
            NodeShape.Bar to ShapeLook.Solid,
            NodeShape.Note to ShapeLook.Note,
        )
    }
}
