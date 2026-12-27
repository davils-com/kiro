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

package com.davils.kiro.ui.markdown.parser

import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.fixture.emptyTable
import com.davils.kiro.ui.markdown.fixture.lines
import com.davils.kiro.ui.markdown.fixture.read
import com.davils.kiro.ui.markdown.parser.internal.Reading
import com.davils.kore.core.outcome.getOrElse
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield

private val texts: Map<String, String> = mapOf(
    "blocks of every kind" to """
        |# Title
        |
        |Some *text* over
        |two lines
        |
        |- one
        |  - two
        |
        |  three
        |- [x] four
        |
        |> quote
        |lazy
        |
        |```kotlin
        |fun a() = 1
        |
        |```
        |a | b
        |--|:-:
        |1 | 2
        |
        |    code
        |
        |<div>
        |x
        |</div>
        |
        |Second
        |===
    """.trimMargin(),
    "definitions after their use" to
        lines("[a] and [b][c] and[^n]", "", "> [c]", "", "[a]: /one 'x'", "[c]: /two", "") +
        lines("", "text", "", "[a]: /three", "", "[^n]: Note [a]", "", "end"),
    "front matter" to lines("---", "a: b", "", "c: d", "---", "text", "", "more"),
    "a rule that looks like front matter" to lines("---", "", "text", "", "more", "", "end"),
    "lines that begin like a block and are none" to
        lines("text", "***strong***", "", "> quote", "###tag", "", "- item", "```code```", "", "one", "a | b", "") +
        lines("--|--c", "", "two", "<divx", "", "three", "1.5", "", "four", "[^n]:", "", "five", "---six", "", "end"),
    "lists that go on after a number" to lines("1.", "2. a", "", "3. b", "10) c", "", "11) d", "12 e", "", "end"),
    "a table that is a part of a paragraph" to
        lines("a", "    b", "-:", "c", "", "- d", "      e", ":-:", "f", "", "end"),
    "a line that looks like the end of the front matter" to lines("---", "a: b", "---c", "d: e", "...", "text", "end"),
    "line breaks of every kind" to listOf("a", "b\r", "c\n", "d", "", "- e", "- f").joinToString("\r\n"),
)

private const val TABLES: Int = 4
private const val PART: Int = 101
private const val ROUNDS: Int = 100
private const val PIECE: Int = 16_384

private val sizes: List<Int> = listOf(1, 3, 17)

class ReadingTest : FunSpec({
    val parser = MarkdownParser(hasFrontMatter = true)

    context("a text that arrives in parts") {
        texts.forEach { [name, text] ->
            sizes.forEach { size ->
                test("$name, $size characters at a time, reads as each text on its own") {
                    val reading = Reading(parser)
                    val chunks = text.chunked(size)
                    chunks.indices.forEach { index ->
                        val expected: MarkdownDocument = parser.read(chunks.take(index + 1).joinToString(""))
                        val read = reading.append(chunks[index]).getOrElse { failure -> error(failure) }
                        read shouldBe expected
                    }
                    reading.text shouldBe text
                }
            }
        }

        test("a long text that shares its thread reads as on its own, and lets others run") {
            val [head, rest] = texts.entries.partition { [name, _] -> name == "front matter" }
            val parts = (head + List(ROUNDS) { rest }.flatten()).map { [_, text] -> text }
            val text = parts.joinToString(separator = "\n\n")
            runTest {
                val reading = Reading(parser)
                val turns = MutableStateFlow(0)
                val others = launch {
                    while (true) {
                        turns.value += 1
                        yield()
                    }
                }
                val read = reading.appendSharing(text).getOrElse { failure -> error(failure) }
                others.cancel()

                read shouldBe parser.read(text)
                reading.text shouldBe text
                turns.value shouldBeGreaterThan text.length / PIECE
            }
        }

        test("one block that is longer than a part reads as on its own") {
            val text = "word ".repeat(PIECE)
            val reading = Reading(parser)
            val read = reading.appendSharing(text).getOrElse { failure -> error(failure) }

            read shouldBe parser.read(text)
        }

        test("tables that fill the cells of a document read as each text on its own") {
            val text = List(TABLES) { index -> lines(emptyTable, "> $index", "", "") }.joinToString("")
            val reading = Reading(parser)
            val chunks = text.chunked(PART)

            chunks.indices.forEach { index ->
                val expected: MarkdownDocument = parser.read(chunks.take(index + 1).joinToString(""))
                val read = reading.append(chunks[index]).getOrElse { failure -> error(failure) }

                read shouldBe expected
            }
        }
    }
})
