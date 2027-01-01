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

package com.davils.kiro.platform.terminal.block

import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.TerminalSettings
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.cell.CellColor
import com.davils.kiro.platform.terminal.fixture.CSI
import com.davils.kiro.platform.terminal.fixture.OSC
import com.davils.kiro.platform.terminal.fixture.ST
import com.davils.kiro.platform.terminal.fixture.cursorAt
import com.davils.kiro.platform.terminal.fixture.first
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.shown
import com.davils.kiro.platform.terminal.fixture.style
import com.davils.kiro.platform.terminal.fixture.terminal
import com.davils.kiro.platform.terminal.frame.ShownText
import com.davils.kiro.platform.terminal.frame.TextSide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private fun sized(text: String): String = "${OSC}66;$text$ST"

private fun Terminal.texts(): List<ShownText> = frame().texts

private fun Terminal.blocks(): List<String> = texts().map { shown -> "${shown.text} ${shown.columns} ${shown.rows}" }

private fun textsAfter(text: String): List<ShownText> = terminal().run { say(text).texts() }

private fun blocksAfter(text: String): List<String> = terminal().run { say(text).blocks() }

class ScaledTextTest : FunSpec({
    context("writing") {
        test("gives every character a block of its own") {
            val terminal = terminal().say(sized("s=2;ab"))
            terminal.blocks() shouldContainExactly listOf("a 0..1 0..1", "b 2..3 0..1")
            terminal.texts().first().scale shouldBe 2f
            terminal.cursorAt() shouldBe "4,0"
            terminal.first() shouldBe "ab"
            terminal.style(row = 1, column = 0).isScaled shouldBe true
        }

        test("keeps together what belongs together") {
            val terminal = terminal(columns = 20).say(sized("s=2;e\u0301\u4E2D\u2764\uFE0F"))
            terminal.blocks() shouldContainExactly
                listOf("e\u0301 0..1 0..1", "\u4E2D 2..5 0..1", "\u2764\uFE0F 6..9 0..1")
        }

        test("takes the width a program gives") {
            val terminal = terminal().say(sized("w=3;x"))
            terminal.blocks() shouldContainExactly listOf("x 0..2 0..0")
            terminal.cursorAt() shouldBe "3,0"
        }

        test("knows parts of a size and where they lie") {
            val shown = textsAfter("${CSI}1;31m${sized("s=2:n=1:d=2:w=1:v=1:h=2;ab")}").single()
            shown.scale shouldBe 1f
            listOf(shown.down, shown.across) shouldContainExactly listOf(TextSide.End, TextSide.Center)
            shown.front shouldBe CellColor.indexed(1)
            shown.style.isBold shouldBe true
        }

        test("is usual text without a size") {
            val terminal = terminal().say(sized(";ab"))
            terminal.blocks().shouldBeEmpty()
            terminal.first() shouldBe "ab"
        }

        test("draws a part of a block") {
            val shown = textsAfter(sized("s=2:w=2:x=1:y=1:c=2:r=1;A")).single()
            "${shown.area}" shouldBe "CellArea(left=-1.0, top=-1.0, 4.0x2.0)"
            shown.columns shouldBe 0..1
            shown.rows shouldBe 0..0
        }

        test("leaves out what is wrong or does not fit") {
            val wrong = listOf(
                sized("s=8;a"),
                sized("s=a;a"),
                sized("x=1;a"),
                sized("w=2:x=1:c=2;a"),
                sized("s=5;a"),
                sized("s=3:w=7;a"),
                sized("w=2;"),
                "${OSC}66;s=2$ST",
            )
            wrong.forEach { text -> blocksAfter(text).shouldBeEmpty() }
        }
    }

    test("what is shown compares by what it says and never tells the text") {
        val [first, second] = List(2) { textsAfter(sized("s=2;ab")) }
        first shouldBe second
        first.first().hashCode() shouldBe second.first().hashCode()
        first.first() shouldNotBe second.last()
        first.first().toString() shouldBe "ShownText(scale=2.0, rows=0..1, columns=0..1)"
    }

    context("the place") {
        test("is the next line when the rest is too short") {
            val terminal = terminal(columns = 5).say("abcd${sized("s=2;x")}")
            terminal.blocks() shouldContainExactly listOf("x 0..1 1..2")
        }

        test("moves back when lines do not wrap") {
            val terminal = terminal(columns = 5).say("$CSI?7labcd${sized("s=2;x")}")
            terminal.blocks() shouldContainExactly listOf("x 3..4 0..1")
        }

        test("scrolls at the bottom and after a full line") {
            val terminal = terminal(columns = 4, rows = 2).say("1\r\n2${sized("s=2:w=1;x")}")
            terminal.blocks() shouldContainExactly listOf("x 1..2 0..1")
            terminal.frame().bottom shouldBe 1
            terminal.say("\rabcd${sized("w=2;y")}")
            terminal.shown().last() shouldBe "y"
        }

        test("is that of its lines after the terminal changed its size") {
            val terminal = terminal().say("1\r\n${sized("s=2:w=2;x")}")
            terminal.resize(TerminalSize(columns = 6, rows = 5))
            terminal.blocks() shouldContainExactly listOf("x 0..3 1..2")
            terminal.resize(TerminalSize(columns = 3, rows = 5))
            terminal.blocks().shouldBeEmpty()
        }

        test("is kept on the other screen while it fits") {
            val terminal = terminal().say("$CSI?1049h    ${sized("s=2;x")}")
            terminal.resize(TerminalSize(columns = 6, rows = 5))
            terminal.blocks() shouldContainExactly listOf("x 4..5 0..1")
            terminal.resize(TerminalSize(columns = 5, rows = 5))
            terminal.blocks().shouldBeEmpty()
            terminal.first() shouldBe "    "
        }
    }

    context("writing over it") {
        test("takes away the whole block from its first line") {
            val terminal = terminal().say("${sized("s=2;x")}\rab")
            terminal.blocks().shouldBeEmpty()
            terminal.shown().take(2) shouldContainExactly listOf("ab", "")
        }

        test("goes past it from a later line") {
            val terminal = terminal().say("${sized("s=2;x")}\r\nab")
            terminal.blocks() shouldContainExactly listOf("x 0..1 0..1")
            terminal.style(row = 1, column = 2).isScaled shouldBe false
            terminal.cursorAt() shouldBe "4,1"
        }

        test("erasing any cell takes it away") {
            blocksAfter("${sized("s=2;x")}\r\n${CSI}K").shouldBeEmpty()
            blocksAfter("${sized("s=2;x")}\r$CSI@").shouldBeEmpty()
            val terminal = terminal(settings = TerminalSettings(historyLines = 0))
            terminal.say("${sized("s=2;x")}${CSI}2J")
            terminal.blocks().shouldBeEmpty()
        }
    }
})
