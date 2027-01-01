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
import com.davils.kiro.platform.terminal.fixture.file
import com.davils.kiro.platform.terminal.fixture.kitty
import com.davils.kiro.platform.terminal.fixture.kittyPixels
import com.davils.kiro.platform.terminal.fixture.png
import com.davils.kiro.platform.terminal.fixture.sixel
import com.davils.kiro.platform.terminal.fixture.terminal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.longs.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

private const val WORD: String = "strange"

private const val WORD_IN_HEX: String = "737472616e6765"

private const val TERMINALS: Int = 120

private const val TURNS: Int = 40

private const val HISTORY: Int = 50

private const val PICTURES: Int = 20_000

private const val PIXEL: Int = 4

private const val OFTEN: Int = 3

private const val BYTE: Int = 256

private const val LONGEST_PART: Int = 7

private const val MOST_COLUMNS: Int = 40

private const val MOST_ROWS: Int = 9

private val SETTINGS: TerminalSettings = TerminalSettings(historyLines = HISTORY, pictureBytes = PICTURES)

private val WHOLE: List<String> = listOf(
    kittyPixels(keys = "a=T,f=32,i=7", width = 8, height = 8),
    kittyPixels(keys = "a=T,f=32,i=9,c=3,r=2,z=-1", width = 30, height = 20),
    kitty(keys = "a=T,f=100,i=3", bytes = png("20x10")),
    kitty("a=p,i=7,c=2"),
    kitty("a=d,d=a"),
    kitty("a=q,i=5,s=1,v=1,f=32", bytes = ByteArray(PIXEL)),
    sixel("#1;2;100;0;0#1!20~-!20~"),
    file(png("12x12")),
    "${OSC}66;s=2:w=3;$WORD$ST",
    "${OSC}66;n=1:d=2:v=1;$WORD$ST",
    "$CSI>29;2:2:3;2:1:1 q",
    "$CSI>0;4 q",
    "${OSC}2;$WORD\u0007",
    "${CSI}21t",
    "${OSC}52;c;?$ST",
    "${OSC}10;?$ST${OSC}4;1;?$ST",
    "$DCS+q$WORD_IN_HEX$ST",
    "$DCS\$q$WORD$ST",
    "${CSI}c$CSI>c$CSI>q${CSI}6n$CSI?u",
    "${OSC}8;id=$WORD;https://$WORD.example$ST$WORD${OSC}8;;$ST",
    "$CSI?1049h$WORD$CSI?1049l",
    "${ESC}7${CSI}2;3r$CSI?6h$WORD${ESC}8",
    "\u6F22\uFE0F\u200D$WORD\r\n",
)

private fun Dice.broken(bytes: ByteArray): ByteArray {
    if (next(OFTEN) != 0) return bytes
    val place = next(bytes.size)
    val changed = bytes.copyOf()
    changed[place] = next(BYTE).toByte()
    val kinds = listOf(changed, bytes.copyOf(place), bytes.copyOfRange(fromIndex = place, toIndex = bytes.size))
    return kinds[next(kinds.size)]
}

private fun Dice.size(): TerminalSize = TerminalSize(columns = 2 + next(MOST_COLUMNS), rows = 1 + next(MOST_ROWS))

private fun Dice.noise(): ByteArray = broken(WHOLE[next(WHOLE.size)].encodeToByteArray())

private fun Terminal.pictureBytes(): Int {
    val pictures = frame().pictures.map { shown -> shown.picture }
    return pictures.distinct().sumOf { picture -> picture.bytes.size }
}

class TerminalNoiseTest : FunSpec({
    test("broken pictures, sizes and questions neither break it nor pass its limits") {
        val dice = Dice()
        repeat(TERMINALS) {
            val terminal = terminal(columns = 20, rows = 6, settings = SETTINGS)
            repeat(TURNS) {
                terminal.feed(dice.noise())
                if (dice.next(OFTEN) == 0) terminal.resize(dice.size())
                val frame = terminal.frame()
                frame.lines.size shouldBe terminal.size.rows
                frame.bottom - frame.first shouldBeLessThanOrEqual HISTORY.toLong()
                terminal.pictureBytes() shouldBeLessThanOrEqual PICTURES
            }
        }
    }

    test("an answer never holds what a program wrote") {
        val dice = Dice()
        repeat(TERMINALS) {
            val terminal = terminal(settings = SETTINGS)
            repeat(TURNS) { terminal.feed(dice.noise()) }
            val replies = terminal.takeReplies().lowercase()
            replies shouldNotContain WORD
            replies shouldNotContain WORD_IN_HEX
        }
    }

    test("it makes no difference in which parts the data comes") {
        val dice = Dice()
        repeat(TERMINALS) {
            val whole = terminal(settings = SETTINGS)
            val parts = terminal(settings = SETTINGS)
            repeat(TURNS) {
                val bytes = dice.noise()
                whole.feed(bytes)
                val length = 1 + dice.next(LONGEST_PART)
                (bytes.indices step length).forEach { from ->
                    parts.feed(bytes = bytes, from = from, to = minOf(a = bytes.size, b = from + length))
                }
            }
            parts.text(parts.all()) shouldBe whole.text(whole.all())
            parts.takeReplies() shouldBe whole.takeReplies()
            parts.frame().cursor shouldBe whole.frame().cursor
            parts.pictureBytes() shouldBe whole.pictureBytes()
        }
    }
})
