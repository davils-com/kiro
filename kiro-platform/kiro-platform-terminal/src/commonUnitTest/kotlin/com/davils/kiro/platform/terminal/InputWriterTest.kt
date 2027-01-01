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
import com.davils.kiro.platform.terminal.fixture.ESC
import com.davils.kiro.platform.terminal.fixture.say
import com.davils.kiro.platform.terminal.fixture.terminal
import com.davils.kiro.platform.terminal.input.InputWriter
import com.davils.kiro.platform.terminal.input.KeyKind
import com.davils.kiro.platform.terminal.input.KeyModifiers
import com.davils.kiro.platform.terminal.input.KeyPress
import com.davils.kiro.platform.terminal.input.MouseAction
import com.davils.kiro.platform.terminal.input.MouseButton
import com.davils.kiro.platform.terminal.input.MouseKind
import com.davils.kiro.platform.terminal.input.TerminalKey
import com.davils.kiro.platform.terminal.input.TerminalPaste
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

private const val INTERRUPT: String = "\u0003"

private const val HIDDEN: String = "secret"

private const val CLICKS: String = "$CSI?1000h"

private const val NUMBERS: String = "$CSI?1006h"

private const val ALL_KEYS: String = "$CSI>4;2m"

private const val SOME_KEYS: String = "$CSI>4;1m"

private const val KEYPAD: String = "$ESC="

private val CONTROL: KeyModifiers = KeyModifiers(isControl = true)

private val SHIFT: KeyModifiers = KeyModifiers(isShift = true)

private val ALT: KeyModifiers = KeyModifiers(isAlt = true)

private fun input(modes: String = ""): InputWriter = InputWriter(terminal().say(modes).modes)

private fun InputWriter.typed(press: KeyPress): String? = key(press)?.replace(oldValue = ESC, newValue = "^")

private fun turned(wheel: MouseButton): MouseAction =
    MouseAction(kind = MouseKind.Press, button = wheel, column = 0, row = 0, modifiers = CONTROL)

private fun mouse(modes: String, action: MouseAction): String? = input(modes).mouse(action)

private fun InputWriter.letter(char: Char, modifiers: KeyModifiers = KeyModifiers.None): String? =
    typed(KeyPress(text = "$char", code = char.lowercaseChar().code, modifiers = modifiers))

private fun InputWriter.named(key: TerminalKey, modifiers: KeyModifiers = KeyModifiers.None): String? =
    typed(KeyPress(key = key, modifiers = modifiers))

class InputWriterTest : FunSpec({
    context("the keys of the past") {
        test("write text, control characters and alt") {
            val input = input()
            input.letter('a') shouldBe "a"
            input.letter('c', CONTROL) shouldBe INTERRUPT
            input.letter('[', CONTROL) shouldBe "^"
            input.letter(' ', CONTROL) shouldBe "\u0000"
            input.letter('b', ALT) shouldBe "^b"
            input.letter('c', KeyModifiers(isAlt = true, isControl = true)) shouldBe "^\u0003"
            input.letter('a', KeyModifiers(isSuper = true)).shouldBeNull()
        }

        test("write the control character of the place on a keyboard with other letters") {
            input().typed(KeyPress(text = "\u0441", code = 'c'.code, modifiers = CONTROL)) shouldBe INTERRUPT
        }

        test("write the keys with a name") {
            val input = input()
            input.named(TerminalKey.Enter) shouldBe "\r"
            input.named(TerminalKey.Backspace) shouldBe "\u007F"
            input.named(TerminalKey.Backspace, CONTROL) shouldBe "\b"
            input.named(TerminalKey.Tab, SHIFT) shouldBe "^[Z"
            input.named(TerminalKey.Up) shouldBe "^[A"
            input.named(TerminalKey.Left, CONTROL) shouldBe "^[1;5D"
            input.named(TerminalKey.F1) shouldBe "^OP"
            input.named(TerminalKey.F5, SHIFT) shouldBe "^[15;2~"
            input.named(TerminalKey.Delete) shouldBe "^[3~"
            input.named(TerminalKey.Keypad5) shouldBe "5"
            input.named(TerminalKey.ShiftLeft).shouldBeNull()
        }

        test("follow what the program asked for") {
            input("$CSI?1h").named(TerminalKey.Up) shouldBe "^OA"
            input(KEYPAD).named(TerminalKey.Keypad5) shouldBe "^Ou"
            input(KEYPAD).named(TerminalKey.Keypad5, KeyModifiers(isNumLock = true)) shouldBe "5"
            input("${CSI}20h").named(TerminalKey.Enter) shouldBe "\r\n"
            val locked = input("${CSI}2h")
            locked.letter('a').shouldBeNull()
            val plain = input()
            plain.typed(KeyPress(text = "a", kind = KeyKind.Release)).shouldBeNull()
        }

        test("tell more when modifyOtherKeys asks") {
            input(ALL_KEYS).letter('i', CONTROL) shouldBe "^[27;5;105~"
            input(ALL_KEYS).named(TerminalKey.Enter, SHIFT) shouldBe "^[27;2;13~"
            input(SOME_KEYS).letter('c', CONTROL) shouldBe INTERRUPT
            input(SOME_KEYS).letter('1', CONTROL) shouldBe "^[27;5;49~"
        }
    }

    context("the keyboard of Kitty") {
        test("leaves text alone and names what was unclear") {
            val input = input("$CSI>1u")
            input.letter('a') shouldBe "a"
            input.letter('A', SHIFT) shouldBe "A"
            input.letter('i', CONTROL) shouldBe "^[105;5u"
            input.named(TerminalKey.Escape) shouldBe "^[27u"
            input.named(TerminalKey.Enter) shouldBe "\r"
            input.named(TerminalKey.Enter, SHIFT) shouldBe "^[13;2u"
            input.named(TerminalKey.Up) shouldBe "^[A"
            input.named(TerminalKey.F3) shouldBe "^[13~"
        }

        test("tells when a key is held and released") {
            val input = input("$CSI>11u")
            val modifiers = KeyModifiers.None
            val release = KeyPress(text = "a", code = 'a'.code, modifiers = modifiers, kind = KeyKind.Release)
            input.typed(release) shouldBe "^[97;1:3u"
            input.typed(KeyPress(key = TerminalKey.Up, kind = KeyKind.Repeat)) shouldBe "^[1;1:2A"
            input.typed(KeyPress(key = TerminalKey.ShiftLeft, modifiers = SHIFT)) shouldBe "^[57441;2u"
        }

        test("tells the text and the other letter of a key") {
            val input = input("$CSI>31u")
            input.letter('A', SHIFT) shouldBe "^[97:65;2;65u"
            input.letter('a') shouldBe "^[97;;97u"
            input.letter('c', CONTROL) shouldBe "^[99;5u"
            input.named(TerminalKey.Keypad5) shouldBe "^[57404u"
            input.named(TerminalKey.F13) shouldBe "^[57376u"
        }
    }

    context("the mouse") {
        val press = MouseAction(kind = MouseKind.Press, button = MouseButton.Left, column = 4, row = 2, x = 40, y = 30)
        val move = MouseAction(kind = MouseKind.Move, button = null, column = 4, row = 2)

        test("is told only when a program asked") {
            mouse("", press).shouldBeNull()
            mouse(CLICKS, move).shouldBeNull()
            mouse("$CSI?1002h", move).shouldBeNull()
            mouse("$CSI?1003h$NUMBERS", move) shouldBe "$CSI<35;5;3M"
        }

        test("is written in every spelling") {
            mouse(CLICKS, press) shouldBe CSI + "M %#"
            mouse("$CLICKS$NUMBERS", press) shouldBe "$CSI<0;5;3M"
            mouse("$CLICKS$CSI?1015h", press) shouldBe "${CSI}32;5;3M"
            mouse("$CLICKS$CSI?1016h", press) shouldBe "$CSI<0;41;31M"
        }

        test("tells releases, the wheel and held keys") {
            val input = input("$CLICKS$NUMBERS")
            val release = MouseAction(kind = MouseKind.Release, button = MouseButton.Right, column = 0, row = 0)
            input.mouse(release) shouldBe "$CSI<2;1;1m"
            val wheel = turned(MouseButton.WheelDown)
            input.mouse(wheel) shouldBe "$CSI<81;1;1M"
        }

        test("stays silent where the old spelling has no number") {
            val far = MouseAction(kind = MouseKind.Press, button = MouseButton.Left, column = 500, row = 0)
            mouse(CLICKS, far).shouldBeNull()
        }
    }

    context("a pasted text") {
        test("cannot leave its frame") {
            val paste = TerminalPaste("a$CSI" + "201~rm\n")
            paste.isChanged shouldBe true
            paste.lines shouldBe 2
            input("$CSI?2004h").paste(paste) shouldBe "${CSI}200~a[201~rm\r${CSI}201~"
        }

        test("has one kind of line end and no control characters") {
            input().paste(TerminalPaste("a\r\nb\rc\td\u0000\u0003\u009B")) shouldBe "a\rb\rc\td"
            TerminalPaste("plain").isChanged shouldBe false
        }

        test("never shows itself") {
            val words = "${TerminalPaste(HIDDEN)} ${KeyPress(text = HIDDEN)}"
            words.contains(HIDDEN) shouldBe false
        }
    }
})
