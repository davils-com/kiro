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

import com.davils.kiro.platform.terminal.fixture.OSC
import com.davils.kiro.platform.terminal.fixture.ST
import com.davils.kiro.platform.terminal.fixture.place
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.terminal
import com.davils.kiro.platform.terminal.frame.FoundLink
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.frame.TerminalRange
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldNotContain

private const val TARGET: String = "https://a.example"

private const val FAR: Long = 99

private val ADDRESS: Regex = Regex("""https?://\S+""")

private fun linked(text: String): String = "${OSC}8;;$TARGET$ST$text${OSC}8;;$ST"

class TerminalLinkTest : FunSpec({
    context("a link of a program") {
        test("covers all its cells") {
            val terminal = terminal().say("a ${linked("bcd")} e")
            val places = (2..4).map { column -> terminal.place(row = 0, column = column) }
            val found = places.map { place -> terminal.linkAt(place).shouldNotBeNull() }
            found.map(FoundLink::target).toSet() shouldBe setOf(TARGET)
            found.map { link -> terminal.text(link.range) }.toSet() shouldBe setOf("bcd")
        }

        test("is not beside it, and not where there is no cell") {
            val terminal = terminal().say("a ${linked("bcd")} e")
            terminal.linkAt(terminal.place(row = 0, column = 1)).shouldBeNull()
            terminal.linkAt(terminal.place(row = 0, column = 5)).shouldBeNull()
            terminal.linkAt(terminal.place(row = 0, column = 10)).shouldBeNull()
            terminal.linkAt(TerminalPlace(line = FAR, column = 0)).shouldBeNull()
        }
    }

    context("a text that fits a pattern") {
        test("is found at each of its cells, also when it wraps") {
            val terminal = terminal(columns = 10).say("see $TARGET now")
            val first = terminal.matchAt(terminal.place(row = 0, column = 4), ADDRESS).shouldNotBeNull()
            val second = terminal.matchAt(terminal.place(row = 1, column = 3), ADDRESS)
            first shouldBe second
            first.target shouldBe TARGET
            terminal.text(first.range) shouldBe TARGET
            terminal.matchAt(terminal.place(row = 0, column = 1), ADDRESS).shouldBeNull()
        }

        test("can lose what does not belong to it") {
            val terminal = terminal(columns = 40).say("see $TARGET. Now")
            val end = 4 + TARGET.length
            val trim = { text: String -> text.trimEnd('.') }
            val found = terminal.matchAt(terminal.place(row = 0, column = end - 1), ADDRESS, trim)
            found?.target shouldBe TARGET
            terminal.matchAt(terminal.place(row = 0, column = end), ADDRESS, trim).shouldBeNull()
        }
    }

    test("a pattern that takes too long finds nothing") {
        val terminal = terminal(columns = 80).say("a".repeat(40) + "b")
        val slow = Regex("(a|aa)+c")
        terminal.matchAt(terminal.place(row = 0, column = 1), slow).shouldBeNull()
    }

    test("a found link is the same with the same target and cells, and shows neither") {
        val start = TerminalPlace(line = 0, column = 0)
        val range = TerminalRange.of(from = start, to = TerminalPlace(line = 0, column = 2))
        val link = FoundLink(target = TARGET, range = range)
        link shouldBe FoundLink(target = TARGET, range = range)
        link.hashCode() shouldBe FoundLink(target = TARGET, range = range).hashCode()
        link shouldNotBe FoundLink(target = "", range = range)
        link shouldNotBe FoundLink(target = TARGET, range = TerminalRange.of(from = start, to = start))
        "$link" shouldNotContain TARGET
    }
})
