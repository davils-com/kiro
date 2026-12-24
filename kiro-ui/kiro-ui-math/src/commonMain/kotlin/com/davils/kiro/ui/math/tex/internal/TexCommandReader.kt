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

package com.davils.kiro.ui.math.tex.internal

import com.davils.kiro.ui.math.Limits
import com.davils.kiro.ui.math.formula.FormulaFailureReason

private const val DEFINED: Int = 0x2254
private const val NO_DELIMITER: String = "."

internal class TexCommandReader(private val tokens: TexTokens, private val reader: TexReader) {
    private val decorations: Map<String, () -> MathNode> = mapOf(
        "overline" to { MathNode.Line(base = reader.argument(), isAbove = true) },
        "underline" to { MathNode.Line(base = reader.argument(), isAbove = false) },
        "overbrace" to { MathNode.Brace(base = reader.argument(), isAbove = true) },
        "underbrace" to { MathNode.Brace(base = reader.argument(), isAbove = false) },
        "not" to { MathNode.Negated(reader.argument()) },
        "boxed" to { MathNode.Frame(reader.argument()) },
        "phantom" to { MathNode.Hidden(reader.argument()) },
        "overset" to { stacked(isAbove = true) },
        "stackrel" to { stacked(isAbove = true) },
        "underset" to { stacked(isAbove = false) },
    )

    private val structures: Map<String, () -> MathNode> = mapOf(
        "sqrt" to ::root,
        "left" to ::fence,
        "begin" to ::grid,
        "coloneq" to { MathNode.Symbol(code = DEFINED, kind = AtomKind.Relation) },
    )

    fun read(command: TexToken): MathNode {
        val name = command.text
        val symbol = TexSymbols.commands[name]
        val node = symbol?.let(reader::letter) ?: letters(name) ?: decorated(name) ?: structured(name) ?: spaced(name)
        if (node == null) tokens.fail(reason = FormulaFailureReason.UnknownCommand, position = command.start)
        return node ?: TexTokens.Nothing
    }

    private fun letters(name: String): MathNode? {
        val sum = TexSymbols.sums[name]
        val function = name.takeIf { found -> found in TexCommands.functions }
        val limits = TexCommands.limits[name]
        val alphabet = TexCommands.alphabets[name]
        return sum?.let { code -> MathNode.Sum(code = code, hasLimits = code !in Integrals) }
            ?: function?.let { found -> MathNode.Function(name = found, hasLimits = false) }
            ?: limits?.let { found -> MathNode.Function(name = found, hasLimits = true) }
            ?: alphabet?.let(reader::within)
            ?: words(name)
    }

    private fun words(name: String): MathNode? {
        val isOperator = name == "operatorname"
        val isText = name in TexCommands.words || isOperator
        val text = tokens.takeIf { isText }?.rawGroup() ?: return null
        val function = MathNode.Function(name = text, hasLimits = false)
        return function.takeIf { isOperator }
            ?: MathNode.Words(text = text, isBold = name == "textbf", isItalic = name == "textit")
    }

    private fun decorated(name: String): MathNode? {
        val accent = TexCommands.accents[name]
        val wide = TexCommands.wideAccents[name]
        val code = accent ?: wide ?: return decorations[name]?.invoke()
        return MathNode.Accent(base = reader.argument(), code = code, isWide = wide != null)
    }

    private fun structured(name: String): MathNode? {
        val size = TexCommands.sizes[name.trimEnd('l', 'r', 'm')]
        val isFraction = name in TexCommands.fractions
        val isBinomial = name in TexCommands.binomials
        return structures[name]?.invoke()
            ?: name.takeIf { isFraction }?.let { fraction(level = TexCommands.fractions[name], hasRule = true) }
            ?: name.takeIf { isBinomial }?.let { binomial(TexCommands.binomials[name]) }
            ?: size?.let { found -> sized(name = name, size = found) }
    }

    private fun spaced(name: String): MathNode? = TexCommands.spaces[name]?.let(MathNode::Space)

    private fun fraction(level: MathLevel?, hasRule: Boolean): MathNode = MathNode.Fraction(
        numerator = reader.argument(),
        denominator = reader.argument(),
        hasRule = hasRule,
        level = level,
    )

    private fun binomial(level: MathLevel?): MathNode = MathNode.Fence(
        opening = '('.code,
        parts = listOf(fraction(level = level, hasRule = false)),
        middles = emptyList(),
        closing = ')'.code,
    )

    private fun root(): MathNode {
        val degree = reader.option()
        return MathNode.Root(body = reader.argument(), degree = degree)
    }

    private fun stacked(isAbove: Boolean): MathNode {
        val mark = reader.argument()
        val base = reader.argument()
        val kind = (base as? MathNode.Symbol)?.kind ?: AtomKind.Relation
        return MathNode.Stack(
            base = base,
            above = mark.takeIf { isAbove },
            below = mark.takeUnless { isAbove },
            kind = kind,
        )
    }

    private fun sized(name: String, size: Float): MathNode {
        val kinds = mapOf('l' to AtomKind.Opening, 'r' to AtomKind.Closing, 'm' to AtomKind.Relation)
        return MathNode.Delimiter(code = delimiter(), size = size, kind = kinds[name.last()] ?: AtomKind.Ordinary)
    }

    private fun fence(): MathNode = tokens.nested {
        val opening = delimiter()
        val parts = mutableListOf<MathNode>()
        val middles = mutableListOf<Int>()
        val isPart = { token: TexToken -> token.isCommand("middle") || token.isCommand("right") }
        parts += reader.row(isPart)
        while (tokens.next.isCommand("middle")) {
            tokens.take()
            delimiter()?.let(middles::add)
            parts += reader.row(isPart)
        }
        if (!tokens.next.isCommand("right")) tokens.fail(FormulaFailureReason.Incomplete)
        tokens.take()
        MathNode.Fence(opening = opening, parts = parts, middles = middles, closing = delimiter())
    }

    private fun delimiter(): Int? {
        if (tokens.failure != null) return null
        val token = tokens.take()
        val code = Delimiters[token.text] ?: TexSymbols.commands[token.text]?.code
        val isKnown = token.text == NO_DELIMITER || code in Stretching
        if (!isKnown) tokens.fail(reason = FormulaFailureReason.Unexpected, position = token.start)
        return code
    }

    private fun grid(): MathNode {
        val start = tokens.next.start
        val name = tokens.rawGroup()
        val look = GridLooks[name]
        val columns = name.takeIf { found -> found == "array" || found == "alignedat" }?.let { tokens.rawGroup() }
        if (look == null) tokens.fail(reason = FormulaFailureReason.UnknownCommand, position = start)
        val own = look?.withColumns(columns.orEmpty()) ?: return TexTokens.Nothing
        return rowsOf(name = name, look = own)
    }

    private fun rowsOf(name: String, look: GridLook): MathNode = tokens.nested {
        val rows = mutableListOf<List<MathNode>>()
        do rows += line(look.isPaired) while (tokens.takeIf(TexTokenKind.Row))
        if (!tokens.next.isCommand("end")) tokens.fail(FormulaFailureReason.Incomplete)
        val position = tokens.take().start
        val isClosed = tokens.failure == null && tokens.rawGroup() == name
        if (!isClosed) tokens.fail(reason = FormulaFailureReason.Incomplete, position = position)
        val isEmptyEnd = rows.last().all { cell -> cell is MathNode.Row && cell.children.isEmpty() }
        MathNode.Grid(rows = rows.dropLast(1.takeIf { isEmptyEnd && rows.size > 1 } ?: 0), look = look)
    }

    private fun line(isPaired: Boolean): List<MathNode> {
        val cells = mutableListOf<MathNode>()
        do cells += cell(isBehind = isPaired && cells.size % 2 == 1) while (tokens.takeIf(TexTokenKind.Column))
        if (cells.size > Limits.COLUMNS) tokens.fail(FormulaFailureReason.TooComplex)
        return cells
    }

    private fun cell(isBehind: Boolean): MathNode {
        val cell = reader.row { token -> token.isCommand("end") }
        val parts = (cell as? MathNode.Row)?.children ?: listOf(cell)
        return cell.takeUnless { isBehind } ?: MathNode.Row(listOf(TexTokens.Nothing) + parts)
    }

    private fun GridLook.withColumns(columns: String): GridLook {
        val own = columns.mapNotNull { side -> Sides[side] }
        return GridLook(
            sides = own.ifEmpty { sides },
            gaps = gaps,
            level = level,
            leading = leading,
            opening = opening,
            closing = closing,
            isPaired = isPaired,
        )
    }

    private companion object {
        private val Integrals: IntRange = 0x222B..0x2230
        private val Sides: Map<Char, ColumnSide> =
            mapOf('l' to ColumnSide.Start, 'c' to ColumnSide.Center, 'r' to ColumnSide.End)
        private val Delimiters: Map<String, Int> =
            listOf("(", ")", "[", "]", "|", "/").associateWith { sign -> sign.first().code } +
                mapOf("<" to 0x27E8, ">" to 0x27E9, "|" to '|'.code)
        private val Stretching: Set<Int?> = setOf(
            '('.code, ')'.code, '['.code, ']'.code, '{'.code, '}'.code, '|'.code, '/'.code, '\\'.code, 0x2016, 0x27E8,
            0x27E9, 0x230A, 0x230B, 0x2308, 0x2309, 0x2191, 0x2193, 0x2195, 0x21D1, 0x21D3, 0x21D5, 0x27EE, 0x27EF,
            0x231C, 0x231D, 0x231E, 0x231F,
        )
    }
}
