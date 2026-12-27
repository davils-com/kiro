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

import com.davils.kiro.ui.math.tex.internal.AtomKind
import com.davils.kiro.ui.math.tex.internal.MathNode
import com.davils.kiro.ui.math.tex.internal.textOf

private const val FENCE_SHARE: Float = 0.901f
private const val FENCE_SHORTFALL: Float = 0.5f

internal class MathLayout(private val ruler: WordRuler) {
    private val scripts = ScriptLayout(this)
    private val fractions = FractionLayout(this)
    private val grids = GridLayout(this)
    private val decorations = DecorationLayout(this)

    fun layout(node: MathNode, style: MathStyle): MathBox = when (node) {
        is MathNode.Sign -> sign(node = node, style = style)
        is MathNode.Decorated -> decorations.decorated(node = node, style = style)
        is MathNode.Row -> row(node = node, style = style)
        is MathNode.Fraction -> fractions.fraction(node = node, style = style)
        is MathNode.Root -> fractions.root(node = node, style = style)
        is MathNode.Scripts -> scripts.scripts(node = node, style = style)
        is MathNode.Stack -> scripts.stack(node = node, style = style)
        is MathNode.Fence -> fence(node = node, style = style)
        is MathNode.Grid -> grids.grid(node = node, style = style)
    }

    private fun sign(node: MathNode.Sign, style: MathStyle): MathBox = when (node) {
        is MathNode.Symbol -> symbol(code = node.code, style = style)
        is MathNode.Sum -> scripts.sum(node = node, style = style)
        is MathNode.Function -> words(text = node.name, style = style)
        is MathNode.Words -> words(node = node, style = style)
        is MathNode.Delimiter -> delimiter(node = node, style = style)
        is MathNode.Space -> MathBox.space(node.width * style.scale)
        is MathNode.Switch -> MathBox.Empty
    }

    fun symbol(code: Int, style: MathStyle): MathBox {
        val glyph = GlyphBook.glyph(code)
        val text = MathInk.Words(text = textOf(code), scale = style.scale, isBold = false, isItalic = false)
        return glyph?.let { found -> MathBox.shape(glyph = found, scale = style.scale) } ?: ruler.measure(text)
    }

    private fun words(text: String, style: MathStyle): MathBox {
        val parts = text.map { character ->
            val space = MathBox.space(style.scale * WORD_GAP).takeIf { character == ' ' }
            space ?: symbol(code = character.code, style = style)
        }
        return MathBox.row(parts)
    }

    private fun words(node: MathNode.Words, style: MathStyle): MathBox = ruler.measure(
        MathInk.Words(text = node.text, scale = style.scale, isBold = node.isBold, isItalic = node.isItalic),
    )

    private fun row(node: MathNode.Row, style: MathStyle): MathBox {
        val kinds = Spacing.settled(node.children.map(::kindOf))
        val boxes = mutableListOf<MathBox>()
        var before: AtomKind? = null
        var current = style
        node.children.forEachIndexed { index, child ->
            val kind = kinds[index]
            val gap = gapOf(before = before, kind = kind, style = current)
            if (gap > 0f) boxes += MathBox.space(gap)
            boxes += layout(node = child, style = current)
            current = (child as? MathNode.Switch)?.let { found -> current.at(found.level) } ?: current
            before = kind ?: before
        }
        return boxes.singleOrNull() ?: MathBox.row(boxes)
    }

    private fun gapOf(before: AtomKind?, kind: AtomKind?, style: MathStyle): Float {
        if (before == null || kind == null) return 0f
        return Spacing.between(left = before, right = kind, style = style)
    }

    private fun fence(node: MathNode.Fence, style: MathStyle): MathBox {
        val parts = node.parts.map { part -> layout(node = part, style = style) }
        val axis = style.of(MathConstant.AxisHeight)
        val height = parts.maxOf { part -> part.height }
        val depth = parts.maxOf { part -> part.depth }
        val reach = maxOf(a = height - axis, b = depth + axis) * 2
        val size = maxOf(a = reach * FENCE_SHARE, b = reach - FENCE_SHORTFALL * style.scale)
        val signs = { code: Int? ->
            code?.let { found -> Stretching.centered(code = found, size = size, style = style) }
        }
        val gap = MathBox.space(NULL_GAP * style.scale)
        val middles = node.middles.map(signs)
        val inner = parts.flatMapIndexed { index, part -> listOfNotNull(part, middles.getOrNull(index)) }
        val opening = signs(node.opening) ?: gap
        val closing = signs(node.closing) ?: gap
        val row = buildList {
            add(opening)
            addAll(inner)
            add(closing)
        }
        return MathBox.row(row)
    }

    private fun delimiter(node: MathNode.Delimiter, style: MathStyle): MathBox =
        node.code?.let { code -> Stretching.centered(code = code, size = node.size, style = style) } ?: MathBox.Empty

    private fun kindOf(node: MathNode): AtomKind? = when (node) {
        is MathNode.Symbol -> node.kind
        is MathNode.Delimiter -> node.kind
        is MathNode.Stack -> node.kind
        is MathNode.Scripts -> kindOf(node.base)
        is MathNode.Negated -> kindOf(node.base)
        is MathNode.Sum, is MathNode.Function -> AtomKind.Operator
        is MathNode.Fraction, is MathNode.Fence -> AtomKind.Inner
        is MathNode.Space, is MathNode.Switch -> null
        is MathNode.Row, is MathNode.Words, is MathNode.Root, is MathNode.Accent, is MathNode.Line -> AtomKind.Ordinary
        is MathNode.Brace, is MathNode.Frame, is MathNode.Hidden -> AtomKind.Ordinary
        is MathNode.Grid -> AtomKind.Ordinary
    }

    private companion object {
        private const val WORD_GAP: Float = 0.25f
        private const val NULL_GAP: Float = 0.12f
    }
}
