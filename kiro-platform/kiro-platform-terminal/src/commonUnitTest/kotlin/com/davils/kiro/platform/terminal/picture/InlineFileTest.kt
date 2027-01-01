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
import com.davils.kiro.platform.terminal.fixture.OSC
import com.davils.kiro.platform.terminal.fixture.ST
import com.davils.kiro.platform.terminal.fixture.cells
import com.davils.kiro.platform.terminal.fixture.cursorAfter
import com.davils.kiro.platform.terminal.fixture.cursorAt
import com.davils.kiro.platform.terminal.fixture.encoded
import com.davils.kiro.platform.terminal.fixture.file
import com.davils.kiro.platform.terminal.fixture.partAfter
import com.davils.kiro.platform.terminal.fixture.picture
import com.davils.kiro.platform.terminal.fixture.pictures
import com.davils.kiro.platform.terminal.fixture.picturesAfter
import com.davils.kiro.platform.terminal.fixture.png
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.terminal
import com.davils.kiro.platform.terminal.fixture.where
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val TWO: String = "40x40"

private const val ONE: String = "20x20"

private const val LENGTH: Int = 40

private const val SMALL: Int = 30

private const val PART: Int = 8

private const val END: String = "${OSC}1337;FileEnd$ST"

private fun cellsAfter(keys: String): String = partAfter(file(png(TWO), "inline=1;$keys")).cells()

class InlineFileTest : FunSpec({
    test("a file is shown in its own size and the cursor goes behind it") {
        val terminal = terminal().say("a${file(png(TWO))}")
        terminal.where() shouldContainExactly listOf("1..4 0..1")
        terminal.picture().picture.format shouldBe PictureFormat.Encoded
        terminal.cursorAt() shouldBe "5,1"
    }

    test("the cursor stays on request") {
        cursorAfter(file(png(TWO), "inline=1;doNotMoveCursor=1")) shouldBe "0,0"
    }

    test("a wide file shrinks to the width of the terminal") {
        partAfter(file(png("400x200"))).cells() shouldBe "0.0 0.0 10.0 2.5"
    }

    test("a size is given in cells, pixels or parts of the screen and keeps the shape") {
        cellsAfter("width=8") shouldBe "0.0 0.0 8.0 4.0"
        cellsAfter("height=60px") shouldBe "0.0 0.0 6.0 3.0"
        cellsAfter("width=50%;height=1") shouldBe "0.0 0.0 2.0 1.0"
        cellsAfter("width=6;height=1;preserveAspectRatio=0") shouldBe "0.0 0.0 6.0 1.0"
        cellsAfter("width=auto;height=3cm") shouldBe "0.0 0.0 4.0 2.0"
    }

    test("a file comes in parts as well") {
        val chunks = encoded(png(ONE)).chunked(PART)
        val parts = chunks.joinToString(separator = "") { part -> "${OSC}1337;FilePart=$part$ST" }
        val terminal = terminal().say("${OSC}1337;MultipartFile=inline=1$ST$parts$END")
        terminal.where() shouldContainExactly listOf("0..1 0..0")
        terminal.say("$parts$END")
        terminal.pictures().size shouldBe 1
    }

    test("nothing is shown that is no picture, is not meant to be shown or is too large") {
        val files = listOf(
            file(ByteArray(LENGTH)),
            file(bytes = png(ONE), keys = "name=YQ=="),
            file(png("0x20")),
            file(png("10001x1")),
            file(png("9000x9000")),
            "${OSC}1337;File=inline=1:???$ST",
            "${OSC}1337;File=inline=1$ST",
        )
        files.forEach { text -> picturesAfter(text).shouldBeEmpty() }
        val settings = listOf(TerminalSettings(pictureBytes = SMALL), TerminalSettings(isPictureShown = false))
        settings.forEach { set -> picturesAfter(file(png(ONE)), set).shouldBeEmpty() }
    }
})
