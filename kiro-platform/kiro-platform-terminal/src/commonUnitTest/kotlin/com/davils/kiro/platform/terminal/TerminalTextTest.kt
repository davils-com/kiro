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
import com.davils.kiro.platform.terminal.fixture.ESC
import com.davils.kiro.platform.terminal.fixture.columnAfter
import com.davils.kiro.platform.terminal.fixture.cursorAt
import com.davils.kiro.platform.terminal.fixture.first
import com.davils.kiro.platform.terminal.fixture.firstAfter
import com.davils.kiro.platform.terminal.fixture.line
import com.davils.kiro.platform.terminal.fixture.lines
import com.davils.kiro.platform.terminal.fixture.past
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.shown
import com.davils.kiro.platform.terminal.fixture.shownAfter
import com.davils.kiro.platform.terminal.fixture.style
import com.davils.kiro.platform.terminal.fixture.terminal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe

private const val FAMILY: String = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67"

private const val GERMANY: String = "\uD83C\uDDE9\uD83C\uDDEA"

private const val HEART: String = "\u2764\uFE0F"

private const val ACCENT: String = "\u0301"

private const val FLAG: Int = 3

private const val MANY: Int = 10_000

private const val LONGEST: Int = 64

class TerminalTextTest : FunSpec({
    context("plain text") {
        test("is written from the start and wraps at the end only when more follows") {
            val terminal = terminal(columns = 5, rows = 3).say("hello")
            terminal.cursorAt() shouldBe "4,0"
            terminal.say("!")
            terminal.shown() shouldContainExactly listOf("hello", "!", "")
            terminal.line(0).isWrapped shouldBe true
            terminal.cursorAt() shouldBe "1,1"
        }

        test("overwrites the last cell when wrapping is off") {
            shownAfter("$CSI?7lhello!", columns = 5, rows = 2) shouldContainExactly listOf("hell!", "")
        }

        test("moves into the history when the screen is full") {
            val terminal = terminal(columns = 5, rows = 2).say(lines("a", "b", "c", "d"))
            terminal.shown() shouldContainExactly listOf("c", "d")
            terminal.past() shouldContainExactly listOf("a", "b")
        }

        test("keeps only as many old lines as allowed") {
            val terminal = terminal(rows = 1, settings = TerminalSettings(historyLines = 2)).say(
                lines("1", "2", "3", "4"),
            )
            terminal.past() shouldContainExactly listOf("2", "3")
            terminal.frame().first shouldBe 1
        }

        test("obeys the control characters") {
            val terminal = terminal().say("ab\bc\tx\rz\n\u000By")
            terminal.shown() shouldContainExactly listOf("zc      x", "", " y", "")
        }

        test("replaces what is no valid text and goes on") {
            val terminal = terminal()
            terminal.feed("61c362ffe28263".hexToByteArray())
            terminal.first() shouldBe "a\uFFFDb\uFFFD\uFFFDc"
        }

        test("joins a character that came in two parts") {
            val terminal = terminal()
            val bytes = "\u20AC".encodeToByteArray()
            terminal.feed(bytes = bytes, from = 0, to = 2)
            terminal.feed(bytes = bytes, from = 2, to = 3)
            terminal.first() shouldBe "\u20AC"
        }
    }

    context("wide and joined characters") {
        test("take two cells") {
            val terminal = terminal().say("\u6F22a")
            terminal.style(row = 0, column = 0).isWide shouldBe true
            terminal.style(row = 0, column = 1).isSecondHalf shouldBe true
            terminal.line(0).textAt(2) shouldBe "a"
            terminal.cursorAt() shouldBe "3,0"
        }

        test("go to the next line when only one cell is left") {
            val terminal = terminal(columns = 4, rows = 2).say("abc\u6F22")
            terminal.shown() shouldContainExactly listOf("abc", "\u6F22")
            terminal.line(0).isWrapped shouldBe true
        }

        test("lose both halves when one is overwritten") {
            firstAfter("\u6F22\rx") shouldBe "x"
            firstAfter("\u6F22${CSI}2Gx") shouldBe " x"
        }

        test("keep an accent, a family and a flag in one place") {
            val terminal = terminal().say("e$ACCENT$FAMILY$GERMANY.")
            terminal.line(0).textAt(0) shouldBe "e$ACCENT"
            terminal.line(0).textAt(1) shouldBe FAMILY
            terminal.line(0).textAt(FLAG) shouldBe GERMANY
            terminal.line(0).textAt(FLAG + 2) shouldBe "."
        }

        test("become wide when they are asked to look like a picture") {
            val terminal = terminal().say("${HEART}a")
            terminal.style(row = 0, column = 0).isWide shouldBe true
            terminal.line(0).textAt(2) shouldBe "a"
        }

        test("bound how much can be joined to one cell") {
            val terminal = terminal().say("a" + ACCENT.repeat(MANY))
            terminal.line(0).textAt(0).length shouldBeLessThanOrEqual LONGEST
        }

        test("can be counted wide where nobody agrees") {
            columnAfter("\u03B1") shouldBe "1"
            val wide = TerminalSettings(isAmbiguousWide = true)
            val terminal = terminal(settings = wide).say("\u03B1")
            terminal.cursorAt() shouldBe "2,0"
        }
    }

    context("other sets of characters") {
        test("draw lines") {
            firstAfter("$ESC(0lqk$ESC(Bq") shouldBe "\u250C\u2500\u2510q"
        }

        test("are changed by shifting in and out") {
            firstAfter("$ESC)0\u000Eq\u000Fq") shouldBe "\u2500q"
        }

        test("know the signs of other countries") {
            firstAfter("$ESC(A#$ESC(K[]") shouldBe "\u00A3\u00C4\u00DC"
        }

        test("hold for one character when asked") {
            firstAfter("$ESC*0${ESC}Nqq") shouldBe "\u2500q"
        }
    }

    context("the lines of the VT100") {
        test("fill the screen for a test") {
            shownAfter("$ESC#8", columns = 3, rows = 2) shouldContainExactly listOf("EEE", "EEE")
        }

        test("can be twice as wide and wrap in the middle") {
            val terminal = terminal(columns = 10, rows = 3).say("$ESC#6abcdefg")
            terminal.shown() shouldContainExactly listOf("abcde", "fg", "")
        }
    }
})
