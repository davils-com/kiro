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

package com.davils.kiro.ui.code.terminal

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ESCAPE: String = "\u001B["

private fun shown(line: String): String = ansiSpansOf(line).joinToString(separator = "|") { span ->
    val format = span.format
    val flags = listOf(format.isBold, format.isDim, format.isItalic, format.isUnderlined)
        .joinToString(separator = "") { flag -> "1".takeIf { flag } ?: "0" }
    "${span.text}:${format.foreground ?: "-"}:${format.background ?: "-"}:$flags"
}

class AnsiParserTest : FunSpec({
    test("shows no window titles, links and character sets") {
        val bell = '\u0007'
        val start = '\u001B'

        shown("$start]0;title${bell}text") shouldBe "text:-:-:0000"
        shown("$start]8;;https://kiro.dev$start${'\\'}link") shouldBe "link:-:-:0000"
        shown("$start(B${ESCAPE}31mred${start}7") shouldBe "red:1:-:0000"
        shown("open$start]0;title") shouldBe "open:-:-:0000"
        shown("cut$start]0;title${ESCAPE}31mred") shouldBe "cut:-:-:0000|red:1:-:0000"
    }

    test("keeps a line without escape codes as it is") {
        shown("BUILD SUCCESSFUL") shouldBe "BUILD SUCCESSFUL:-:-:0000"
    }

    test("reads the colors of text and behind it, normal and bright") {
        shown("${ESCAPE}31mred${ESCAPE}91mbright${ESCAPE}42mgreen${ESCAPE}102mlight") shouldBe
            "red:1:-:0000|bright:9:-:0000|green:9:2:0000|light:9:10:0000"
    }

    test("resets the colors one by one and all at once") {
        val line = "${ESCAPE}33;44mboth${ESCAPE}39mback${ESCAPE}49mplain${ESCAPE}35m${ESCAPE}0mreset${ESCAPE}mempty"

        shown(line) shouldBe
            "both:3:4:0000|back:-:4:0000|plain:-:-:0000|reset:-:-:0000|empty:-:-:0000"
    }

    test("reads and resets the styles") {
        shown("${ESCAPE}1;2;3;4mall${ESCAPE}22mlight${ESCAPE}23mupright${ESCAPE}24mplain") shouldBe
            "all:-:-:1111|light:-:-:0011|upright:-:-:0001|plain:-:-:0000"
    }

    test("takes the sixteen indexed colors and skips the others") {
        val line = "${ESCAPE}38;5;12mblue${ESCAPE}48;5;1mred${ESCAPE}0;38;5;200mwide${ESCAPE}38;2;10;20;30;1mdirect"

        shown(line) shouldBe
            "blue:12:-:0000|red:12:1:0000|wide:-:-:0000|direct:-:-:1000"
        shown("${ESCAPE}38mbare${ESCAPE}38;9;1modd") shouldBe "bare:-:-:0000|odd:-:-:1000"
    }

    test("drops other sequences and lone escapes") {
        shown("${ESCAPE}2Kcleared\u001Bxlone") shouldBe "clearedxlone:-:-:0000"
        shown("${ESCAPE}31") shouldBe "[31:-:-:0000"
        shown("${ESCAPE}31${ESCAPE}32mgreen") shouldBe "[31:-:-:0000|green:2:-:0000"
        shown("$ESCAPE?25lhidden") shouldBe "hidden:-:-:0000"
        shown("${ESCAPE}3é1m") shouldBe "[3é1m:-:-:0000"
        plainTextOf("${ESCAPE}32m✓${ESCAPE}0m done") shouldBe "✓ done"
    }
})
