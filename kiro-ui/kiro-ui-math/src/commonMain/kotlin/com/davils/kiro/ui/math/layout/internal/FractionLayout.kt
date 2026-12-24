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

private const val ROOT: Int = 0x221A
private const val SIDE_GAP: Float = 0.12f

internal class FractionLayout(private val layout: MathLayout) {
    fun fraction(node: MathNode.Fraction, style: MathStyle): MathBox {
        val own = node.level?.let { level -> MathStyle(level = level, isCramped = style.isCramped) } ?: style
        val upper = layout.layout(node = node.numerator, style = own.numerator())
        val lower = layout.layout(node = node.denominator, style = own.denominator())
        val shifts = shiftsOf(upper = upper, lower = lower, style = own).takeIf { node.hasRule }
            ?: stackShiftsOf(upper = upper, lower = lower, style = own)
        val side = SIDE_GAP * own.scale
        val inner = maxOf(a = upper.width, b = lower.width)
        val thickness = own.of(MathConstant.FractionRuleThickness)
        val axis = own.of(MathConstant.AxisHeight)
        val bar = MathBox.bar(width = inner, height = thickness)
        val placed = listOfNotNull(
            PlacedBox(box = upper, x = side + (inner - upper.width) / 2, y = shifts.up),
            PlacedBox(box = bar, x = side, y = axis - thickness / 2).takeIf { node.hasRule },
            PlacedBox(box = lower, x = side + (inner - lower.width) / 2, y = -shifts.down),
        )
        return MathBox.of(children = placed, width = inner + side * 2)
    }

    fun root(node: MathNode.Root, style: MathStyle): MathBox {
        val body = layout.layout(node = node.body, style = style.cramped())
        val thickness = style.of(MathConstant.RadicalRuleThickness)
        val least = style.of(
            display = MathConstant.RadicalDisplayStyleVerticalGap,
            text = MathConstant.RadicalVerticalGap,
        )
        val needed = body.total + least + thickness
        val sign = Stretching.tall(code = ROOT, size = needed, scale = style.scale)
        val gap = least + (sign.total - needed).coerceAtLeast(0f) / 2
        val top = body.height + gap + thickness
        val degree = node.degree?.let { index -> layout.layout(node = index, style = style.below().above()) }
        val bottom = top - sign.total
        val raise = GlyphBook.constant(MathConstant.RadicalDegreeBottomRaisePercent) * sign.total
        val before = style.of(MathConstant.RadicalKernBeforeDegree)
        val after = style.of(MathConstant.RadicalKernAfterDegree)
        val left = degree?.let { box -> (before + box.width + after).coerceAtLeast(0f) } ?: 0f
        val bar = MathBox.bar(width = body.width, height = thickness)
        val placed = listOfNotNull(
            degree?.let { box -> PlacedBox(box = box, x = before, y = bottom + raise + box.depth) },
            PlacedBox(box = sign, x = left, y = top - sign.height),
            PlacedBox(box = bar, x = left + sign.width, y = top - thickness),
            PlacedBox(box = body, x = left + sign.width, y = 0f),
        )
        val box = MathBox.of(children = placed, width = left + sign.width + body.width)
        val height = box.height + style.of(MathConstant.RadicalExtraAscender)
        return MathBox(width = box.width, height = height, depth = box.depth, children = placed)
    }

    private fun shiftsOf(upper: MathBox, lower: MathBox, style: MathStyle): ScriptShifts {
        val axis = style.of(MathConstant.AxisHeight)
        val half = style.of(MathConstant.FractionRuleThickness) / 2
        val above = style.of(
            display = MathConstant.FractionNumDisplayStyleGapMin,
            text = MathConstant.FractionNumeratorGapMin,
        )
        val below = style.of(
            display = MathConstant.FractionDenomDisplayStyleGapMin,
            text = MathConstant.FractionDenominatorGapMin,
        )
        val up = style.of(
            display = MathConstant.FractionNumeratorDisplayStyleShiftUp,
            text = MathConstant.FractionNumeratorShiftUp,
        )
        val down = style.of(
            display = MathConstant.FractionDenominatorDisplayStyleShiftDown,
            text = MathConstant.FractionDenominatorShiftDown,
        )
        return ScriptShifts(
            up = maxOf(a = up, b = axis + half + above + upper.depth),
            down = maxOf(a = down, b = lower.height + below + half - axis),
        )
    }

    private fun stackShiftsOf(upper: MathBox, lower: MathBox, style: MathStyle): ScriptShifts {
        val up = style.of(display = MathConstant.StackTopDisplayStyleShiftUp, text = MathConstant.StackTopShiftUp)
        val down = style.of(
            display = MathConstant.StackBottomDisplayStyleShiftDown,
            text = MathConstant.StackBottomShiftDown,
        )
        val least = style.of(display = MathConstant.StackDisplayStyleGapMin, text = MathConstant.StackGapMin)
        val missing = (least - (up - upper.depth - (lower.height - down))).coerceAtLeast(0f) / 2
        return ScriptShifts(up = up + missing, down = down + missing)
    }
}
