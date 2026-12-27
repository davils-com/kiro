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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.web.drive.internal.remote.RemoteCommand
import com.davils.kiro.platform.web.fixture.Stroke
import com.davils.kiro.platform.web.fixture.command
import com.davils.kiro.platform.web.view.ViewGesture
import com.davils.kiro.platform.web.view.ViewModifier
import com.davils.kiro.platform.web.view.ViewPoint
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import java.awt.Container
import java.awt.event.InputEvent
import java.awt.event.KeyEvent

private const val FAR: Double = 1e300
private const val FARTHEST: Double = 1_000_000.0

private const val AT_KEYS: Int =
    InputEvent.CTRL_DOWN_MASK or InputEvent.ALT_DOWN_MASK or InputEvent.ALT_GRAPH_DOWN_MASK

private val somewhere = Container()

private fun pressed(code: Int, modifiers: Int = 0, place: Int = KeyEvent.KEY_LOCATION_STANDARD): KeyEvent =
    KeyEvent(somewhere, KeyEvent.KEY_PRESSED, 0L, modifiers, code, KeyEvent.CHAR_UNDEFINED, place)

private fun typed(letter: Char, modifiers: Int = 0): KeyEvent =
    KeyEvent(somewhere, KeyEvent.KEY_TYPED, 0L, modifiers, KeyEvent.VK_UNDEFINED, letter)

private fun released(code: Int = KeyEvent.VK_A, modifiers: Int = 0): KeyEvent =
    KeyEvent(somewhere, KeyEvent.KEY_RELEASED, 0L, modifiers, code, KeyEvent.CHAR_UNDEFINED)

private fun key(isDown: Boolean, symbol: Int, modifiers: Int = 0): String = command(RemoteCommand.Type) {
    val _ = flag(isDown).number(symbol)
    val _ = number(modifiers)
}

private fun sentBy(action: GtkInput.() -> Unit): List<String> {
    val sent = mutableListOf<String>()
    val input = GtkInput { message -> sent += message.sealed().toHexString() }
    input.action()
    return sent
}

class GtkInputTest : FunSpec({
    test("a letter goes down with what it writes and up with the same") {
        val sent = sentBy {
            type(pressed(KeyEvent.VK_A)) shouldBe true
            type(typed('ä')) shouldBe true
            type(released()) shouldBe true
            type(released()) shouldBe true
        }

        sent shouldBe listOf(key(isDown = true, symbol = 0xE4), key(isDown = false, symbol = 0xE4))
    }

    test("letters beyond Latin have a symbol of their own") {
        sentBy { val _ = type(typed('€')) } shouldBe listOf(key(isDown = true, symbol = 0x0100_20AC))
    }

    test("a letter of two halves is written as a text") {
        val sent = sentBy {
            val _ = type(typed('\uD83D'))
            val _ = type(typed('\uDE00'))
            val _ = type(typed('\uDE00'))
        }

        sent shouldBe listOf(command(RemoteCommand.Write) { val _ = text("\uD83D\uDE00") })
    }

    test("keys without a letter have a name") {
        val shift = InputEvent.SHIFT_DOWN_MASK
        val sent = sentBy {
            val _ = type(pressed(KeyEvent.VK_TAB))
            val _ = type(pressed(code = KeyEvent.VK_TAB, modifiers = shift))
            val _ = type(pressed(code = KeyEvent.VK_ENTER, place = KeyEvent.KEY_LOCATION_NUMPAD))
            val _ = type(typed('\n'))
        }

        sent shouldBe listOf(
            key(isDown = true, symbol = 0xFF09),
            key(isDown = true, symbol = 0xFE20, modifiers = 1),
            key(isDown = true, symbol = 0xFF8D),
        )
    }

    test("a shortcut goes down with its key") {
        val control = InputEvent.CTRL_DOWN_MASK
        val sent = sentBy {
            val _ = type(pressed(code = KeyEvent.VK_C, modifiers = control))
            val _ = type(pressed(code = KeyEvent.VK_Z, modifiers = control or InputEvent.SHIFT_DOWN_MASK))
            val _ = type(pressed(code = KeyEvent.VK_Q, modifiers = control or InputEvent.ALT_GRAPH_DOWN_MASK))
            val _ = type(pressed(code = KeyEvent.VK_DEAD_ACUTE, modifiers = InputEvent.ALT_DOWN_MASK))
        }

        sent shouldBe listOf(
            key(isDown = true, symbol = 'c'.code, modifiers = 4),
            key(isDown = true, symbol = 'Z'.code, modifiers = 5),
        )
    }

    test("a key that is held with another one goes down once and up once, whatever it would write") {
        val control = InputEvent.CTRL_DOWN_MASK
        val shift = InputEvent.SHIFT_DOWN_MASK
        val strokes = listOf(
            Stroke(code = KeyEvent.VK_1, letter = '1', modifiers = control, symbol = '1', held = 4),
            Stroke(code = KeyEvent.VK_SPACE, letter = ' ', modifiers = control, symbol = ' ', held = 4),
            Stroke(code = KeyEvent.VK_SLASH, letter = '/', modifiers = control, symbol = '/', held = 4),
            Stroke(code = KeyEvent.VK_F, letter = 'f', modifiers = InputEvent.ALT_DOWN_MASK, symbol = 'f', held = 8),
            Stroke(code = KeyEvent.VK_1, letter = '!', modifiers = control or shift, symbol = '1', held = 5),
            Stroke(code = KeyEvent.VK_C, letter = 'с', modifiers = control, symbol = 'c', held = 4),
        )
        strokes.forEach { stroke ->
            val sent = sentBy {
                val _ = type(pressed(code = stroke.code, modifiers = stroke.modifiers))
                val _ = type(typed(letter = stroke.letter, modifiers = stroke.modifiers))
                val _ = type(released(code = stroke.code, modifiers = stroke.modifiers))
            }

            sent shouldBe listOf(true, false).map { isDown ->
                key(isDown = isDown, symbol = stroke.symbol.code, modifiers = stroke.held)
            }
        }
    }

    test("what is written after a shortcut arrives, with or without a key of its own") {
        val sent = sentBy {
            val _ = type(pressed(code = KeyEvent.VK_F5, modifiers = InputEvent.CTRL_DOWN_MASK))
            val _ = type(released(code = KeyEvent.VK_F5))
            val _ = type(typed('a'))
            val _ = type(pressed(code = KeyEvent.VK_Q, modifiers = AT_KEYS))
            val _ = type(typed(letter = '@', modifiers = AT_KEYS))
        }

        sent.drop(2) shouldBe listOf(
            key(isDown = true, symbol = 'a'.code),
            key(isDown = true, symbol = '@'.code, modifiers = 12),
        )
    }

    test("something that is no key is not taken") {
        val other = KeyEvent(somewhere, KeyEvent.KEY_LAST + 1, 0L, 0, 0, 'a')

        sentBy { type(other) shouldBe false }.shouldBeEmpty()
    }

    test("the pointer says where it is and what is held") {
        val at = ViewPoint(left = 1.5, top = 2.0, modifiers = setOf(ViewModifier.Control, ViewModifier.Alt))
        val sent = sentBy {
            point(gesture = ViewGesture.Press, at = at, button = 1)
            scroll(at = at, across = Double.NaN, down = 3.0)
        }

        sent shouldBe listOf(
            command(RemoteCommand.Point) {
                val _ = byte(1).decimal(1.5)
                val _ = decimal(2.0).number(1)
                val _ = number(12)
            },
            command(RemoteCommand.Scroll) {
                val _ = decimal(1.5).decimal(2.0)
                val _ = decimal(0.0).decimal(3.0)
                val _ = number(12)
            },
        )
    }

    test("a place nothing can have stays within what the other side reads") {
        val at = ViewPoint(left = Double.POSITIVE_INFINITY, top = -FAR)
        val sent = sentBy {
            point(gesture = ViewGesture.Move, at = at, button = 0)
            scroll(at = ViewPoint(left = 0.0, top = 0.0), across = FAR, down = Double.NEGATIVE_INFINITY)
        }

        sent shouldBe listOf(
            command(RemoteCommand.Point) {
                val _ = byte(0).decimal(0.0)
                val _ = decimal(-FARTHEST).number(0)
                val _ = number(0)
            },
            command(RemoteCommand.Scroll) {
                val _ = decimal(0.0).decimal(0.0)
                val _ = decimal(FARTHEST).decimal(0.0)
                val _ = number(0)
            },
        )
    }

    test("an input method works on a text, writes it and the keyboard goes") {
        val sent = sentBy {
            compose(text = "ni", cursor = -1)
            write("你")
            focus(false)
        }

        sent shouldBe listOf(
            command(RemoteCommand.Compose) { val _ = text("ni").number(0) },
            command(RemoteCommand.Write) { val _ = text("你") },
            command(RemoteCommand.Focus) { val _ = flag(false) },
        )
    }
})
