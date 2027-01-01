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

package com.davils.kiro.platform.terminal.cursor

import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.cell.CellColor
import com.davils.kiro.platform.terminal.fixture.CSI
import com.davils.kiro.platform.terminal.fixture.asked
import com.davils.kiro.platform.terminal.fixture.lines
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.terminal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val TWO: String = "$CSI>1;2:1:2:3:4 q"

private const val BLUE: Int = 4

private const val GREY: Int = 0x010203

private val BOTH: List<String> = listOf("0,1 Block", "2,3 Block")

private fun Terminal.colors(): ExtraCursors = frame().extraCursors

private fun Terminal.extra(): List<String> = frame().extraCursors.cursors.map { cursor ->
    "${cursor.line - frame().bottom},${cursor.column} ${cursor.shape}"
}

private fun extraAfter(text: String): List<String> = terminal().run { say(text).extra() }

class ExtraCursorTest : FunSpec({
    test("a program asks what is known") {
        terminal().asked("$CSI> q") shouldBe "^[>1;2;3;29;30;40;100;101 q"
    }

    test("cursors stand at points, in rectangles and at the main one") {
        extraAfter(TWO) shouldContainExactly BOTH
        extraAfter("$CSI>2;4:1:1:2:2 q") shouldContainExactly
            listOf("0,0 Bar", "0,1 Bar", "1,0 Bar", "1,1 Bar")
        extraAfter("ab$CSI>3;0 q") shouldContainExactly listOf("0,2 Underline")
        val small = terminal(columns = 2, rows = 1).say("$CSI>1;4 q")
        small.extra().size shouldBe 2
    }

    test("one follows the shape of the main cursor") {
        extraAfter("$CSI>29;2:1:1 q${CSI}3 q") shouldContainExactly listOf("0,0 Underline")
    }

    test("what lies outside or is no whole place is left out") {
        extraAfter("$CSI>1;2:9:9:1;4:1:1:2;7:1:1 q$CSI>77;2:1:1 q").shouldBeEmpty()
        extraAfter("$CSI>1;4:4:10:9:99 q") shouldContainExactly listOf("3,9 Block")
    }

    test("they stay when the screen scrolls and are not in the history") {
        val terminal = terminal(rows = 3).say("$TWO${lines("", "", "", "", "")}")
        terminal.extra() shouldContainExactly BOTH
        val past = terminal.frame(0).extraCursors
        past.cursors.shouldBeEmpty()
    }

    test("they go one by one, with the screen, with a reset and with a smaller size") {
        extraAfter("$TWO$CSI>0;2:1:2 q") shouldContainExactly listOf("2,3 Block")
        listOf("$CSI>0;4 q", "${CSI}2J", "${CSI}3J", "${CSI}22J", "$CSI?1049h", "\u001Bc").forEach { text ->
            extraAfter("$TWO$text").shouldBeEmpty()
        }
        val terminal = terminal().say(TWO)
        terminal.resize(TerminalSize(columns = 3, rows = 4))
        terminal.extra() shouldContainExactly listOf("0,1 Block")
    }

    test("a program asks where they are") {
        terminal().asked("$CSI>100 q") shouldBe "^[>100 q"
        terminal().asked("$TWO$CSI>100 q") shouldBe "^[>100;1:2:1:2;1:2:3:4 q"
    }

    test("they have a color of their own") {
        val terminal = terminal()
        terminal.colors().paint shouldBe CursorPaint.Usual
        terminal.asked("$CSI>40;5:4 q$CSI>30;2:1:2:3 q$CSI>101 q") shouldBe "^[>101;30:2:1:2:3;40:5:4 q"
        terminal.colors().paint.color shouldBe CellColor.indexed(BLUE)
        terminal.colors().textPaint.color shouldBe CellColor.rgb(GREY)
        terminal.asked("$CSI>40;1 q$CSI>30;0 q$CSI>40;9 q$CSI>40 q$CSI>101 q") shouldBe "^[>101;30:0;40:1 q"
        terminal.colors().paint.isSwapped shouldBe true
    }

    test("the values compare by what they say") {
        val paint = CursorPaint(isSwapped = false, color = CellColor.indexed(BLUE))
        paint shouldBe CursorPaint(isSwapped = false, color = CellColor.indexed(BLUE))
        paint.hashCode() shouldBe CursorPaint(isSwapped = false, color = CellColor.indexed(BLUE)).hashCode()
        paint shouldNotBe CursorPaint.Usual
        paint.toString() shouldBe "CursorPaint(isSwapped=false, color=CellColor(4))"
        "${terminal().colors()}" shouldBe
            "ExtraCursors(cursors=0, paint=CursorPaint(isSwapped=false, color=usual), " +
            "textPaint=CursorPaint(isSwapped=false, color=usual))"
    }
})
