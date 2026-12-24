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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.davils.kiro.ui.diagram.model.internal.NodeShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object Outlines {
    private const val CORNERS: Int = 48
    private const val SLANT: Float = 0.5f

    fun of(shape: NodeShape, bounds: Rect): List<Offset> {
        val slant = bounds.height * SLANT
        return when (shape) {
            NodeShape.Diamond -> {
                listOf(bounds.topCenter, bounds.centerRight, bounds.bottomCenter, bounds.centerLeft)
            }

            NodeShape.Hexagon -> {
                listOf(
                    bounds.topLeft + across(slant),
                    bounds.topRight - across(slant),
                    bounds.centerRight,
                    bounds.bottomRight - across(slant),
                    bounds.bottomLeft + across(slant),
                    bounds.centerLeft,
                )
            }

            NodeShape.Parallelogram -> {
                slanted(bounds = bounds, top = slant, right = 0f, bottom = -slant, left = 0f)
            }

            NodeShape.ParallelogramBack -> {
                slanted(bounds = bounds, top = 0f, right = -slant, bottom = 0f, left = slant)
            }

            NodeShape.Trapezoid -> {
                slanted(bounds = bounds, top = slant, right = -slant, bottom = 0f, left = 0f)
            }

            NodeShape.TrapezoidUpsideDown -> {
                slanted(bounds = bounds, top = 0f, right = 0f, bottom = -slant, left = slant)
            }

            NodeShape.Flag -> {
                corners(bounds) + (bounds.centerLeft + across(slant))
            }

            NodeShape.Circle, NodeShape.DoubleCircle, NodeShape.Start, NodeShape.End -> {
                circle(bounds)
            }

            NodeShape.Rectangle, NodeShape.Rounded, NodeShape.Stadium, NodeShape.Subroutine -> {
                corners(bounds)
            }

            NodeShape.Cylinder, NodeShape.Note, NodeShape.Person, NodeShape.Bar -> {
                corners(bounds)
            }
        }
    }

    private fun across(x: Float): Offset = Offset(x = x, y = 0f)

    private fun corners(bounds: Rect): List<Offset> =
        listOf(bounds.topLeft, bounds.topRight, bounds.bottomRight, bounds.bottomLeft)

    private fun slanted(bounds: Rect, top: Float, right: Float, bottom: Float, left: Float): List<Offset> = listOf(
        bounds.topLeft + across(top),
        bounds.topRight + across(right),
        bounds.bottomRight + across(bottom),
        bounds.bottomLeft + across(left),
    )

    private fun circle(bounds: Rect): List<Offset> = List(CORNERS) { index ->
        val angle = 2 * PI * index / CORNERS
        val across = cos(angle) * bounds.width / 2
        val along = sin(angle) * bounds.height / 2
        bounds.center + Offset(x = across.toFloat(), y = along.toFloat())
    }
}
