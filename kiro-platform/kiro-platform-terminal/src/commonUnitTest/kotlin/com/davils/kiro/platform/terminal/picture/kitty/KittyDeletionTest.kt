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

import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.fixture.CSI
import com.davils.kiro.platform.terminal.fixture.asked
import com.davils.kiro.platform.terminal.fixture.kitty
import com.davils.kiro.platform.terminal.fixture.kittyPixels
import com.davils.kiro.platform.terminal.fixture.pictures
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.terminal
import com.davils.kiro.platform.terminal.fixture.where
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val ONE: String = "0..0 0..0"

private const val TWO: String = "1..1 0..0"

private const val THREE: String = "2..2 0..0"

private const val FOUND: String = "^_Gi=1;OK^\\"

private const val LOST: String = "^_Gi=1;ENOENT:not found^\\"

private val ALL: List<String> = listOf(TWO, THREE, ONE)

private val ASK: String = kitty("a=p,i=1")

private fun three(): Terminal = said(
    "${kittyPixels(keys = "a=T,i=1,p=1,z=5", width = 10, height = 20)}${kitty("a=p,i=1,p=2")}" +
        kittyPixels(keys = "a=T,i=2,I=8", width = 10, height = 20),
)

private fun said(text: String): Terminal {
    val terminal = terminal().say(text)
    val _ = terminal.takeReplies()
    return terminal
}

private fun after(command: String): Terminal = three().say(command)

private fun left(command: String): List<String> = after(kitty("a=d,$command")).where()

private fun askedAfter(command: String): String = after(kitty("a=d,$command")).asked(ASK)

class KittyDeletionTest : FunSpec({
    test("everything on the screen") {
        three().where() shouldContainExactly ALL
        left("d=a").shouldBeEmpty()
    }

    test("by identifier, number and range") {
        left("d=i,i=1") shouldContainExactly listOf(THREE)
        left("d=i,i=1,p=2") shouldContainExactly listOf(THREE, ONE)
        left("d=n,I=8") shouldContainExactly listOf(TWO, ONE)
        left("d=r,x=1,y=1") shouldContainExactly listOf(THREE)
        left("d=i,i=99") shouldContainExactly ALL
    }

    test("by place and depth") {
        left("d=p,x=1,y=1") shouldContainExactly listOf(TWO, THREE)
        left("d=q,x=1,y=1,z=4") shouldContainExactly ALL
        left("d=q,x=1,y=1,z=5") shouldContainExactly listOf(TWO, THREE)
        left("d=x,x=2") shouldContainExactly listOf(THREE, ONE)
        left("d=y,y=1").shouldBeEmpty()
        left("d=z,z=5") shouldContainExactly listOf(TWO, THREE)
        after("${CSI}2G${kitty("a=d,d=c")}").where() shouldContainExactly listOf(THREE, ONE)
    }

    test("a small letter keeps the picture and a large one forgets it") {
        askedAfter("d=i,i=1") shouldBe FOUND
        askedAfter("d=I,i=1") shouldBe LOST
        askedAfter("d=I,i=1,p=1") shouldBe FOUND
        askedAfter("d=A") shouldBe LOST
    }

    test("a new picture takes the place of the one with its identifier") {
        val terminal = three().say(kittyPixels(keys = "a=t,i=1", width = 1, height = 1))
        terminal.where() shouldContainExactly listOf(THREE)
    }

    test("a reset forgets all") {
        val terminal = three().say("\u001Bc")
        terminal.pictures().shouldBeEmpty()
        terminal.asked(ASK) shouldBe LOST
    }
})
