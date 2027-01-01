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

package com.davils.kiro.ui.terminal.drawing.internal

import androidx.compose.ui.graphics.Path
import kotlin.math.max

private const val BEFORE: Int = 3

private const val OPPOSITE: Int = 2

private const val AFTER: Int = 1

internal class CrossShapes private constructor(private val weights: List<Int>, private val box: SignBox) {
    private val path = Path()
    private val flat = CrossBand(middle = box.middleX, box = box)
    private val upright = CrossBand(middle = box.middleY, box = box)

    private fun draw(): SignShape {
        CrossSide.entries.filter { side -> weightOf(side) != NO_LINE }.forEach(::arm)
        return SignShape(path)
    }

    private fun weightOf(side: CrossSide): Int = weights[side.ordinal]

    private fun arm(side: CrossSide) {
        val before = weightOf(side.turned(BEFORE))
        val after = weightOf(side.turned(AFTER))
        if (weightOf(side) != DOUBLE) return stroke(side = side, offset = 0, inner = innerOf(side, before, after))
        stroke(side = side, offset = side.beforeOffset, inner = innerBeside(side = side, near = before, far = after))
        stroke(side = side, offset = -side.beforeOffset, inner = innerBeside(side = side, near = after, far = before))
    }

    private fun innerOf(side: CrossSide, before: Int, after: Int): Int {
        val isThrough = weightOf(side.turned(OPPOSITE)) != NO_LINE
        val crossing = max(a = before, b = after)
        val isInner = crossing == DOUBLE && before != NO_LINE && after != NO_LINE
        if (isThrough || crossing == NO_LINE) return middleOf(side)
        return innerEdge(side).takeIf { isInner } ?: outerEdge(side, crossing)
    }

    private fun innerBeside(side: CrossSide, near: Int, far: Int): Int {
        if (near == DOUBLE) return innerEdge(side)
        val crossing = near.takeIf { weight -> weight != NO_LINE } ?: far
        return middleOf(side).takeIf { crossing == NO_LINE } ?: outerEdge(side, crossing)
    }

    private fun bandOf(side: CrossSide): CrossBand = flat.takeIf { side.isFlat } ?: upright

    private fun middleOf(side: CrossSide): Int = box.middleX.takeIf { side.isFlat } ?: box.middleY

    private fun innerEdge(side: CrossSide): Int {
        val band = bandOf(side)
        return band.innerStart().takeIf { side.isForward } ?: band.innerEnd()
    }

    private fun outerEdge(side: CrossSide, weight: Int): Int {
        val band = bandOf(side)
        return band.startOf(weight).takeIf { side.isForward } ?: band.endOf(weight)
    }

    private fun stroke(side: CrossSide, offset: Int, inner: Int) {
        val weight = weightOf(side)
        val across = (upright.takeIf { side.isFlat } ?: flat).at(offset, weight)
        val beyond = across + box.thicknessOf(weight)
        val end = box.width.takeIf { side.isFlat } ?: box.height
        val from = inner.takeIf { side.isForward } ?: 0
        val to = end.takeIf { side.isForward } ?: inner
        if (side.isFlat) path.box(left = from, top = across, right = to, bottom = beyond)
        if (!side.isFlat) path.box(left = across, top = from, right = beyond, bottom = to)
    }

    companion object {
        fun of(code: Int, box: SignBox): SignShape? {
            val weights = SignLines.of(code)?.map { weight -> weight - '0' }
            return weights?.let { found -> CrossShapes(weights = found, box = box).draw() }
        }
    }
}
