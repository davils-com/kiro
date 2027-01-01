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

package com.davils.kiro.platform.terminal.picture.kitty

import com.davils.kiro.platform.terminal.fixture.CSI
import com.davils.kiro.platform.terminal.fixture.cells
import com.davils.kiro.platform.terminal.fixture.first
import com.davils.kiro.platform.terminal.fixture.kittyPixels
import com.davils.kiro.platform.terminal.fixture.line
import com.davils.kiro.platform.terminal.fixture.lines
import com.davils.kiro.platform.terminal.fixture.partAfter
import com.davils.kiro.platform.terminal.fixture.pictures
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.terminal
import com.davils.kiro.platform.terminal.fixture.where
import com.davils.kiro.platform.terminal.frame.ShownPicture
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val MARK: String = "\uDBFB\uDEEE"

private const val ZERO: String = "\u0305"

private const val FIRST: String = "\u030D"

private const val SECOND: String = "\u030E"

private const val COLOR: String = "${CSI}38;5;42m"

private val PICTURE: String = kittyPixels(keys = "a=T,U=1,i=42,c=3,r=2", width = 30, height = 40)

class PlaceholderTest : FunSpec({
    test("marks show the parts they name") {
        val rows = lines("$MARK$ZERO$ZERO$MARK$ZERO$FIRST", "$MARK$FIRST$ZERO$MARK$FIRST$FIRST")
        val terminal = terminal().say("$PICTURE$COLOR$rows")
        terminal.where() shouldContainExactly listOf("0..1 0..0", "0..1 1..1")
        terminal.pictures().map(ShownPicture::cells) shouldContainExactly List(2) { "0.0 0.0 3.0 2.0" }
    }

    test("a mark without a place goes on where the one before it ended") {
        val terminal = terminal().say("$PICTURE$COLOR$MARK$ZERO$MARK$MARK")
        terminal.where() shouldContainExactly listOf("0..2 0..0")
    }

    test("a mark can start anywhere in the picture") {
        val shown = partAfter("$PICTURE$COLOR  $MARK$FIRST$SECOND")
        shown.columns shouldBe 2..2
        shown.cells() shouldBe "0.0 -1.0 3.0 2.0"
    }

    test("a picture keeps its shape in its cells") {
        val wide = kittyPixels(keys = "a=T,U=1,i=42,c=4,r=4", width = 40, height = 40)
        val shown = partAfter("$wide$COLOR$MARK$ZERO$ZERO")
        shown.cells() shouldBe "0.0 1.0 4.0 2.0"
    }

    test("an exact color and a third mark name a large identifier") {
        val large = kittyPixels(keys = "a=T,U=1,i=33620227,c=1,r=1", width = 1, height = 1)
        val terminal = terminal().say("$large${CSI}38;2;1;1;3m$MARK$ZERO$ZERO$SECOND")
        terminal.pictures().size shouldBe 1
    }

    test("the color of the underline names the place") {
        val terminal = terminal().say("$PICTURE${CSI}58;5;9m$COLOR$MARK$ZERO$ZERO")
        terminal.pictures().shouldBeEmpty()
        val numbered = kittyPixels(keys = "a=T,U=1,i=42,p=9,c=3,r=2", width = 30, height = 40)
        terminal.say("$numbered\r$MARK$ZERO$ZERO").pictures().size shouldBe 1
    }

    test("marks without a picture show nothing and are spaces in the text") {
        val terminal = terminal().say("$COLOR$MARK$ZERO${ZERO}x")
        terminal.pictures().shouldBeEmpty()
        terminal.first() shouldBe " x"
        terminal.line(0).textAt(0) shouldBe ""
    }
})
