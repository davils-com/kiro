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

package com.davils.kiro.gradle.glyph.font

private const val ESCAPE: Int = 12
private const val SHORT_NUMBER: Int = 28
private const val FIRST_NUMBER: Int = 32
private const val FIXED_NUMBER: Int = 255
private const val FIXED_SIZE: Int = 5
private const val MASK_BITS: Int = 8
private const val SMALL_COUNT: Int = 1240
private const val MIDDLE_COUNT: Int = 33900
private const val SMALL_BIAS: Int = 107
private const val MIDDLE_BIAS: Int = 1131
private const val LARGE_BIAS: Int = 32768

internal class GlyphProgram(private val global: FontIndex, private val local: FontIndex?) {
    private val stack = mutableListOf<Int>()
    private val pen = OutlinePen()
    private val lines = GlyphLines(pen)
    private var stems: Int = 0
    private var isDone: Boolean = false

    fun run(entry: FontEntry): Outline {
        read(entry)
        return pen.outline()
    }

    private fun read(entry: FontEntry) {
        var offset = 0
        while (offset < entry.length && !isDone) {
            val byte = entry.bytes.byte(offset)
            val isNumber = byte >= FIRST_NUMBER || byte == SHORT_NUMBER
            if (isNumber) {
                offset += push(entry = entry, offset = offset)
                continue
            }
            val isEscaped = byte == ESCAPE
            val code = byte.takeUnless { isEscaped } ?: (FontDictionary.ESCAPED + entry.bytes.byte(offset + 1))
            offset += 2.takeIf { isEscaped } ?: 1
            val operator = GlyphOperator.of(code)
            if (operator == GlyphOperator.Return) return
            offset += run(operator)
        }
    }

    private fun push(entry: FontEntry, offset: Int): Int {
        if (entry.bytes.byte(offset) == FIXED_NUMBER) {
            stack += entry.bytes.short(offset + 1)
            return FIXED_SIZE
        }
        val number = FontNumber.read(bytes = entry.bytes, offset = offset)
        stack += number.value
        return number.size
    }

    private fun run(operator: GlyphOperator): Int {
        when (operator) {
            GlyphOperator.LocalCall -> call(local)
            GlyphOperator.GlobalCall -> call(global)
            GlyphOperator.End -> isDone = true
            in Stems -> stem()
            in Masks -> {
                stem()
                return (stems + MASK_BITS - 1) / MASK_BITS
            }

            else -> draw(operator)
        }
        return 0
    }

    private fun call(index: FontIndex?) {
        val routines = requireNotNull(index) { "The font calls a routine that it does not have" }
        read(routines[stack.removeLast() + biasOf(routines.count)])
    }

    private fun biasOf(count: Int): Int = when {
        count < SMALL_COUNT -> SMALL_BIAS
        count < MIDDLE_COUNT -> MIDDLE_BIAS
        else -> LARGE_BIAS
    }

    private fun stem() {
        stems += stack.size / 2
        stack.clear()
    }

    private fun draw(operator: GlyphOperator) {
        lines.draw(operator = operator, values = stack.toList())
        stack.clear()
    }

    private companion object {
        private val Stems: Set<GlyphOperator> = setOf(
            GlyphOperator.HorizontalStem,
            GlyphOperator.VerticalStem,
            GlyphOperator.MaskedHorizontalStem,
            GlyphOperator.MaskedVerticalStem,
        )
        private val Masks: Set<GlyphOperator> = setOf(GlyphOperator.HintMask, GlyphOperator.CounterMask)
    }
}
