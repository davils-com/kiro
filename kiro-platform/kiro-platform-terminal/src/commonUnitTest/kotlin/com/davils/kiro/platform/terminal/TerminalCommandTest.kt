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
import com.davils.kiro.platform.terminal.fixture.cursorAfter
import com.davils.kiro.platform.terminal.fixture.cursorAt
import com.davils.kiro.platform.terminal.fixture.first
import com.davils.kiro.platform.terminal.fixture.firstAfter
import com.davils.kiro.platform.terminal.fixture.lines
import com.davils.kiro.platform.terminal.fixture.past
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.shown
import com.davils.kiro.platform.terminal.fixture.shownAfter
import com.davils.kiro.platform.terminal.fixture.terminal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private val FOUR: String = lines("aaaa", "bbbb", "cccc", "dddd")

class TerminalCommandTest : FunSpec({
    context("the cursor") {
        test("moves and stops at the edges") {
            val terminal = terminal().say("${CSI}3;5H")
            terminal.cursorAt() shouldBe "4,2"
            terminal.say("${CSI}2A${CSI}3C").cursorAt() shouldBe "7,0"
            terminal.say("${CSI}99B${CSI}99D").cursorAt() shouldBe "0,3"
            terminal.say("${CSI}99C").cursorAt() shouldBe "9,3"
            terminal.say("${CSI}2d${CSI}4G").cursorAt() shouldBe "3,1"
            terminal.say("${CSI}1E").cursorAt() shouldBe "0,2"
            terminal.say("${CSI}1F").cursorAt() shouldBe "0,1"
        }

        test("comes back to where it was kept, with its style") {
            val terminal = terminal().say("ab${ESC}7${CSI}3;3Hx${ESC}8c")
            terminal.shown() shouldContainExactly listOf("abc", "", "  x", "")
        }

        test("stops at tabs that can be set and cleared") {
            columnAfter("\t", columns = 20) shouldBe "8"
            columnAfter("${CSI}5G${ESC}H\r\t", columns = 20) shouldBe "4"
            columnAfter("${CSI}3g\t", columns = 20) shouldBe "19"
            columnAfter("${CSI}18G${CSI}2Z", columns = 20) shouldBe "8"
        }
    }

    context("erasing") {
        test("clears parts of a line") {
            firstAfter("abcdef${CSI}3G${CSI}K") shouldBe "ab"
            firstAfter("abcdef${CSI}3G${CSI}1K") shouldBe "   def"
            firstAfter("abcdef${CSI}2K") shouldBe ""
            firstAfter("abcdef${CSI}3G${CSI}2X") shouldBe "ab  ef"
        }

        test("clears parts of the screen") {
            shownAfter("$FOUR${CSI}2;3H${CSI}J") shouldContainExactly listOf("aaaa", "bb", "", "")
            shownAfter("$FOUR${CSI}2;3H${CSI}1J") shouldContainExactly listOf("", "   b", "cccc", "dddd")
        }

        test("keeps a cleared screen in the history and forgets the history when asked") {
            val terminal = terminal().say("$FOUR${CSI}2J")
            terminal.shown() shouldContainExactly listOf("", "", "", "")
            terminal.past() shouldContainExactly listOf("aaaa", "bbbb", "cccc", "dddd")
            terminal.say("${CSI}3J")
            terminal.past().shouldBeEmpty()
        }

        test("spares protected cells when told to") {
            val text = "${CSI}1\"qab${CSI}0\"qcd"
            firstAfter("$text$CSI?2K") shouldBe "ab"
            firstAfter("$text${CSI}2K") shouldBe ""
        }
    }

    context("inserting and deleting") {
        test("moves the rest of the line") {
            firstAfter("abcd${CSI}2G${CSI}2@") shouldBe "a  bcd"
            firstAfter("abcd${CSI}2G${CSI}2P") shouldBe "ad"
            firstAfter("abcd${CSI}2G${CSI}4hxy") shouldBe "axybcd"
        }

        test("moves the lines below") {
            val inserted = terminal().say("$FOUR${CSI}2;1H${CSI}L")
            inserted.shown() shouldContainExactly listOf("aaaa", "", "bbbb", "cccc")
            val deleted = terminal().say("$FOUR${CSI}2;1H${CSI}2M")
            deleted.shown() shouldContainExactly listOf("aaaa", "dddd", "", "")
            deleted.past().shouldBeEmpty()
        }

        test("repeats the last character") {
            firstAfter("a${CSI}3b") shouldBe "aaaa"
        }
    }

    context("margins") {
        test("bound scrolling to some lines") {
            val terminal = terminal().say("$FOUR${CSI}2;3r${CSI}3;1H\nx")
            terminal.shown() shouldContainExactly listOf("aaaa", "cccc", "x", "dddd")
            terminal.past().shouldBeEmpty()
        }

        test("bound scrolling to some columns") {
            val terminal = terminal().say("$FOUR$CSI?69h${CSI}2;3s${CSI}1S")
            terminal.shown() shouldContainExactly listOf("abba", "bccb", "cddc", "d  d")
        }

        test("count places from the margin when asked") {
            cursorAfter("${CSI}2;3r$CSI?6h${CSI}1;1H") shouldBe "0,1"
        }

        test("scroll back down") {
            shownAfter("$FOUR${CSI}1T") shouldContainExactly listOf("", "aaaa", "bbbb", "cccc")
            firstAfter("$FOUR${CSI}1;1H${ESC}M") shouldBe ""
        }

        test("move the columns aside") {
            firstAfter("$FOUR${ESC}6${CSI}1G${ESC}6") shouldBe " aaaa"
        }
    }

    context("rectangles") {
        test("are filled, erased and copied") {
            val filled = terminal().say("$FOUR${CSI}88;2;2;3;3\$x")
            filled.shown() shouldContainExactly listOf("aaaa", "bXXb", "cXXc", "dddd")
            filled.say("${CSI}2;2;2;3\$z").shown()[1] shouldBe "b  b"
            val copied = terminal().say("$FOUR${CSI}1;1;2;2;1;3;5;1\$v")
            copied.shown() shouldContainExactly listOf("aaaa", "bbbb", "ccccaa", "ddddbb")
        }
    }

    context("the second screen") {
        test("has no history and gives the first one back") {
            val terminal = terminal().say("first$CSI?1049h")
            terminal.frame().isAlternate shouldBe true
            terminal.say("${CSI}H$FOUR\r\nmore")
            terminal.past().shouldBeEmpty()
            terminal.say("$CSI?1049l").first() shouldBe "first"
            terminal.cursorAt() shouldBe "5,0"
            terminal.frame().isAlternate shouldBe false
        }
    }

    context("starting anew") {
        test("puts everything back") {
            val terminal = terminal().say("$CSI?1h$CSI?25l${CSI}31mab${ESC}c")
            terminal.first() shouldBe ""
            terminal.modes.keys.isCursorKeysApplication shouldBe false
            terminal.frame().cursor.isShown shouldBe true
        }

        test("is possible from outside") {
            val terminal = terminal().say("$CSI?1049h$CSI?1000h")
            terminal.reset()
            terminal.frame().isAlternate shouldBe false
            terminal.modes.mouse.tracking.ordinal shouldBe 0
        }
    }
})
