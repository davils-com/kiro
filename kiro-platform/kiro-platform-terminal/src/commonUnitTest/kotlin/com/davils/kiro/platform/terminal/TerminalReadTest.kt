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

package com.davils.kiro.platform.terminal

import com.davils.kiro.platform.terminal.fixture.CSI
import com.davils.kiro.platform.terminal.fixture.first
import com.davils.kiro.platform.terminal.fixture.lines
import com.davils.kiro.platform.terminal.fixture.past
import com.davils.kiro.platform.terminal.fixture.place
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.shown
import com.davils.kiro.platform.terminal.fixture.terminal
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.frame.TerminalRange
import com.davils.kiro.platform.terminal.search.TerminalQuery
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val CAT: String = "cat"

private const val ENDLESS: Int = 60

private const val NEEDLE: String = "needle"

private const val DIGITS: String = """\d+"""

private const val FAR: Long = 99

private fun Terminal.range(from: Pair<Int, Int>, to: Pair<Int, Int>, isBlock: Boolean = false): TerminalRange =
    TerminalRange.of(
        from = place(row = from.first, column = from.second),
        to = place(row = to.first, column = to.second),
        isBlock = isBlock,
    )

private fun Terminal.found(query: TerminalQuery): List<String> = search(query).map(::text)

class TerminalReadTest : FunSpec({
    context("the text of some cells") {
        test("joins wrapped lines and drops spaces at the end") {
            val terminal = terminal(columns = 5).say("hello world  \r\nnext")
            terminal.text(terminal.all()) shouldBe "hello world\nnext"
        }

        test("can be a rectangle") {
            val terminal = terminal().say(lines("abcd", "efgh", "ijkl"))
            val block = terminal.range(from = 0 to 3, to = 2 to 1, isBlock = true)
            terminal.text(block) shouldBe "bc\nfg\njk"
        }

        test("is the same whichever end comes first") {
            val terminal = terminal().say("abcd")
            terminal.text(terminal.range(from = 0 to 3, to = 0 to 1)) shouldBe "bc"
            terminal.range(from = 0 to 1, to = 0 to 1).isEmpty shouldBe true
        }
    }

    context("a word and a line") {
        test("are found at a cell, also when they wrap") {
            val terminal = terminal(columns = 5).say("ab cdefgh ij")
            val word = terminal.wordAt(terminal.place(1, 1)).shouldNotBeNull()
            terminal.text(word) shouldBe "cdefgh"
            terminal.text(terminal.lineOf(terminal.place(1, 1))) shouldBe "ab cdefgh ij"
            terminal.wordAt(terminal.place(row = 3, column = 0)).shouldBeNull()
        }

        test("end at the characters one names") {
            val terminal = terminal().say("a/b(c)")
            val place = terminal.place(0, 0)
            terminal.wordAt(place)?.let(terminal::text) shouldBe "a/b"
            terminal.wordAt(place = place, separators = "/")?.let(terminal::text) shouldBe "a"
        }
    }

    context("a search") {
        test("finds text in the history, over wrapped lines and behind wide characters") {
            val terminal = terminal(columns = 5, rows = 2).say(lines("needle one", "\u6F22\u6F22needle", "x", "y"))
            terminal.found(TerminalQuery(NEEDLE)) shouldContainExactly listOf(NEEDLE, NEEDLE)
        }

        test("knows capital letters, words and patterns") {
            val terminal = terminal(columns = 20).say("Cat cats 42")
            terminal.found(TerminalQuery(CAT)) shouldHaveSize 2
            terminal.found(TerminalQuery(text = CAT, isCaseSensitive = true)) shouldHaveSize 1
            terminal.found(TerminalQuery(text = CAT, isWholeWord = true)) shouldContainExactly listOf("Cat")
            terminal.found(TerminalQuery(text = DIGITS, isPattern = true)) shouldContainExactly listOf("42")
        }

        test("finds nothing for nothing, a broken pattern or an empty match") {
            val terminal = terminal().say("abc")
            listOf(TerminalQuery(""), TerminalQuery(text = "(", isPattern = true)).forEach { query ->
                query.isValid shouldBe false
                terminal.search(query).shouldBeEmpty()
            }
            terminal.search(TerminalQuery(text = "x*", isPattern = true)).shouldBeEmpty()
        }

        test("ends at a line a pattern takes too long for") {
            val line = "a".repeat(ENDLESS)
            val terminal = terminal(columns = ENDLESS, rows = 4).say(lines("aab", "${line}c", "aab"))
            val query = TerminalQuery(text = """(a|aa)+\1b""", isPattern = true)
            terminal.found(query) shouldContainExactly listOf("aab")
        }

        test("looks at some lines only") {
            val terminal = terminal(rows = 2).say(lines("a1", "a2", "a3", "a4"))
            val query = TerminalQuery(text = "a.", isPattern = true)
            terminal.search(query = query, lines = 1L..2L).map(terminal::text) shouldContainExactly listOf("a2", "a3")
        }

        test("keeps the newest when there are too many") {
            val terminal = terminal(rows = 2).say(lines("a1", "a2", "a3", "a4"))
            val found = terminal.search(query = TerminalQuery(text = "a.", isPattern = true), limit = 2)
            found.map(terminal::text) shouldContainExactly listOf("a3", "a4")
        }
    }

    context("another size") {
        test("wraps anew and back without a loss") {
            val terminal = terminal(columns = 10, rows = 3).say(lines("0123456789abc", "short", "$ "))
            val before = terminal.text(terminal.all())
            terminal.resize(TerminalSize(columns = 4, rows = 3))
            terminal.text(terminal.all()) shouldBe before
            terminal.resize(TerminalSize(columns = 30, rows = 3))
            terminal.first() shouldBe "0123456789abc"
            terminal.text(terminal.all()) shouldBe before
        }

        test("keeps the cursor behind the same character") {
            val terminal = terminal(columns = 10, rows = 3).say("abcdefgh")
            terminal.resize(TerminalSize(columns = 5, rows = 3))
            terminal.say("X").text(terminal.all()) shouldBe "abcdefghX"
        }

        test("moves lines into the history and out again") {
            val terminal = terminal(rows = 4).say(lines("a", "b", "c", "d"))
            terminal.resize(TerminalSize(columns = 10, rows = 2))
            terminal.past() shouldContainExactly listOf("a", "b")
            terminal.resize(TerminalSize(columns = 10, rows = 4))
            terminal.shown() shouldContainExactly listOf("a", "b", "c", "d")
        }

        test("leaves a program in full screen alone") {
            val terminal = terminal().say("first$CSI?1049h${CSI}Hsecond")
            terminal.resize(TerminalSize(columns = 4, rows = 2))
            terminal.say("$CSI?1049l")
            terminal.text(terminal.all()) shouldBe "first"
        }
    }

    context("the lines above") {
        test("are forgotten, and the prompt stays") {
            val terminal = terminal(rows = 3).say(lines("a", "b", "c", "$ "))
            terminal.clear()
            terminal.first() shouldBe "$ "
            terminal.past().shouldBeEmpty()
        }
    }

    context("a frame") {
        test("stays as it was while the terminal goes on") {
            val terminal = terminal().say("one")
            val before = terminal.frame()
            terminal.say("\rtwo")
            before.lines.first().text() shouldBe "one"
            terminal.first() shouldBe "two"
        }

        test("shows older lines and knows their numbers") {
            val terminal = terminal(rows = 2).say(lines("a", "b", "c", "d"))
            val frame = terminal.frame(1)
            frame.isAtBottom shouldBe false
            frame.lineAt(1)?.text() shouldBe "b"
            frame.lineAt(FAR).shouldBeNull()
            terminal.frame(-FAR).top shouldBe 0
            terminal.frame(FAR).isAtBottom shouldBe true
        }
    }

    context("places") {
        test("are ordered and compared by their values") {
            val place = TerminalPlace(line = 1, column = 2)
            place shouldBe TerminalPlace(line = 1, column = 2)
            (place < TerminalPlace(line = 2, column = 0)) shouldBe true
            place.hashCode() shouldBe TerminalPlace(line = 1, column = 2).hashCode()
        }
    }
})
