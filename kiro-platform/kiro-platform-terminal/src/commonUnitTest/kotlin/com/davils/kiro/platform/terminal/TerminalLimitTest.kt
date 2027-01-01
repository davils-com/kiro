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
import com.davils.kiro.platform.terminal.fixture.Dice
import com.davils.kiro.platform.terminal.fixture.ESC
import com.davils.kiro.platform.terminal.fixture.OSC
import com.davils.kiro.platform.terminal.fixture.ST
import com.davils.kiro.platform.terminal.fixture.first
import com.davils.kiro.platform.terminal.fixture.firstAfter
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.terminal
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

private const val PIECES: String = "0123456789;:?>=!$\"' *+,-.@ABCDEFGHIJKLMPSTXZ`abcdefghilmnpqrstuvwxyz{|}~"

private val STARTS: List<String> = listOf(CSI, OSC, DCS, ESC, "${ESC}_G", ST, "\u0007", "\u6F22", "\r\n", "\t", "x")

private const val LONG: Int = 100_000

private const val TERMINALS: Int = 300

private const val TURNS: Int = 20

private const val BYTES: Int = 40

private const val MOST_PARTS: Int = 12

private const val MOST_SIGNS: Int = 8

private const val OFTEN: Int = 4

private fun Dice.size(): TerminalSize = TerminalSize(columns = 2 + next(BYTES), rows = 1 + next(MOST_PARTS))

private fun Dice.pieces(): String = buildString {
    repeat(1 + next(MOST_PARTS)) {
        append(STARTS[next(STARTS.size)])
        repeat(next(MOST_SIGNS)) { append(PIECES[next(PIECES.length)]) }
    }
}

class TerminalLimitTest : FunSpec({
    test("a broken sequence is given up and the text after it is shown") {
        firstAfter("${CSI}1;2\u0018ab") shouldBe "ab"
        firstAfter("$CSI?99999999999999999zab") shouldBe "ab"
        firstAfter("${OSC}2;never$ESC[mab") shouldBe "ab"
    }

    test("huge numbers stay within the screen") {
        val terminal = terminal()
        listOf("@", "L", "M", "P", "S", "T", "X", "b", "A", "B", "C", "D", "H", "I", "Z").forEach { final ->
            terminal.say("a${CSI}2147483647$final${CSI}0$final")
        }
        terminal.frame().lines shouldHaveSize OFTEN
    }

    test("a text without an end does not fill the memory") {
        val terminal = terminal(settings = TerminalSettings(sequenceBytes = 1_000))
        terminal.say("${OSC}2;" + "a".repeat(LONG) + "${ST}ok")
        terminal.first() shouldBe "ok"
    }

    test("random data neither breaks nor hangs it") {
        val dice = Dice()
        repeat(TERMINALS) {
            val terminal = Terminal(size = dice.size())
            shouldNotThrowAny {
                repeat(TURNS) {
                    terminal.say(dice.pieces())
                    terminal.feed(dice.bytes(BYTES))
                    if (dice.next(OFTEN) == 0) terminal.resize(dice.size())
                    terminal.frame()
                    terminal.text(terminal.all())
                }
            }
        }
    }

    test("a size outside the limits is refused") {
        shouldThrow<IllegalArgumentException> { TerminalSize(columns = 1, rows = 1) }
        shouldThrow<IllegalArgumentException> { TerminalSize(columns = 10, rows = 0) }
        shouldThrow<IllegalArgumentException> { TerminalSize(columns = 2_000, rows = 10) }
    }
})
