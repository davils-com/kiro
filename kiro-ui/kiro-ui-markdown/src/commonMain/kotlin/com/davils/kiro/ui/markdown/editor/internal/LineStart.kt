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

package com.davils.kiro.ui.markdown.editor.internal

private const val BULLETS: String = "-*+"
private const val HEADING: Char = '#'
private const val LEVELS: Int = 6
private const val DIGITS: Int = 9
private const val BOX: Int = 3
private val Boxes: Set<String> = setOf("[ ]", "[x]", "[X]")

internal class LineStart(val kind: LineKind, val indent: String, val mark: String) {
    val length: Int get() = indent.length + mark.length

    val next: String
        get() = when (kind) {
            LineKind.Text, LineKind.Heading -> ""
            LineKind.Bullet -> mark
            LineKind.Number -> numbered()
            LineKind.Task -> mark.take(2) + "[ ] "
        }

    private fun numbered(): String {
        val digits = mark.takeWhile(Char::isDigit)
        val number = digits.toLong() + 1
        return number.toString() + mark.substring(digits.length)
    }

    companion object {
        fun of(line: String): LineStart {
            val indent = line.takeWhile { character -> character == ' ' || character == '\t' }
            val rest = line.substring(indent.length)
            val bullet = rest.take(2).takeIf { mark -> mark.length == 2 && mark[0] in BULLETS && mark[1] == ' ' }
            val isTask = bullet != null && rest.drop(2).take(BOX) in Boxes && isGap(rest, 2 + BOX)
            val task = rest.take(2 + BOX + 1).takeIf { isTask }
            val number = numberOf(rest)
            val heading = headingOf(rest)
            val marks = listOf(
                LineKind.Task to task,
                LineKind.Bullet to bullet,
                LineKind.Number to number,
                LineKind.Heading to heading,
                LineKind.Text to "",
            )
            val [kind, mark] = marks.first { [_, mark] -> mark != null }
            return LineStart(kind = kind, indent = indent, mark = mark.orEmpty())
        }

        private fun numberOf(rest: String): String? {
            val digits = rest.takeWhile { character -> character in '0'..'9' }.length
            val isNumber = digits in 1..DIGITS && rest.getOrNull(digits)?.let { mark -> mark in ".)" } == true
            return rest.take(digits + 2).takeIf { isNumber && isGap(rest, digits + 1) }
        }

        private fun headingOf(rest: String): String? {
            val level = rest.takeWhile { character -> character == HEADING }.length
            return rest.take(level + 1).takeIf { level in 1..LEVELS && isGap(rest, level) }
        }

        private fun isGap(text: String, index: Int): Boolean = text.getOrNull(index) == ' '
    }
}
