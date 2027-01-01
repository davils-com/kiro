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

import com.davils.kiro.platform.terminal.TerminalSettings
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.fixture.CSI
import com.davils.kiro.platform.terminal.fixture.ESC
import com.davils.kiro.platform.terminal.fixture.ST
import com.davils.kiro.platform.terminal.fixture.asked
import com.davils.kiro.platform.terminal.fixture.cells
import com.davils.kiro.platform.terminal.fixture.cursorAt
import com.davils.kiro.platform.terminal.fixture.encoded
import com.davils.kiro.platform.terminal.fixture.kitty
import com.davils.kiro.platform.terminal.fixture.kittyPixels
import com.davils.kiro.platform.terminal.fixture.partAfter
import com.davils.kiro.platform.terminal.fixture.picture
import com.davils.kiro.platform.terminal.fixture.pictureAfter
import com.davils.kiro.platform.terminal.fixture.pictures
import com.davils.kiro.platform.terminal.fixture.pixel
import com.davils.kiro.platform.terminal.fixture.pixels
import com.davils.kiro.platform.terminal.fixture.png
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.size
import com.davils.kiro.platform.terminal.fixture.terminal
import com.davils.kiro.platform.terminal.fixture.where
import com.davils.kiro.platform.terminal.picture.PictureCut
import com.davils.kiro.platform.terminal.picture.PictureFormat
import com.davils.kiro.platform.terminal.picture.PictureLayer
import com.davils.kompress.core.compress
import com.davils.kompress.deflate.Zlib
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString

private const val PARTS: Int = 100

private const val SHOWN: String = "a=T,i=1"

private const val SIX: Int = 6

private const val SECRET: String = "secret"

private const val UNKNOWN: String = "ENOTSUP:not supported"

private const val INVALID: String = "EINVAL:invalid"

private const val BROKEN: String = "EBADPNG:bad data"

private fun square(keys: String): String = kittyPixels(keys = keys, width = 20, height = 20)

class KittyPictureTest : FunSpec({
    context("sending") {
        test("keeps pixels and answers") {
            val terminal = terminal()
            terminal.asked(kittyPixels(keys = "a=T,i=7", width = 20, height = 20)) shouldBe "^_Gi=7;OK^\\"
            val picture = terminal.picture().picture
            picture.format shouldBe PictureFormat.Pixels
            picture.pixel(x = 1, y = 0) shouldBe "4 5 6 7"
            terminal.where() shouldContainExactly listOf("0..1 0..0")
            terminal.cursorAt() shouldBe "2,0"
        }

        test("gives pixels without transparency their fourth byte") {
            val text = kitty(keys = "a=T,f=24,s=2,v=1", bytes = ByteArray(SIX) { index -> (index + 1).toByte() })
            val picture = pictureAfter(text)
            picture.pixel(x = 0, y = 0) shouldBe "1 2 3 255"
            picture.pixel(x = 1, y = 0) shouldBe "4 5 6 255"
        }

        test("reads the size of a file") {
            val picture = pictureAfter(kitty(keys = "a=T,f=100", bytes = png("30x50")))
            picture.size() shouldBe "30x50"
            picture.format shouldBe PictureFormat.Encoded
        }

        test("unpacks compressed pixels") {
            val packed = Zlib().compress(ByteString(pixels(width = 4, height = 4)))
            val terminal = terminal()
            terminal.asked(kitty(keys = "a=T,i=1,o=z,s=4,v=4", bytes = packed.toByteArray())) shouldBe "^_Gi=1;OK^\\"
            terminal.picture().picture.pixel(x = 0, y = 1) shouldBe "16 17 18 19"
            terminal.asked(kitty(keys = "a=t,i=1,o=z,s=4,v=4", bytes = pixels(width = 4, height = 4))) shouldBe
                "^_Gi=1;$BROKEN^\\"
        }

        test("takes the data in parts") {
            val parts = encoded(pixels(width = 20, height = 20)).chunked(PARTS)
            val first = "${ESC}_Ga=T,i=3,s=20,v=20,m=1;${parts.first()}$ST"
            val rest = parts.subList(fromIndex = 1, toIndex = parts.lastIndex)
            val middle = rest.joinToString("") { part -> "${ESC}_Gm=1;$part$ST" }
            val terminal = terminal()
            terminal.asked("$first$middle") shouldBe ""
            terminal.pictures().shouldBeEmpty()
            terminal.asked("${ESC}_Gm=0;${parts.last()}$ST") shouldBe "^_Gi=3;OK^\\"
            terminal.pictures().size shouldBe 1
        }

        test("gives a numbered picture an own identifier") {
            val terminal = terminal()
            terminal.asked(kittyPixels(keys = "a=t,I=13", width = 1, height = 1)) shouldBe
                "^_Gi=2147483648,I=13;OK^\\"
            terminal.asked(kitty("a=p,I=13,p=4")) shouldBe "^_Gi=2147483648,I=13,p=4;OK^\\"
            terminal.pictures().size shouldBe 1
        }
    }

    context("an answer") {
        test("is left out on request and without an identifier") {
            terminal().asked(kittyPixels(keys = "a=T", width = 1, height = 1)) shouldBe ""
            terminal().asked(kittyPixels(keys = "a=T,i=1,q=1", width = 1, height = 1)) shouldBe ""
            terminal().asked(kitty("a=p,i=9,q=1")) shouldBe "^_Gi=9;ENOENT:not found^\\"
            terminal().asked(kitty("a=p,i=9,q=2")) shouldBe ""
        }

        test("to a question keeps nothing") {
            val terminal = terminal()
            terminal.asked(kittyPixels(keys = "a=q,i=5", width = 1, height = 1)) shouldBe "^_Gi=5;OK^\\"
            terminal.asked(kitty("a=p,i=5")) shouldBe "^_Gi=5;ENOENT:not found^\\"
        }

        test("names what is wrong in words of its own") {
            val wrong = mapOf(
                kitty(keys = "a=t,i=1,t=f,s=1,v=1", bytes = SECRET.encodeToByteArray()) to UNKNOWN,
                kitty(keys = "a=f,i=1") to UNKNOWN,
                kitty(keys = "a=t,i=1,s=2,v=2", bytes = ByteArray(3)) to BROKEN,
                kitty(keys = "a=t,i=1,f=100", bytes = ByteArray(50)) to BROKEN,
                "${ESC}_Ga=t,i=1,s=1,v=1;?$ST" to INVALID,
                kittyPixels(keys = "a=T,i=1,x=5", width = 1, height = 1) to INVALID,
                kittyPixels(keys = "a=T,i=1,P=2", width = 1, height = 1) to UNKNOWN,
            )
            wrong.forEach { [text, answer] -> terminal().asked(text) shouldBe "^_Gi=1;$answer^\\" }
        }

        test("tells when pictures are off or one is too large") {
            val off = terminal(settings = TerminalSettings(isPictureShown = false))
            off.asked(kittyPixels(keys = SHOWN, width = 1, height = 1)) shouldBe
                "^_Gi=1;$UNKNOWN^\\"
            val small = terminal(settings = TerminalSettings(pictureBytes = 2_000))
            small.asked(kittyPixels(keys = SHOWN, width = 30, height = 30)) shouldBe
                "^_Gi=1;EFBIG:too large^\\"
            small.asked(kittyPixels(keys = SHOWN, width = 20, height = 20)) shouldBe
                "^_Gi=1;EFBIG:too large^\\"
        }
    }

    context("showing") {
        test("cuts and stretches the picture") {
            val keys = "a=T,x=2,y=3,w=10,h=5,c=4,r=2,z=-1"
            val shown = partAfter(square(keys))
            shown.cut shouldBe PictureCut(x = 2, y = 3, width = 10, height = 5)
            shown.cells() shouldBe "0.0 0.0 4.0 2.0"
            shown.layer shouldBe PictureLayer.BelowText
        }

        test("keeps the shape when one side is given") {
            partAfter(square("a=T,c=8")).cells() shouldBe "0.0 0.0 8.0 4.0"
            partAfter(square("a=T,r=3")).cells() shouldBe "0.0 0.0 6.0 3.0"
        }

        test("starts inside a cell and leaves the cursor") {
            val terminal = terminal().say(square("a=T,X=5,Y=10,C=1"))
            terminal.picture().cells() shouldBe "0.5 0.5 2.0 1.0"
            terminal.where() shouldContainExactly listOf("0..2 0..1")
            terminal.cursorAt() shouldBe "0,0"
        }

        test("orders by depth") {
            val terminal = terminal().say(kittyPixels(keys = "a=t,i=1", width = 1, height = 1))
            terminal.say("${kitty("a=p,i=1,p=1,z=3,C=1")}${kitty("a=p,i=1,p=2,z=-2000000000,C=1")}")
            terminal.pictures().map { shown -> shown.layer } shouldContainExactly
                listOf(PictureLayer.BelowBackground, PictureLayer.AboveText)
        }

        test("moves a place with the same number") {
            val terminal = terminal().say(kittyPixels(keys = "a=T,i=1,p=1", width = 10, height = 20))
            terminal.say("${kitty("a=p,i=1,p=1")}${kitty("a=p,i=1,p=2")}").where() shouldContainExactly
                listOf("1..1 0..0", "2..2 0..0")
        }

        test("stays under text that is written over it and ends with the screen") {
            val terminal = terminal().say("${kittyPixels(keys = SHOWN, width = 20, height = 20)}\rab")
            terminal.where() shouldContainExactly listOf("0..1 0..0")
            terminal.say("${CSI}2J")
            terminal.pictures().shouldBeEmpty()
        }

        test("goes on after the terminal was made smaller") {
            val terminal = terminal().say("${kittyPixels(keys = SHOWN, width = 20, height = 40)}\r\nend")
            terminal.resize(TerminalSize(columns = 5, rows = 4))
            terminal.where() shouldContainExactly listOf("0..1 0..1")
        }
    }
})
