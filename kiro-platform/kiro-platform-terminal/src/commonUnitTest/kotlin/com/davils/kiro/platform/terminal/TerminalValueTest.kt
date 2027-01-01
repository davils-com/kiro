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

import com.davils.kiro.platform.terminal.cell.CellColor
import com.davils.kiro.platform.terminal.cell.TerminalLink
import com.davils.kiro.platform.terminal.color.TerminalColors
import com.davils.kiro.platform.terminal.color.TerminalPalette
import com.davils.kiro.platform.terminal.fixture.CSI
import com.davils.kiro.platform.terminal.fixture.OSC
import com.davils.kiro.platform.terminal.fixture.ST
import com.davils.kiro.platform.terminal.fixture.asked
import com.davils.kiro.platform.terminal.fixture.line
import com.davils.kiro.platform.terminal.fixture.lines
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.shown
import com.davils.kiro.platform.terminal.fixture.style
import com.davils.kiro.platform.terminal.fixture.terminal
import com.davils.kiro.platform.terminal.fixture.visible
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.frame.TerminalRange
import com.davils.kiro.platform.terminal.input.MouseAction
import com.davils.kiro.platform.terminal.input.MouseKind
import com.davils.kiro.platform.terminal.machine.internal.PictureAnswer
import com.davils.kiro.platform.terminal.machine.internal.ReplyText
import com.davils.kiro.platform.terminal.search.TerminalQuery
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldNotContain

private const val SECRET: String = "secret"

private const val ALL_DONE: String = "_Gi=3,I=4,p=5;OK^\\"

private const val INDEXES: Int = 256

private const val COLUMNS: Int = 9

private const val FRONT: Int = 0x010203

private const val GIVEN: Int = 0x040506

private const val MOVED: Int = 3

private val START: TerminalPlace = TerminalPlace(line = 1, column = 2)

private val END: TerminalPlace = TerminalPlace(line = 3, column = 2)

private fun <T : Any> refused(block: () -> T) {
    val _ = shouldThrow<IllegalArgumentException> { block() }
}

class TerminalValueTest : FunSpec({
    context("a range") {
        test("is the same with the same ends") {
            val range = TerminalRange.of(from = START, to = END)
            range shouldBe TerminalRange.of(from = END, to = START)
            range.hashCode() shouldBe TerminalRange.of(from = START, to = END).hashCode()
            range shouldNotBe TerminalRange.of(from = START, to = END, isBlock = true)
            range shouldNotBe TerminalRange.of(from = START, to = START)
        }

        test("covers cells of its lines only") {
            val range = TerminalRange.of(from = START, to = END)
            range.cellsOf(line = 0, columns = COLUMNS).shouldBeNull()
            val covered = (START.line..END.line).map { line -> range.cellsOf(line = line, columns = COLUMNS) }
            covered shouldBe listOf(2 until COLUMNS, 0 until COLUMNS, 0..1)
            range.isEmpty shouldBe false
            TerminalRange.of(from = START, to = END, isBlock = true).isEmpty shouldBe true
        }
    }

    context("colors") {
        test("have a cube and a ramp of grays behind their names") {
            val palette = TerminalPalette.Dark
            val cases = mapOf(16 to 0, 196 to 0xFF0000, 67 to 0x5F87AF, 232 to 0x080808, 255 to 0xEEEEEE)
            cases.forEach { [index, rgb] -> palette.indexed(index) shouldBe rgb }
            refused { palette.indexed(INDEXES) }
            refused { CellColor.indexed(-1) }
        }

        test("of the cursor and the text can be changed") {
            val terminal = terminal().say("${OSC}10;#010203$ST${OSC}12;#040506$ST")
            val colors = terminal.frame().colors
            listOf(colors.foreground, colors.cursor) shouldBe listOf(FRONT, GIVEN)
            val usual = TerminalColors(palette = TerminalPalette.Dark, changes = emptyMap())
            usual.foreground shouldBe TerminalPalette.Dark.foreground
            usual.cursor shouldBe TerminalPalette.Dark.cursor
        }

        test("are given back one by one, and a wrong number changes nothing") {
            val terminal = terminal().say("${OSC}4;1;#010203;2;#040506;999;#070809;3$ST${OSC}104;1;x$ST")
            val colors = terminal.frame().colors
            colors.rgbOf(CellColor.indexed(1)) shouldBe TerminalPalette.Dark.indexed(1)
            colors.rgbOf(CellColor.indexed(2)) shouldBe GIVEN
        }

        test("need all sixteen names") {
            val dark = TerminalPalette.Dark
            refused {
                TerminalPalette(
                    foreground = 0,
                    background = 0,
                    cursor = 0,
                    selection = 0,
                    selectionText = 0,
                    ansi = dark.ansi.drop(1),
                    isDark = true,
                )
            }
            dark shouldNotBe TerminalPalette(
                foreground = 0,
                background = 0,
                cursor = 0,
                selection = 0,
                selectionText = 0,
                ansi = dark.ansi,
                isDark = true,
            )
        }

        test("are told however the question ended") {
            terminal().asked("${OSC}11;?\u0007") shouldBe "^]11;rgb:1818/1818/1b1b^\\"
            terminal().asked("${OSC}17;?$ST") shouldBe "^]17;rgb:3f3f/3f3f/4646^\\"
        }
    }

    context("settings") {
        test("outside their bounds are refused") {
            refused { TerminalSettings(historyLines = -1) }
            refused { TerminalSettings(pictureBytes = -1) }
            refused { TerminalSettings(sequenceBytes = 0) }
            refused { TerminalSize(columns = 9, rows = 9, cellWidth = -1) }
        }
    }

    context("a style") {
        test("knows the ones that are seldom used") {
            val terminal = terminal().say("${CSI}2;5;8ma")
            val style = terminal.style(row = 0, column = 0)
            listOf(style.isFaint, style.isBlinking, style.isHidden) shouldBe listOf(true, true, true)
        }

        test("moves with its underline and its link") {
            val styled = "${CSI}4;58;5;3m${OSC}8;;https://a.example${ST}b${OSC}8;;$ST${CSI}m"
            val terminal = terminal().say("a${styled}c${CSI}1G${CSI}2@")
            terminal.shown().first() shouldBe "  abc"
            val line = terminal.line(0)
            line.underlineAt(MOVED) shouldBe CellColor.indexed(MOVED)
            line.linkAt(MOVED)?.target shouldBe "https://a.example"
            line.linkAt(2).shouldBeNull()
            val shorter = terminal.say("${CSI}3P")
            shorter.shown().first() shouldBe "bc"
            terminal.line(0).underlineAt(1) shouldBe CellColor.Default
            val lower = terminal.say("\r\n${CSI}1;1;1;2;1;2;1;1\$v")
            lower.line(1).linkAt(0)?.target shouldBe "https://a.example"
        }
    }

    context("the answer to a picture") {
        test("names it by its numbers alone") {
            val told = ReplyText.picture(id = 3, number = 4, place = 5, answer = PictureAnswer.Done)
            visible(told.text) shouldBe ALL_DONE
            val answers = PictureAnswer.entries.map { answer ->
                ReplyText.picture(id = 1, number = 0, place = 0, answer = answer).text
            }
            answers.toSet().size shouldBe PictureAnswer.entries.size
            refused { ReplyText.style(listOf(SECRET)) }
        }
    }

    test("no word of a program is shown by what holds it") {
        val terminal = terminal(columns = 20).say(lines(SECRET, SECRET))
        val shown = listOf(
            TerminalLink(SECRET),
            TerminalQuery(SECRET),
            TerminalEvent.Title(SECRET),
            TerminalEvent.Folder(path = SECRET, host = SECRET),
            TerminalEvent.Clipboard(SECRET),
            TerminalEvent.Notification(title = SECRET, body = SECRET),
            terminal,
            terminal.frame(),
            terminal.line(0),
            terminal.frame().colors,
        )
        shown.joinToString() shouldNotContain SECRET
    }

    test("what holds no words says what it is") {
        val shown = listOf(
            TerminalEvent.Progress(state = ProgressState.Running, percent = 5),
            TerminalEvent.CommandStarted(1),
            TerminalEvent.CommandEnded(number = 1, exitCode = null, millis = 2),
            TerminalEvent.Pointer(null),
            TerminalRange.of(from = START, to = START),
            CellColor.indexed(3),
            CellColor.rgb(1),
            MouseAction(kind = MouseKind.Press, button = null, column = 1, row = 2),
        )
        shown.map { value -> "$value" } shouldBe listOf(
            "Progress(state=Running, percent=5)",
            "CommandStarted(1)",
            "CommandEnded(1, exitCode=, millis=2)",
            "Pointer()",
            "TerminalRange(TerminalPlace(line=1, column=2), TerminalPlace(line=1, column=2), isBlock=false)",
            "CellColor(3)",
            "CellColor(rgb=1)",
            "MouseAction(Press, button=, column=1, row=2)",
        )
    }
})
