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

package com.davils.kiro.platform.terminal.picture

import com.davils.kiro.platform.terminal.TerminalSettings
import com.davils.kiro.platform.terminal.fixture.CSI
import com.davils.kiro.platform.terminal.fixture.asked
import com.davils.kiro.platform.terminal.fixture.cursorAfter
import com.davils.kiro.platform.terminal.fixture.cursorAt
import com.davils.kiro.platform.terminal.fixture.lines
import com.davils.kiro.platform.terminal.fixture.partAfter
import com.davils.kiro.platform.terminal.fixture.picture
import com.davils.kiro.platform.terminal.fixture.pictureAfter
import com.davils.kiro.platform.terminal.fixture.pictures
import com.davils.kiro.platform.terminal.fixture.picturesAfter
import com.davils.kiro.platform.terminal.fixture.pixel
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.sixel
import com.davils.kiro.platform.terminal.fixture.size
import com.davils.kiro.platform.terminal.fixture.terminal
import com.davils.kiro.platform.terminal.fixture.where
import com.davils.kiro.platform.terminal.fixture.whereAfter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val PAINT: String = "#1;2;100;0;0"

private const val TWO: String = "$PAINT#1~@"

private const val ONE: String = "$PAINT#1~"

private const val BLOCK: String = "$PAINT#1!30~-!30~-!30~-!30~"

private const val RED: String = "255 0 0 255"

private const val GREEN: String = "0 255 0 255"

private const val BLUE: String = "0 0 255 255"

private const val SMALL: Int = 2_000

private val OFF: TerminalSettings = TerminalSettings(isPictureShown = false)

class SixelTest : FunSpec({
    context("the drawing") {
        test("sets six pixels below each other with one sign") {
            val picture = pictureAfter(sixel(TWO))
            picture.format shouldBe PictureFormat.Pixels
            picture.size() shouldBe "2x6"
            picture.pixel(x = 0, y = 5) shouldBe RED
            picture.pixel(x = 1, y = 0) shouldBe RED
        }

        test("leaves out what no sign sets when it is asked to, and fills it otherwise") {
            val clear = pictureAfter(sixel(text = TWO, parameters = "0;1"))
            clear.pixel(x = 1, y = 5) shouldBe "0 0 0 0"
            pictureAfter(sixel(TWO)).pixel(x = 1, y = 5) shouldBe "24 24 27 255"
        }

        test("repeats, goes back and goes on in the next band") {
            val picture = pictureAfter(sixel("$PAINT#1!3~$#2;2;0;100;0#2?~-#1~"))
            picture.size() shouldBe "3x12"
            picture.pixel(x = 0, y = 0) shouldBe RED
            picture.pixel(x = 1, y = 0) shouldBe GREEN
            picture.pixel(x = 0, y = 11) shouldBe RED
        }

        test("knows colors by hue, lightness and saturation") {
            val hues = mapOf("0" to BLUE, "120" to RED, "240" to GREEN)
            hues.forEach { [hue, color] ->
                pictureAfter(sixel("#1;1;$hue;50;100#1~")).pixel(x = 0, y = 0) shouldBe color
            }
        }

        test("is as large as its raster says") {
            pictureAfter(sixel(""""1;1;20;30$ONE""")).size() shouldBe "20x30"
        }

        test("shows nothing when it is empty or larger than it may be") {
            listOf("", "-", "#1", "$PAINT#1!20000~", "$PAINT#1!").forEach { text ->
                picturesAfter(sixel(text)).shouldBeEmpty()
            }
            val settings = TerminalSettings(pictureBytes = SMALL)
            picturesAfter(sixel("$PAINT#1!600~"), settings).shouldBeEmpty()
            val cut = picturesAfter(sixel(""""1;1;5000;5000$ONE"""), settings).single()
            cut.picture.size() shouldBe "1x6"
        }

        test("stays hidden when pictures are off") {
            picturesAfter(sixel(BLOCK), OFF).shouldBeEmpty()
        }
    }

    test("what is shown compares by what it is and where") {
        val terminal = terminal().say(sixel(BLOCK))
        val [first, second] = List(2) { terminal.picture() }
        first shouldBe second
        first.hashCode() shouldBe second.hashCode()
        first shouldNotBe partAfter(sixel(TWO))
        first.toString() shouldBe
            "ShownPicture(TerminalPicture(1, Pixels, 30x24), rows=0..1, columns=0..2, layer=AboveText)"
    }

    context("the place") {
        test("is that of the cursor, which ends in the last line of the picture") {
            val terminal = terminal().say("ab${sixel(BLOCK)}")
            terminal.where() shouldContainExactly listOf("2..4 0..1")
            terminal.cursorAt() shouldBe "2,1"
        }

        test("is the upper left corner when the picture does not scroll") {
            val terminal = terminal().say("${lines("ab", "cd")}$CSI?80h${sixel(BLOCK)}")
            terminal.where() shouldContainExactly listOf("0..2 0..1")
            terminal.cursorAt() shouldBe "2,1"
        }

        test("leaves the cursor behind the picture on request") {
            cursorAfter("$CSI?8452h${sixel(BLOCK)}") shouldBe "3,1"
            cursorAfter("$CSI?8452h${CSI}8G${sixel(BLOCK)}") shouldBe "0,2"
        }

        test("moves with the lines into the history") {
            val terminal = terminal(rows = 3).say(lines(sixel(BLOCK), "", "", "end"))
            terminal.pictures().shouldBeEmpty()
            val past = terminal.frame(0).pictures.single()
            past.rows shouldBe 0..1
        }

        test("scrolls the screen when it does not fit") {
            val terminal = terminal(rows = 2).say(lines("one", "two${sixel(BLOCK)}"))
            terminal.where() shouldContainExactly listOf("3..5 0..1")
            terminal.frame().bottom shouldBe 1
        }
    }

    context("what is written over it") {
        test("hides that part of the picture") {
            whereAfter("${sixel(BLOCK)}${CSI}H${CSI}1CX") shouldContainExactly
                listOf("0..0 0..0", "2..2 0..0", "0..2 1..1")
        }

        test("or is erased takes it away") {
            whereAfter("${sixel(BLOCK)}${CSI}2K") shouldContainExactly listOf("0..2 0..0")
            whereAfter("${sixel(BLOCK)}${CSI}2J").shouldBeEmpty()
        }
    }

    context("the questions") {
        test("about the number of colors and the size are answered") {
            terminal().asked("$CSI?1;1;0S") shouldBe "^[?1;0;256S"
            terminal().asked("$CSI?2;1;0S") shouldBe "^[?2;0;100;80S"
            terminal().asked("$CSI?3;1;0S") shouldBe "^[?3;1S"
        }

        test("tell that pictures are off") {
            terminal(settings = OFF).asked("$CSI?1;1;0S") shouldBe "^[?1;1S"
            terminal(settings = OFF).asked("${CSI}c") shouldBe "^[?64;1;6;9;15;21;22;28;29c"
        }
    }
})
