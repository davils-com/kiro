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

package com.davils.kiro.ui.code.terminal

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs

private const val LENGTH: Int = 4
private const val RED: String = "\u001B[31m"
private const val RESET: String = "\u001B[0m"
private const val FACE: String = "\uD83D\uDE00"

private fun textsOf(line: String): List<String> {
    val rows = terminalRowsOf(line = line, length = LENGTH)
    return rows.map { row -> row.spans.joinToString("") { span -> span.text } }
}

class TerminalRowTest : FunSpec({
    test("a line that fits is one row, and an empty one as well") {
        textsOf("abcd") shouldBe listOf("abcd")
        textsOf("") shouldBe listOf("")
        textsOf(RED + "ab" + RESET) shouldBe listOf("ab")
    }

    test("a longer line goes on in the next rows with its format") {
        val rows = terminalRowsOf(line = "ab${RED}cdefgh${RESET}i", length = LENGTH)

        rows.map { row -> row.spans.map(AnsiSpan::text) } shouldBe
            listOf(listOf("ab", "cd"), listOf("efgh"), listOf("i"))
        val last = rows.map { row -> row.spans.last() }
        last.map { span -> span.format.foreground } shouldBe listOf(1, 1, null)
    }

    test("a character of two parts stays in one row") {
        textsOf("abc${FACE}de") shouldBe listOf("abc$FACE", "de")
    }

    test("lines that are known keep their rows") {
        val rows = TerminalRows(LENGTH)
        val lines = mutableListOf("abcdef", "x")
        val first = rows.of(lines)
        lines += "y"
        val second = rows.of(lines)

        second.size shouldBe first.size + 1
        second[0] shouldBeSameInstanceAs first[0]
        rows.of(lines.take(1)).size shouldBe 2
    }
})
