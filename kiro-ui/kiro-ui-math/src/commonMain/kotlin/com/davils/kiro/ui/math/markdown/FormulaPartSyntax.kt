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

package com.davils.kiro.ui.math.markdown

import com.davils.kiro.ui.markdown.extension.InlineMatch
import com.davils.kiro.ui.markdown.extension.InlineSyntax

private const val ESCAPE: Char = '\\'

internal object FormulaPartSyntax : InlineSyntax {
    override val triggers: Set<Char> = setOf('$', ESCAPE)

    override fun read(text: String, start: Int): InlineMatch? {
        val isDollar = text[start] == '$'
        val marks = FormulaMarks.Paired.firstOrNull { paired -> text.startsWith(paired.open, startIndex = start) }
            ?: FormulaMarks.Dollar.takeIf { isDollar }
        return marks?.let { found -> match(text = text, start = start, marks = found) }
    }

    private fun match(text: String, start: Int, marks: FormulaMarks): InlineMatch? {
        val from = start + marks.open.length
        val end = endOf(text = text, from = from, marks = marks)
        val formula = end?.let { index -> text.substring(startIndex = from, endIndex = index) }.orEmpty()
        val isLoose = marks == FormulaMarks.Dollar && !isTight(text = text, start = from, formula = formula)
        if (end == null || formula.isBlank() || isLoose) return null
        val last = end + marks.close.length
        val source = text.substring(startIndex = start, endIndex = last)
        val part = FormulaPart(source = source, formula = formula.trim(), isDisplay = marks.isDisplay)
        return InlineMatch(inline = part, end = last)
    }

    private fun endOf(text: String, from: Int, marks: FormulaMarks): Int? {
        var index = from
        while (index < text.length) {
            val isEnd = text.startsWith(prefix = marks.close, startIndex = index)
            val isAgain = text.startsWith(prefix = marks.open, startIndex = index)
            if (isEnd || isAgain) return index.takeIf { isEnd }
            index += 2.takeIf { text[index] == ESCAPE } ?: 1
        }
        return null
    }

    private fun isTight(text: String, start: Int, formula: String): Boolean {
        val isPrice = text.getOrNull(start + formula.length + 1)?.isDigit() == true
        return formula.trim() == formula && !isPrice
    }
}
