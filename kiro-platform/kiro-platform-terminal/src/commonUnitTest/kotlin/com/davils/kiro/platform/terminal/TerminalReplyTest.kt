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
import com.davils.kiro.platform.terminal.fixture.DCS
import com.davils.kiro.platform.terminal.fixture.ESC
import com.davils.kiro.platform.terminal.fixture.OSC
import com.davils.kiro.platform.terminal.fixture.ST
import com.davils.kiro.platform.terminal.fixture.asked
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.terminal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.string.shouldStartWith

private const val EVIL: String = "EVIL"

private const val ASKED: String = "${CSI}c"

private const val TURNS: Int = 100

private const val QUESTIONS: Int = 10_000

private const val MOST: Int = 1_048_576

class TerminalReplyTest : FunSpec({
    context("an answer") {
        test("tells what the terminal is") {
            terminal().asked(ASKED) shouldStartWith "^[?6"
            terminal().asked("$CSI>c") shouldStartWith "^[>"
            terminal().asked("${CSI}5n") shouldBe "^[0n"
        }

        test("tells where the cursor is") {
            terminal().asked("${CSI}2;3H${CSI}6n") shouldBe "^[2;3R"
            terminal().asked("${CSI}2;3H$CSI?6n") shouldStartWith "^[?2;3"
        }

        test("tells the size") {
            terminal().asked("${CSI}18t") shouldBe "^[8;4;10t"
            val sized = Terminal(size = TerminalSize(columns = 10, rows = 4, cellWidth = 8, cellHeight = 16))
            sized.asked("${CSI}14t") shouldBe "^[4;64;80t"
            sized.asked("${CSI}16t") shouldBe "^[6;16;8t"
        }

        test("tells the state of a mode") {
            terminal().asked("$CSI?7\$p") shouldBe "^[?7;1\$y"
            terminal().asked("$CSI?2026\$p") shouldBe "^[?2026;2\$y"
            terminal().asked("$CSI?9999\$p") shouldBe "^[?9999;0\$y"
        }

        test("tells settings and abilities that are known") {
            terminal().asked("${CSI}2;3r$DCS\$qr$ST") shouldBe "^P1\$r2;3r^\\"
            terminal().asked("${CSI}1;31m$DCS\$qm$ST") shouldBe "^P1\$r0;1;31m^\\"
            terminal().asked("${CSI}93;48;5;20m$DCS\$qm$ST") shouldBe "^P1\$r0;93;48:5:20m^\\"
            terminal().asked("$DCS\$qxyz$ST") shouldBe "^P0\$r^\\"
            terminal().asked("$DCS+q544e$ST") shouldStartWith "^P1+r544"
            terminal().asked("$DCS+q5a5a$ST") shouldBe "^P0+r^\\"
        }

        test("tells the flags of the keyboard") {
            val terminal = terminal()
            terminal.asked("$CSI>5u$CSI?u") shouldBe "^[?5u"
            terminal.asked("$CSI<u$CSI?u") shouldBe "^[?0u"
        }
    }

    context("foreign text") {
        test("never comes back, whatever is asked") {
            val said = "${OSC}0;$EVIL$ST${OSC}2;$EVIL$ST${OSC}1;$EVIL$ST${OSC}7;file:///$EVIL$ST$EVIL" +
                "${OSC}52;c;RVZJTA==$ST${OSC}8;id=$EVIL;https://$EVIL$ST$DCS+q4556494c$ST$DCS\$q$EVIL$ST" +
                "${OSC}4;1;$EVIL$ST${OSC}11;$EVIL$ST${ESC}_G$EVIL$ST"
            val asked = listOf(
                "${CSI}21t", "${CSI}20t", ASKED, "$CSI>c", "$CSI=c", "$CSI>q", "${CSI}6n", "$CSI?6n", "$CSI?15n",
                "$CSI?25n", "$CSI?26n", "$CSI?55n", "$CSI?62n", "$CSI?63;1n", "${CSI}1;1;1;1;1;4*y", "\u0005",
                "${OSC}52;c;?$ST", "${OSC}4;1;?$ST", "${OSC}10;?$ST", "${OSC}0;?$ST", "${OSC}7;?$ST", "${CSI}1\$w",
                "${CSI}2\$w", "$CSI&w", "${CSI}1\$u", "${CSI}2\$u",
            ).joinToString(separator = "")
            terminal(columns = 80).asked(said + asked) shouldNotContain EVIL
            terminal(columns = 80).asked(said + asked) shouldNotContain "4556494c"
        }

        test("cannot fill the memory with questions") {
            val terminal = terminal()
            repeat(TURNS) { terminal.say(ASKED.repeat(QUESTIONS)) }
            terminal.takeReplies().length shouldBeLessThanOrEqual MOST
        }
    }

    context("the focus and the size") {
        test("are told only to a program that asked") {
            val terminal = terminal()
            terminal.focus(true)
            terminal.asked("") shouldBe ""
            terminal.say("$CSI?1004h")
            terminal.focus(true)
            terminal.focus(false)
            terminal.asked("") shouldBe "^[I^[O"
        }

        test("are told when the size changes") {
            val terminal = terminal()
            terminal.asked("$CSI?2048h") shouldStartWith "^[48;4;10"
            terminal.resize(TerminalSize(columns = 20, rows = 5))
            terminal.asked("") shouldStartWith "^[48;5;20"
        }
    }
})
