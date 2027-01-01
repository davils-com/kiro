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

import com.davils.kiro.platform.terminal.cursor.CursorShape
import com.davils.kiro.platform.terminal.fixture.CSI
import com.davils.kiro.platform.terminal.fixture.DCS
import com.davils.kiro.platform.terminal.fixture.ESC
import com.davils.kiro.platform.terminal.fixture.ST
import com.davils.kiro.platform.terminal.fixture.asked
import com.davils.kiro.platform.terminal.fixture.cursor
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

private const val ALL: String = "abcd"

private const val LAYERS: Int = 20

private val FOUR: String = lines("aaaa", "bbbb", "cccc", "dddd")

private const val SIDES: String = "$CSI?69h${CSI}3;5s"

class TerminalSettingTest : FunSpec({
    context("the shape of the cursor") {
        test("follows the program and goes back to the settings") {
            val settings = TerminalSettings(cursorShape = CursorShape.Bar, isCursorBlinking = false)
            val terminal = terminal(settings = settings)
            val shapes = (1..6).map { number -> terminal.say("$CSI$number q").cursor() }
            shapes.map { cursor -> cursor.shape } shouldBe CursorShape.entries.flatMap { shape -> listOf(shape, shape) }
            shapes.map { cursor -> cursor.isBlinking } shouldBe listOf(true, false, true, false, true, false)
            terminal.say("${CSI}2 q${CSI}9 q").cursor().shape shouldBe CursorShape.Block
            val usual = terminal.say("$CSI q").cursor()
            usual.shape shouldBe CursorShape.Bar
            usual.isBlinking shouldBe false
        }

        test("is told to a program that asks") {
            terminal().asked("${CSI}4 q$DCS\$q q$ST") shouldBe "^P1\$r4 q^\\"
            terminal().asked("${CSI}5 q$DCS\$q q$ST") shouldBe "^P1\$r5 q^\\"
        }
    }

    context("what else a program can ask for") {
        test("is told with fixed words and numbers") {
            terminal().asked("${CSI}1\"q$DCS\$q\"q$ST") shouldBe "^P1\$r1\"q^\\"
            terminal().asked("$DCS\$q\"q$ST") shouldBe "^P1\$r0\"q^\\"
            terminal().asked("$DCS\$q\"p$ST") shouldBe "^P1\$r64;1\"p^\\"
            terminal().asked("$SIDES$DCS\$qs$ST") shouldBe "^P1\$r3;5s^\\"
            terminal().asked("$DCS\$qt$ST") shouldBe "^P1\$r4t^\\"
            terminal().asked("${CSI}11t") shouldBe "^[1t"
        }

        test("holds the exact colors and the underline") {
            val text = "${CSI}4:3;38;2;1;2;3;58;5;7m$DCS\$qm$ST"
            terminal().asked(text) shouldBe "^P1\$r0;4:3;38:2::1:2:3;58:5:7m^\\"
        }

        test("holds the keys it changed") {
            val terminal = terminal()
            terminal.asked("$CSI>4;2m$CSI?4m") shouldBe "^[>4;2m"
            terminal.asked("$CSI>4n$CSI?4m") shouldBe "^[>4;0m"
            terminal.asked("$CSI>1;2m$CSI>1n$CSI?1m") shouldBe ""
        }

        test("counts from the margins once it asked for them") {
            val terminal = terminal().say("${CSI}2;4r$SIDES$CSI?6h${CSI}2;2H")
            terminal.cursorAt() shouldBe "3,2"
            terminal.asked("${CSI}6n") shouldBe "^[2;2R"
        }
    }

    context("the flags of the keyboard") {
        test("are added, taken away and kept in layers") {
            val terminal = terminal().say("$CSI>1u")
            terminal.asked("$CSI=4;2u$CSI?u") shouldBe "^[?5u"
            terminal.asked("$CSI=1;3u$CSI?u") shouldBe "^[?4u"
            terminal.asked("$CSI=2;1u$CSI?u") shouldBe "^[?2u"
            terminal.asked("$CSI=2;9u$CSI?u") shouldBe "^[?2u"
        }

        test("forget the oldest layer when there are too many") {
            val terminal = terminal()
            repeat(LAYERS) { terminal.say("$CSI>1u") }
            terminal.asked("$CSI<99u$CSI?u") shouldBe "^[?1u"
            terminal.asked("$CSI<u$CSI?u") shouldBe "^[?0u"
        }
    }

    context("a mode") {
        test("is kept and brought back") {
            val terminal = terminal().say("$CSI?25l$CSI?25s$CSI?25h")
            terminal.cursor().isShown shouldBe true
            terminal.say("$CSI?25r").cursor().isShown shouldBe false
        }

        test("that cannot be changed stays") {
            terminal().asked("$CSI?2027l$CSI?2027\$p") shouldBe "^[?2027;3\$y"
            terminal().asked("${CSI}4\$p") shouldBe "^[4;2\$y"
            terminal().asked("${CSI}4h${CSI}4\$p") shouldBe "^[4;1\$y"
        }

        test("can begin every line at its start") {
            shownAfter("ab\ncd") shouldContainExactly listOf("ab", "  cd", "", "")
            shownAfter("${CSI}20hab\ncd") shouldContainExactly listOf("ab", "cd", "", "")
        }

        test("clears the screen for another width only when that is allowed") {
            firstAfter("$ALL$CSI?3h") shouldBe ALL
            firstAfter("$ALL$CSI?40h$CSI?3h") shouldBe ""
        }

        test("keeps the cursor or shows the second screen alone") {
            cursorAfter("ab$CSI?1048h\r\n$CSI?1048l") shouldBe "2,0"
            val terminal = terminal().say("first$CSI?47h")
            terminal.frame().isAlternate shouldBe true
            terminal.say("${CSI}Hsecond$CSI?47h$CSI?1049h$CSI?47l").first() shouldBe "first"
            terminal.say("$CSI?1047h").first() shouldBe ""
            terminal.say("$CSI?1047l$CSI?1049l").frame().isAlternate shouldBe false
        }

        test("goes back to its start with a soft reset") {
            val terminal = terminal().say("$ALL$CSI?25l$CSI?6h${CSI}2;3r$CSI!p")
            terminal.cursor().isShown shouldBe true
            terminal.first() shouldBe ALL
        }
    }

    context("going back") {
        test("stops at the start of a line") {
            cursorAfter("ab\b\b\b") shouldBe "0,0"
        }

        test("reaches the line before when that wrapped and a program asked for it") {
            cursorAfter("$CSI?45habcdef\b\b", columns = 5) shouldBe "4,0"
            cursorAfter("$CSI?45habcde\b", columns = 5) shouldBe "4,0"
            cursorAfter("$CSI?45hab\r\n\b", columns = 5) shouldBe "0,1"
        }
    }

    context("the margins at the sides") {
        test("bound the cursor that is between them") {
            cursorAfter("$SIDES${CSI}1;4H${CSI}9C") shouldBe "4,0"
            cursorAfter("$SIDES${CSI}1;4H${CSI}9D") shouldBe "2,0"
            cursorAfter("$SIDES${CSI}1;4H\r") shouldBe "2,0"
            cursorAfter("$SIDES${CSI}1;4H\t") shouldBe "4,0"
            cursorAfter("$SIDES${CSI}1;4H${CSI}E") shouldBe "2,1"
        }

        test("leave the cursor outside alone") {
            cursorAfter("$SIDES${CSI}1;1H${CSI}1D") shouldBe "0,0"
            cursorAfter("$SIDES${CSI}1;8H${CSI}9C") shouldBe "9,0"
            cursorAfter("$SIDES${CSI}1;2H\r") shouldBe "0,0"
            cursorAfter("$SIDES${CSI}1;8H\t") shouldBe "8,0"
        }

        test("wrap the text within") {
            shownAfter("$SIDES${CSI}1;3Habcde") shouldContainExactly listOf("  abc", "  de", "", "")
        }

        test("go away with their mode") {
            cursorAfter("$SIDES$CSI?69l${CSI}1;4H${CSI}9C") shouldBe "9,0"
            cursorAfter("${CSI}3G${CSI}s${CSI}9G${CSI}u") shouldBe "2,0"
        }

        test("move the lines between them alone") {
            val terminal = terminal().say("$FOUR$CSI?69h${CSI}2;3s${CSI}1T")
            terminal.shown() shouldContainExactly listOf("a  a", "baab", "cbbc", "dccd")
            terminal.past().shouldBeEmpty()
        }
    }

    context("margins at the top and the bottom") {
        test("bound only the cursor between them") {
            cursorAfter("${CSI}2;3r${CSI}2;1H${CSI}9A") shouldBe "0,1"
            cursorAfter("${CSI}2;3r${CSI}2;1H${CSI}9B") shouldBe "0,2"
            cursorAfter("${CSI}2;3r${CSI}1;1H${CSI}9A") shouldBe "0,0"
            cursorAfter("${CSI}2;3r${CSI}4;1H${CSI}9B") shouldBe "0,3"
            cursorAfter("${CSI}2;0r${CSI}2;1H${CSI}9B") shouldBe "0,3"
        }
    }

    context("tabs") {
        test("are cleared one by one and set back") {
            val terminal = terminal(columns = 20).say("${CSI}9G${CSI}0g\r\t")
            terminal.cursorAt() shouldBe "16,0"
            terminal.say("$CSI?5W\r\t").cursorAt() shouldBe "8,0"
            terminal.say("\r${CSI}2I").cursorAt() shouldBe "16,0"
        }
    }

    test("the screen moves up by a line at a time without a margin") {
        val terminal = terminal().say("$FOUR${CSI}1;1H${ESC}M${ESC}D${ESC}E")
        terminal.shown() shouldContainExactly listOf("", "aaaa", "bbbb", "cccc")
        terminal.cursorAt() shouldBe "0,2"
    }
})
