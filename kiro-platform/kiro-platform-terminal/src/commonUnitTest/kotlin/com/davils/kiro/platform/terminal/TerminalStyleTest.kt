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
import com.davils.kiro.platform.terminal.cell.TerminalLine
import com.davils.kiro.platform.terminal.cell.UnderlineKind
import com.davils.kiro.platform.terminal.color.TerminalColors
import com.davils.kiro.platform.terminal.color.TerminalPalette
import com.davils.kiro.platform.terminal.fixture.CSI
import com.davils.kiro.platform.terminal.fixture.OSC
import com.davils.kiro.platform.terminal.fixture.ST
import com.davils.kiro.platform.terminal.fixture.asked
import com.davils.kiro.platform.terminal.fixture.line
import com.davils.kiro.platform.terminal.fixture.linkAt
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.style
import com.davils.kiro.platform.terminal.fixture.terminal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

private const val LAST_KIND: Int = 5

private const val MIXED: Int = 0x010203

private const val RED: Int = 0x112233

private const val GRAY: Int = 0x445566

private const val ERASED: Int = 5

private val BLUE: CellColor = CellColor.indexed(4)

private fun lineAfter(text: String): TerminalLine {
    val terminal = terminal().say(text)
    return terminal.line(0)
}

private fun colors(): TerminalColors = terminal().frame().colors

private fun underlineOf(kind: Int): UnderlineKind = styled("4:$kind").styleAt(0).underline

private fun styled(code: String): TerminalLine = lineAfter("$CSI${code}ma")

class TerminalStyleTest : FunSpec({
    context("a style") {
        test("is set and taken back part by part") {
            val terminal = terminal().say("${CSI}1;3;7;9;53ma${CSI}22;23mb${CSI}mc")
            val first = terminal.style(row = 0, column = 0)
            val states = listOf(first.isBold, first.isItalic, first.isInverse, first.isStruck, first.isOverlined)
            states.toSet() shouldBe setOf(true)
            val second = terminal.style(row = 0, column = 1)
            listOf(second.isBold, second.isItalic, second.isInverse) shouldBe listOf(false, false, true)
            terminal.style(row = 0, column = 2).isInverse shouldBe false
        }

        test("knows every kind of underline and its color") {
            val kinds = (0..LAST_KIND).map { kind -> underlineOf(kind) }
            kinds shouldBe UnderlineKind.entries.toList()
            val terminal = terminal().say("${CSI}4;58:2::1:2:3ma")
            terminal.line(0).underlineAt(0) shouldBe CellColor.rgb(MIXED)
        }

        test("takes colors by name, by number and exactly, in both spellings") {
            val cases = mapOf(
                "31" to CellColor.indexed(1),
                "97" to CellColor.indexed(15),
                "38;5;200" to CellColor.indexed(200),
                "38:5:200" to CellColor.indexed(200),
                "38;2;1;2;3" to CellColor.rgb(MIXED),
                "38:2:1:2:3" to CellColor.rgb(MIXED),
                "38:2::1:2:3" to CellColor.rgb(MIXED),
                "31;39" to CellColor.Default,
            )
            cases.forEach { [code, color] -> styled(code).frontAt(0) shouldBe color }
            styled("44").backAt(0) shouldBe BLUE
        }

        test("colors what is erased") {
            styled("44m${CSI}2K${CSI}0").backAt(ERASED) shouldBe BLUE
        }
    }

    context("the colors of the palette") {
        test("are changed, asked for and given back") {
            val terminal = terminal()
            terminal.say("${OSC}4;1;rgb:11/22/33$ST${OSC}11;#445566$ST")
            val frame = terminal.frame()
            frame.colors.rgbOf(CellColor.indexed(1)) shouldBe RED
            frame.colors.background shouldBe GRAY
            terminal.asked("${OSC}11;?$ST") shouldBe "^]11;rgb:4444/5555/6666^\\"
            terminal.asked("${OSC}4;1;?$ST") shouldBe "^]4;1;rgb:1111/2222/3333^\\"
            terminal.say("${OSC}104$ST${OSC}111$ST")
            val after = terminal.frame().colors
            after.rgbOf(CellColor.indexed(1)) shouldBe TerminalPalette.Dark.indexed(1)
            after.background shouldBe TerminalPalette.Dark.background
        }

        test("have no exact color for the default one") {
            val colors = colors()
            val exact = colors.rgbOf(CellColor.Default)
            exact.shouldBeNull()
            colors.rgbOf(CellColor.rgb(MIXED)) shouldBe MIXED
        }

        test("tell a program that asked when they turn light") {
            val terminal = terminal().say("$CSI?2031h")
            terminal.asked("$CSI?996n") shouldBe "^[?997;1n"
            val dark = TerminalPalette.Dark
            terminal.palette = TerminalPalette(
                foreground = 0,
                background = 0xFFFFFF,
                cursor = 0,
                selection = 0,
                selectionText = 0,
                ansi = dark.ansi,
                isDark = false,
            )
            terminal.asked("") shouldBe "^[?997;2n"
        }
    }

    context("a link") {
        test("covers the cells between its start and its end") {
            val terminal = terminal().say("${OSC}8;id=7;https://a.example$ST" + "ab${OSC}8;;${ST}c")
            terminal.linkAt(1)?.target shouldBe "https://a.example"
            terminal.linkAt(2).shouldBeNull()
        }

        test("is refused when it hides something") {
            val line = lineAfter("${OSC}8;;https://a.example/ b${ST}a")
            line.linkAt(0).shouldBeNull()
        }
    }
})
