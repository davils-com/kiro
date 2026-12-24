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

package com.davils.kiro.ui.math.layout.internal

import com.davils.kiro.ui.math.tex.internal.MathNode

internal class ScriptLayout(private val layout: MathLayout) {
    fun sum(node: MathNode.Sum, style: MathStyle): MathBox {
        val size = GlyphBook.constant(MathConstant.DisplayOperatorMinHeight).takeIf { style.isDisplay } ?: 0f
        return Stretching.centered(code = node.code, size = size, style = style)
    }

    fun scripts(node: MathNode.Scripts, style: MathStyle): MathBox {
        val sum = node.base as? MathNode.Sum
        val function = node.base as? MathNode.Function
        val isLimited = sum?.hasLimits == true || function?.hasLimits == true
        val isStacked = (isLimited && style.isDisplay).or(node.base is MathNode.Brace)
        if (isStacked) return stacked(base = node.base, above = node.above, below = node.below, style = style)
        val base = layout.layout(node = node.base, style = style)
        val above = node.above?.let { script -> layout.layout(node = script, style = style.above()) }
        val below = node.below?.let { script -> layout.layout(node = script, style = style.below()) }
        val tuck = base.slant.takeIf { sum != null } ?: 0f
        return beside(base = base, above = above, below = below, tuck = tuck, style = style)
    }

    fun stack(node: MathNode.Stack, style: MathStyle): MathBox =
        stacked(base = node.base, above = node.above, below = node.below, style = style)

    private fun beside(base: MathBox, above: MathBox?, below: MathBox?, tuck: Float, style: MathStyle): MathBox {
        val shifts = ScriptShifts.of(base = base, above = above, below = below, style = style)
        val behind = base.width + style.of(MathConstant.SpaceAfterScript)
        val upper = above?.let { box -> PlacedBox(box = box, x = base.width + base.slant - tuck, y = shifts.up) }
        val lower = below?.let { box -> PlacedBox(box = box, x = base.width - tuck, y = -shifts.down) }
        val widths = listOfNotNull(upper, lower).map { placed -> placed.x + placed.box.width - base.width }
        return MathBox.of(
            children = listOfNotNull(PlacedBox(box = base, x = 0f, y = 0f), upper, lower),
            width = behind + (widths.maxOrNull() ?: 0f),
        )
    }

    private fun stacked(base: MathNode, above: MathNode?, below: MathNode?, style: MathStyle): MathBox {
        val middle = layout.layout(node = base, style = style)
        val upper = above?.let { script -> layout.layout(node = script, style = style.above()) }
        val lower = below?.let { script -> layout.layout(node = script, style = style.below()) }
        val width = maxOf(a = middle.width, b = upper?.width ?: 0f, c = lower?.width ?: 0f)
        val rise = upper?.let { box ->
            val gap = box.depth + style.of(MathConstant.UpperLimitGapMin)
            middle.height + maxOf(a = gap, b = style.of(MathConstant.UpperLimitBaselineRiseMin))
        }
        val drop = lower?.let { box ->
            val gap = box.height + style.of(MathConstant.LowerLimitGapMin)
            middle.depth + maxOf(a = gap, b = style.of(MathConstant.LowerLimitBaselineDropMin))
        }
        val slant = middle.slant / 2
        val placed = listOfNotNull(
            PlacedBox(box = middle, x = (width - middle.width) / 2, y = 0f),
            upper?.let { box -> PlacedBox(box = box, x = (width - box.width) / 2 + slant, y = rise ?: 0f) },
            lower?.let { box -> PlacedBox(box = box, x = (width - box.width) / 2 - slant, y = -(drop ?: 0f)) },
        )
        return MathBox.of(children = placed, width = width)
    }
}
