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

package com.davils.kiro.ui.components.codeblock

import androidx.compose.ui.text.AnnotatedString
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val ALL: Long = 100L

private const val LINES: Int = 1_000

private const val LINE_BREAK: String = "\n"
private const val SMILE: String = "😀"

class CodeRowsTest : FunSpec({
    test("a line is one row and a trailing line break is none") {
        val code = listOf("a", "", "b", "").joinToString(separator = LINE_BREAK)
        val rows = codeRowsOf(code = code, highlighter = CodeHighlighter.Plain, limit = ALL, length = 2)

        rows.shown.map { row -> row.text.text } shouldContainExactly listOf("a", "", "b")
        rows.shown.map(CodeRow::line) shouldContainExactly listOf(0, 1, 2)
        rows.hidden shouldBe 0L
    }

    test("a long line continues in the next row and loses nothing") {
        val rows = codeRowsOf(code = "abcde\nf", highlighter = CodeHighlighter.Plain, limit = ALL, length = 2)

        rows.shown.map { row -> row.text.text } shouldContainExactly listOf("ab", "cd", "e", "f")
        rows.shown.map(CodeRow::line) shouldContainExactly listOf(0, 0, 0, 1)
        rows.shown.map(CodeRow::isFirst) shouldContainExactly listOf(true, false, false, true)
    }

    test("a character of two units stays in one row") {
        val rows = codeRowsOf(code = "ab$SMILE", highlighter = CodeHighlighter.Plain, limit = ALL, length = 3)

        rows.shown.map { row -> row.text.text } shouldContainExactly listOf("ab", SMILE)
    }

    test("only the rows within the limit are colored and the others are counted") {
        val seen = mutableListOf<String>()
        val counting = CodeHighlighter { line ->
            seen += line
            AnnotatedString(line)
        }
        val rows = codeRowsOf(code = "x\n".repeat(LINES), highlighter = counting, limit = 2L, length = 1)

        seen shouldContainExactly listOf("x", "x")
        rows.hidden shouldBe LINES - 2L
        codeRowsOf(code = "abc\nd", highlighter = CodeHighlighter.Plain, limit = 2L, length = 1).hidden shouldBe 2L
    }

    test("a limit and a length below one count as one") {
        val rows = codeRowsOf(code = "ab", highlighter = CodeHighlighter.Plain, limit = 0L, length = 0)

        val row = rows.shown.single()
        row.text.text shouldBe "a"
        rows.hidden shouldBe 1L
    }
})
