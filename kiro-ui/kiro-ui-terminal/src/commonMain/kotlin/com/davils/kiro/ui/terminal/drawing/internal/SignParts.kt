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

import com.davils.kiro.ui.terminal.screen.ScreenRun

private const val FIRST_SHAPE: Char = '\u2500'

private const val FIRST_HIGH: Char = '\uD800'

private const val LAST_HIGH: Char = '\uDBFF'

private const val FIRST_LOW: Char = '\uDC00'

private const val PLANE: Int = 0x10000

private const val PLANE_BITS: Int = 10

internal object SignParts {
    private val symbols: List<IntRange> = listOf(0xE000..0xF8FF, 0xF0000..0xFFFFD, 0x23FB..0x23FE, 0x2B58..0x2B58)

    fun of(run: ScreenRun, isFreeBehind: Boolean): List<SignPart> {
        if (run.isBlank) return emptyList()
        val whole = wholeOf(run, isFreeBehind).takeIf { run.isCluster }
        return whole?.let(::listOf) ?: partsAround(run, isFreeBehind)
    }

    fun isSymbol(text: String): Boolean = text.isNotEmpty() && kindOf(codeOf(text)) == SignKind.Symbol

    private fun wholeOf(run: ScreenRun, isFreeBehind: Boolean): SignPart =
        single(text = run.text, column = run.column, columns = run.columns, isFreeBehind = isFreeBehind)

    private fun partsAround(run: ScreenRun, isFreeBehind: Boolean): List<SignPart> {
        val alone = run.text.indices.filter { index -> isAlone(run.text[index]) }
        val parts = mutableListOf<SignPart?>()
        var from = 0
        alone.forEach { index ->
            parts += row(run = run, from = from, to = index)
            val isFree = run.text.getOrNull(index + 1)?.equals(' ') ?: isFreeBehind
            val text = run.text[index].toString()
            parts += single(text = text, column = run.column + index, columns = 1, isFreeBehind = isFree)
            from = index + 1
        }
        parts += row(run = run, from = from, to = run.text.length)
        return parts.filterNotNull()
    }

    private fun isAlone(char: Char): Boolean = char >= FIRST_SHAPE && kindOf(char.code) != SignKind.Single

    private fun row(run: ScreenRun, from: Int, to: Int): SignPart? {
        val text = run.text.substring(startIndex = from, endIndex = maxOf(a = from, b = to)).trimEnd()
        val start = text.indexOfFirst { char -> char != ' ' }
        if (start < 0) return null
        return SignPart(
            kind = SignKind.Row,
            column = run.column + from + start,
            columns = text.length - start,
            text = text.substring(start),
            code = 0,
        )
    }

    private fun single(text: String, column: Int, columns: Int, isFreeBehind: Boolean): SignPart {
        val code = codeOf(text)
        val kind = kindOf(code)
        val isWide = kind == SignKind.Symbol && isFreeBehind
        return SignPart(
            kind = kind,
            column = column,
            columns = (columns + 1).takeIf { isWide } ?: columns,
            text = text,
            code = code,
        )
    }

    private fun kindOf(code: Int): SignKind {
        if (SignShapes.isDrawn(code)) return SignKind.Shape
        val isSymbol = symbols.any { codes -> code in codes }
        return SignKind.Symbol.takeIf { isSymbol } ?: SignKind.Single
    }

    private fun codeOf(text: String): Int {
        val first = text[0]
        val second = text.getOrNull(1)
        if (first !in FIRST_HIGH..LAST_HIGH || second == null) return first.code
        val high = first - FIRST_HIGH
        return PLANE + high.shl(PLANE_BITS) + (second - FIRST_LOW)
    }
}
