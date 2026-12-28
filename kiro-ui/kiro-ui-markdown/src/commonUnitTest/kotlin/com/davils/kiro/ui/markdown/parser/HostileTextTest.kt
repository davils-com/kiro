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

import com.davils.kiro.ui.markdown.fixture.emptyTable
import com.davils.kiro.ui.markdown.fixture.lines
import com.davils.kiro.ui.markdown.fixture.read
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeLessThan
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

private const val SIZE: Int = 500_000
private const val ROWS: Int = 25_000
private const val PARTS: Int = 20_000
private const val TRIES: Int = 3

private val limit: Duration = 5.seconds

private val tableLines: List<String> = emptyTable.trimEnd().lines()

private val patterns: Map<String, String> = mapOf(
    "nested emphasis" to "*a **a ",
    "closed emphasis" to "a* *a ",
    "alternating marks" to "*a_ ",
    "long runs of marks" to "a***b___",
    "open brackets" to "[",
    "open images" to "![",
    "closed brackets" to "[a]",
    "nested brackets" to "[[a]",
    "links in links" to "[a](b",
    "links with angles" to "[a](<b",
    "links with titles" to "[a](b \"",
    "ticks" to "`a``b```",
    "comments" to "<!-- a",
    "declarations" to "<!A ",
    "instructions" to "<?a ",
    "data" to "<![CDATA[",
    "tags" to "<a b=\"",
    "attributes" to "<a b c ",
    "entities" to "&amp",
    "strikes" to "~a~~b ",
    "mails" to "a@",
    "addresses" to "www.a.b/)",
    "closing round brackets" to "https://a.b/((",
    "quotes" to "> ",
    "lists" to "- ",
    "definitions" to "[a]: b\n",
    "footnotes" to "[^a]: b[^a]\n",
    "underlines" to "a\n=\n",
    "tables" to "|a|\n|-|\n",
    "table rows" to "a|b\n-|-\n",
    "fences" to "```\n",
    "indentation" to "\t",
    "deep lists" to "1. a\n   ",
    "carriage returns" to "\r",
    "nothing" to "\u0000",
    "hosts in hosts" to "www._",
    "hosts between marks" to "www._a_.~~",
    "marks between words" to "x*1.     *",
    "addresses in brackets" to "]]>---[https://a.b/",
    "images of nothing" to "![[]()",
    "footnotes in footnotes" to "[^",
    "underlined definitions" to "[a]: b\n===\n",
    "fences that are none" to "```a`\n",
    "rows that are none" to "a|b\n-|-x\n",
    "wide tables of empty cells" to emptyTable,
    "wide tables in quotes" to tableLines.joinToString("") { line -> "> $line\n" } + "\n",
    "wide tables in footnotes" to
        lines("[^a]", "", "[^a]: " + tableLines.joinToString("") { line -> "$line\n    " }, "", ""),
)

private val nested: Map<String, Pair<String, String>> = mapOf(
    "images" to ("![" to "](b)"),
    "images of a reference" to ("![" to "][b]"),
    "every second image" to ("![![" to "]](b)"),
    "links" to ("[" to "](b)"),
    "brackets" to ("[" to "]"),
    "footnotes" to ("[^" to "]"),
    "strong words" to ("**a " to " a**"),
    "struck words in emphasis" to ("*a ~~b " to " b~~ a*"),
    "runs of marks" to ("*" to "*"),
    "strikes and strong marks" to ("~a " to "**~~"),
    "emphasis and strong marks" to ("*a " to "__**"),
)

private fun String.shouldBeReadInTime() {
    val times = mutableListOf<Duration>()
    while (times.size < TRIES && times.none { time -> time < limit }) {
        times += measureTime { MarkdownParser().read(this) }
    }
    times.min() shouldBeLessThan limit
}

class HostileTextTest : FunSpec({
    context("a text written to slow the parser down") {
        patterns.forEach { [name, pattern] ->
            test("with $name is read in time") {
                val text = pattern.repeat(SIZE / pattern.length)

                text.shouldBeReadInTime()
            }
        }

        nested.forEach { [name, marks] ->
            test("with $name in each other is read in time") {
                val [open, close] = marks
                val count = SIZE / (open.length + close.length)
                val text = "[b]: c\n\n" + open.repeat(count) + "a" + close.repeat(count)

                text.shouldBeReadInTime()
            }
        }

        test("with a definition for every paragraph is read in time") {
            val text = (0..<PARTS).joinToString("") { index -> lines("[a$index]: b", "", "[a$index]", "", "") }

            text.shouldBeReadInTime()
        }

        test("with a chain of footnotes in one quote is read in time") {
            val notes = (0..<PARTS).joinToString("") { index -> lines("> [^$index]: [^${index + 1}]", ">", "") }
            val text = lines("[^0]", "", notes)

            text.shouldBeReadInTime()
        }

        test("with a wide header and many short rows is read in time") {
            val header = "|" + "a|".repeat(90) + "\n|" + "-|".repeat(90) + "\n"
            val text = header + "|b|\n".repeat(ROWS)

            text.shouldBeReadInTime()
        }
    }
})
