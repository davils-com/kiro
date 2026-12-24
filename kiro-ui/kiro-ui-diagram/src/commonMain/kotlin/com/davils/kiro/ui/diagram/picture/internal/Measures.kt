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

package com.davils.kiro.ui.diagram.picture.internal

import androidx.compose.ui.geometry.Size
import com.davils.kiro.ui.diagram.model.internal.FlowNode
import com.davils.kiro.ui.diagram.model.internal.NodeShape
import kotlin.math.hypot

internal class Measures(
    val ruler: WordRuler,
    val unit: Float,
    val padding: Float,
    val gap: Float,
    val levelGap: Float,
) {
    fun sizeOf(node: FlowNode, isSideways: Boolean): Size {
        val text = textOf(node)
        val wide = text.width + padding * 2
        val high = text.height + padding
        return when (node.shape) {
            NodeShape.Diamond -> diamond(text)
            NodeShape.Circle -> square(hypot(x = text.width, y = text.height) + padding)
            NodeShape.DoubleCircle -> square(hypot(x = text.width, y = text.height) + padding + RING * unit * 2)
            NodeShape.Start, NodeShape.End -> square(POINT * unit)
            NodeShape.Bar -> bar(isSideways)
            NodeShape.Cylinder -> Size(width = wide, height = high + CAP * unit * 2)
            NodeShape.Subroutine -> Size(width = wide + RING * unit * 2, height = high)
            NodeShape.Hexagon, NodeShape.Flag -> slanted(wide = wide, high = high)
            NodeShape.Parallelogram, NodeShape.ParallelogramBack -> slanted(wide = wide, high = high)
            NodeShape.Trapezoid, NodeShape.TrapezoidUpsideDown -> slanted(wide = wide, high = high)
            NodeShape.Stadium -> Size(width = wide + high / 2, height = high)
            NodeShape.Rectangle, NodeShape.Rounded, NodeShape.Note -> Size(width = wide, height = high)
            NodeShape.Person -> Size(width = wide, height = high + PERSON * unit)
        }
    }

    private fun textOf(node: FlowNode): Size {
        val kind = WordKind.Note.takeIf { node.shape == NodeShape.Note } ?: WordKind.Node
        return ruler.sizeOf(Words(text = node.label, kind = kind)).takeIf { node.label.isNotEmpty() } ?: Size.Zero
    }

    private fun diamond(text: Size): Size {
        if (text == Size.Zero) return square(CHOICE * unit)
        val width = text.width + text.height * 2 + padding
        return Size(width = width, height = width * text.height / (width - text.width) + padding)
    }

    private fun slanted(wide: Float, high: Float): Size = Size(width = wide + high, height = high)

    private fun square(side: Float): Size = Size(width = side, height = side)

    private fun bar(isSideways: Boolean): Size {
        val long = BAR_LENGTH * unit
        val short = BAR_WIDTH * unit
        return Size(width = short, height = long).takeIf { isSideways } ?: Size(width = long, height = short)
    }

    companion object {
        const val RING: Float = 6f
        const val CAP: Float = 6f
        const val PERSON: Float = 32f
        private const val POINT: Float = 16f
        private const val CHOICE: Float = 28f
        private const val BAR_LENGTH: Float = 72f
        private const val BAR_WIDTH: Float = 6f
    }
}
