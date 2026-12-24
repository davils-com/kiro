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

private const val SLASH: Int = 0x338
private const val BRACE_ABOVE: Int = 0x23DE
private const val BRACE_BELOW: Int = 0x23DF
private const val FRAME_GAP: Float = 0.3f

internal class DecorationLayout(private val layout: MathLayout) {
    fun decorated(node: MathNode.Decorated, style: MathStyle): MathBox = when (node) {
        is MathNode.Accent -> accent(node = node, style = style)
        is MathNode.Line -> line(node = node, style = style)
        is MathNode.Brace -> brace(node = node, style = style)
        is MathNode.Negated -> negated(node = node, style = style)
        is MathNode.Frame -> frame(node = node, style = style)
        is MathNode.Hidden -> hidden(node = node, style = style)
        is MathNode.Leveled -> leveled(node = node, style = style)
    }

    private fun accent(node: MathNode.Accent, style: MathStyle): MathBox {
        val base = layout.layout(node = node.base, style = style.cramped())
        val wide = Stretching.wide(code = node.code, size = base.width, scale = style.scale, isLeast = false)
        val mark = wide.takeIf { node.isWide } ?: layout.symbol(code = node.code, style = style)
        val rise = (base.height - style.of(MathConstant.AccentBaseHeight)).coerceAtLeast(0f)
        val narrow = base.accent - mark.accent
        val x = narrow.takeUnless { node.isWide } ?: middle(outer = base.width, inner = mark.width)
        val placed = listOf(
            PlacedBox(box = base, x = 0f, y = 0f),
            PlacedBox(box = mark, x = x, y = rise),
        )
        return MathBox.of(children = placed, width = base.width)
    }

    private fun line(node: MathNode.Line, style: MathStyle): MathBox {
        val base = layout.layout(node = node.base, style = style.cramped())
        val thickness = style.of(MathConstant.OverbarRuleThickness)
        val gap = style.of(MathConstant.OverbarVerticalGap)
        val bar = MathBox.bar(width = base.width, height = thickness)
        val above = base.height + gap
        val below = -base.depth - gap - thickness
        val y = above.takeIf { node.isAbove } ?: below
        val placed = listOf(PlacedBox(box = base, x = 0f, y = 0f), PlacedBox(box = bar, x = 0f, y = y))
        return MathBox.of(children = placed, width = base.width)
    }

    private fun brace(node: MathNode.Brace, style: MathStyle): MathBox {
        val base = layout.layout(node = node.base, style = style.cramped())
        val code = BRACE_ABOVE.takeIf { node.isAbove } ?: BRACE_BELOW
        val mark = Stretching.wide(code = code, size = base.width, scale = style.scale, isLeast = true)
        val width = maxOf(a = base.width, b = mark.width)
        val gap = style.of(MathConstant.OverbarVerticalGap)
        val above = base.height + gap + mark.depth
        val below = -base.depth - gap - mark.height
        val y = above.takeIf { node.isAbove } ?: below
        val placed = listOf(
            PlacedBox(box = base, x = middle(outer = width, inner = base.width), y = 0f),
            PlacedBox(box = mark, x = middle(outer = width, inner = mark.width), y = y),
        )
        return MathBox.of(children = placed, width = width)
    }

    private fun negated(node: MathNode.Negated, style: MathStyle): MathBox {
        val base = layout.layout(node = node.base, style = style)
        val slash = layout.symbol(code = SLASH, style = style)
        val placed = listOf(
            PlacedBox(box = base, x = 0f, y = 0f),
            PlacedBox(box = slash, x = base.width / 2 - slash.accent, y = 0f),
        )
        return MathBox.of(children = placed, width = base.width)
    }

    private fun frame(node: MathNode.Frame, style: MathStyle): MathBox {
        val base = layout.layout(node = node.base, style = style)
        val gap = FRAME_GAP * style.scale
        val line = style.of(MathConstant.OverbarRuleThickness)
        val width = base.width + (gap + line) * 2
        val height = base.total + (gap + line) * 2
        val bottom = -base.depth - gap - line
        val across = MathBox.bar(width = width, height = line)
        val upright = MathBox.bar(width = line, height = height)
        val placed = listOf(
            PlacedBox(box = base, x = gap + line, y = 0f),
            PlacedBox(box = across, x = 0f, y = bottom),
            PlacedBox(box = across, x = 0f, y = bottom + height - line),
            PlacedBox(box = upright, x = 0f, y = bottom),
            PlacedBox(box = upright, x = width - line, y = bottom),
        )
        return MathBox.of(children = placed, width = width)
    }

    private fun hidden(node: MathNode.Hidden, style: MathStyle): MathBox {
        val base = layout.layout(node = node.base, style = style)
        return MathBox(width = base.width, height = base.height, depth = base.depth)
    }

    private fun leveled(node: MathNode.Leveled, style: MathStyle): MathBox {
        val own = MathStyle(level = node.level, isCramped = style.isCramped)
        return layout.layout(node = node.base, style = own)
    }

    private fun middle(outer: Float, inner: Float): Float = (outer - inner) / 2
}
