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

import com.davils.kiro.ui.math.formula.FormulaFailure
import com.davils.kiro.ui.math.formula.FormulaFailureReason

private const val PRIME: Int = 0x2032

internal class TexReader(source: String) {
    private val tokens = TexTokens(source)
    private val commands = TexCommandReader(tokens = tokens, reader = this)
    private var alphabet: MathAlphabet? = null

    val failure: FormulaFailure? get() = tokens.failure

    fun read(): MathNode {
        val row = row { false }
        if (!tokens.isAtEnd) tokens.fail(FormulaFailureReason.Unexpected)
        return row
    }

    fun row(isEnd: (TexToken) -> Boolean): MathNode {
        val children = mutableListOf<MathNode>()
        while (!isEnd(tokens.next) && !isOutside(tokens.next)) {
            val level = TexCommands.levels[tokens.next.text].takeIf { tokens.next.kind == TexTokenKind.Command }
            if (level != null) tokens.take()
            val part = level?.let { found -> MathNode.Leveled(base = row(isEnd), level = found) }
            children += part ?: scripted(atom())
        }
        return children.singleOrNull() ?: MathNode.Row(children)
    }

    fun argument(): MathNode = tokens.nested {
        val isMissing = isOutside(tokens.next) || tokens.next.kind in Marks
        if (isMissing) tokens.fail(FormulaFailureReason.Incomplete)
        TexTokens.Nothing.takeIf { isMissing } ?: atom()
    }

    fun option(): MathNode? {
        if (!tokens.takeIf("[")) return null
        val option = tokens.nested { row { token -> token.kind == TexTokenKind.Character && token.text == "]" } }
        if (!tokens.takeIf("]")) tokens.fail(FormulaFailureReason.Incomplete)
        return option
    }

    fun within(letters: MathAlphabet): MathNode {
        val before = alphabet
        alphabet = letters
        val node = argument()
        alphabet = before
        return node
    }

    private fun atom(): MathNode {
        val token = tokens.next
        return when (token.kind) {
            TexTokenKind.GroupStart -> group()
            TexTokenKind.Command -> commands.read(tokens.take())
            TexTokenKind.Character -> character(tokens.take())
            TexTokenKind.Superscript, TexTokenKind.Subscript, TexTokenKind.Prime -> TexTokens.Nothing
            TexTokenKind.GroupEnd, TexTokenKind.Column, TexTokenKind.Row, TexTokenKind.End -> TexTokens.Nothing
        }
    }

    private fun group(): MathNode = tokens.nested {
        tokens.take()
        val row = row { token -> token.kind == TexTokenKind.GroupEnd }
        tokens.expect(TexTokenKind.GroupEnd)
        MathNode.Row(listOf(row))
    }

    private fun character(token: TexToken): MathNode {
        val sign = TexSymbols.signOf(token.text)
        if (sign != null) return MathNode.Symbol(code = sign.code, kind = sign.kind)
        val code = codeOf(token.text)
        val isDigit = token.text.all { character -> character in '0'..'9' }
        val letters = alphabet ?: MathAlphabet.Roman.takeIf { isDigit } ?: MathAlphabet.Italic
        return MathNode.Symbol(code = letters.letterOf(code), kind = AtomKind.Ordinary)
    }

    fun letter(symbol: TexSymbol): MathNode {
        val isSmallGreek = MathAlphabet.isSmallGreek(symbol.code)
        val letters = alphabet ?: MathAlphabet.Italic.takeIf { isSmallGreek } ?: MathAlphabet.Roman
        return MathNode.Symbol(code = letters.letterOf(symbol.code), kind = symbol.kind)
    }

    private fun scripted(base: MathNode): MathNode {
        val limits = tokens.next.takeIf { token -> token.isCommand("limits") || token.isCommand("nolimits") }
        if (limits != null) tokens.take()
        val shown = limits?.let { mode -> withLimits(base = base, hasLimits = mode.isCommand("limits")) } ?: base
        var above: MathNode? = null
        var below: MathNode? = null
        while (tokens.next.kind in Marks) {
            val mark = tokens.take()
            val isBelow = mark.kind == TexTokenKind.Subscript
            val before = below.takeIf { isBelow } ?: above.takeUnless { isBelow }
            if (before != null) tokens.fail(reason = FormulaFailureReason.Unexpected, position = mark.start)
            if (mark.kind == TexTokenKind.Superscript) above = argument()
            if (mark.kind == TexTokenKind.Subscript) below = argument()
            if (mark.kind == TexTokenKind.Prime) above = primes()
        }
        if (above == null && below == null) return shown
        return MathNode.Scripts(base = shown, above = above, below = below)
    }

    private fun primes(): MathNode {
        val prime = MathNode.Symbol(code = PRIME, kind = AtomKind.Ordinary)
        val marks = mutableListOf<MathNode>(prime)
        while (tokens.takeIf(TexTokenKind.Prime)) marks += prime
        if (tokens.takeIf(TexTokenKind.Superscript)) marks += argument()
        return MathNode.Row(marks)
    }

    private fun withLimits(base: MathNode, hasLimits: Boolean): MathNode {
        val sum = (base as? MathNode.Sum)?.run { MathNode.Sum(code = code, hasLimits = hasLimits) }
        val function = (base as? MathNode.Function)?.run { MathNode.Function(name = name, hasLimits = hasLimits) }
        return sum ?: function ?: base
    }

    private fun isOutside(token: TexToken): Boolean = token.kind in Ends

    private companion object {
        private val Marks: Set<TexTokenKind> =
            setOf(TexTokenKind.Superscript, TexTokenKind.Subscript, TexTokenKind.Prime)
        private val Ends: Set<TexTokenKind> =
            setOf(TexTokenKind.GroupEnd, TexTokenKind.Column, TexTokenKind.Row, TexTokenKind.End)
    }
}
