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

package com.davils.kiro.ui.math.speech.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.math.formula.ParsedFormula
import com.davils.kiro.ui.math.tex.internal.MathAlphabet
import com.davils.kiro.ui.math.tex.internal.MathNode
import com.davils.kiro.ui.math.tex.internal.textOf
import com.davils.kiro.ui.math.texts.MathTexts

internal class FormulaSpeech(private val formats: Formats) {
    private val texts = MathTexts.spoken

    fun of(node: MathNode): String = when (node) {
        is MathNode.Sign -> signOf(node)
        is MathNode.Decorated -> decoratedOf(node)
        is MathNode.Row -> joined(node.children)
        is MathNode.Fraction -> say(texts.fraction(above = of(node.numerator), below = of(node.denominator)))
        is MathNode.Root -> rootOf(node)
        is MathNode.Scripts -> scriptsOf(node)
        is MathNode.Stack -> scriptsOf(MathNode.Scripts(base = node.base, above = node.above, below = node.below))
        is MathNode.Fence -> fenceOf(node)
        is MathNode.Grid -> gridOf(node)
    }

    private fun signOf(node: MathNode.Sign): String = when (node) {
        is MathNode.Symbol -> symbolOf(node.code)
        is MathNode.Sum -> symbolOf(node.code)
        is MathNode.Function -> node.name
        is MathNode.Words -> node.text
        is MathNode.Delimiter -> node.code?.let(::textOf).orEmpty()
        is MathNode.Space -> ""
    }

    private fun decoratedOf(node: MathNode.Decorated): String {
        val base = of(node.base)
        return when (node) {
            is MathNode.Accent -> joinedTexts(listOf(base, SpokenSigns.Accents[node.code]?.let(::say).orEmpty()))
            is MathNode.Line -> say(texts.line(base))
            is MathNode.Negated -> say(texts.not(base))
            is MathNode.Brace, is MathNode.Frame, is MathNode.Leveled -> base
            is MathNode.Hidden -> ""
        }
    }

    private fun rootOf(node: MathNode.Root): String {
        val body = of(node.body)
        val degree = node.degree?.let(::of) ?: return say(texts.root(body))
        return say(texts.degreeRoot(degree = degree, body = body))
    }

    private fun scriptsOf(node: MathNode.Scripts): String {
        val base = of(node.base)
        val isRange = node.base is MathNode.Sum || node.base is MathNode.Function
        val below = node.below?.let(::of)
        val above = node.above?.let(::of)
        val start = below?.let { script ->
            say(texts.from(base = base, below = script).takeIf { isRange } ?: texts.below(base = base, script = script))
        } ?: base
        return above?.let { script ->
            say(texts.to(base = start, above = script).takeIf { isRange } ?: powerOf(base = start, script = script))
        } ?: start
    }

    private fun powerOf(base: String, script: String): Message {
        val prime = symbolOf(SpokenSigns.PRIME) to texts.prime(base)
        val short = mapOf("2" to texts.squared(base), "3" to texts.cubed(base), prime)
        return short[script] ?: texts.power(base = base, script = script)
    }

    private fun fenceOf(node: MathNode.Fence): String {
        val middles = node.middles.map(::textOf)
        val parts = node.parts.flatMapIndexed { index, part -> listOfNotNull(of(part), middles.getOrNull(index)) }
        val opening = node.opening?.let(::textOf).orEmpty()
        val closing = node.closing?.let(::textOf).orEmpty()
        return joinedTexts(listOf(opening, joinedTexts(parts), closing))
    }

    private fun gridOf(node: MathNode.Grid): String {
        val rows = node.rows.map { row -> joined(row) }
        val columns = node.rows.maxOf { row -> row.size }
        val cells = rows.joinToString("; ")
        return say(texts.grid(rows = rows.size.toLong(), columns = columns.toLong(), cells = cells))
    }

    private fun joined(nodes: List<MathNode>): String = joinedTexts(nodes.map(::of))

    private fun joinedTexts(parts: List<String>): String = parts.filter(String::isNotEmpty).joinToString(" ")

    private fun symbolOf(code: Int): String {
        val plain = MathAlphabet.plainOf(code)
        return SpokenSigns.Symbols[plain]?.let(::say) ?: textOf(plain)
    }

    private fun say(message: Message): String = message.text(formats)
}

@Composable
internal fun rememberSpeech(formula: ParsedFormula): String {
    val formats = LocalFormats.current
    return remember(formula, formats) { FormulaSpeech(formats).of(formula.root) }
}
