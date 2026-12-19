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

package com.davils.kiro.application.addon.shortcut.key.internal

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.awt.event.InputEvent
import java.awt.event.KeyEvent.KEY_PRESSED
import java.awt.event.KeyEvent.VK_LEFT
import java.awt.event.KeyEvent.VK_Q
import javax.swing.JPanel
import java.awt.event.KeyEvent as AwtKeyEvent

private val control: Set<KeyModifier> = setOf(KeyModifier.Control, KeyModifier.Alt)

@OptIn(InternalComposeUiApi::class)
private fun pressed(code: Int, modifiers: Int): KeyEvent {
    val native = AwtKeyEvent(JPanel(), KEY_PRESSED, 0L, modifiers, code, AwtKeyEvent.CHAR_UNDEFINED)
    return KeyEvent(
        key = Key(code),
        type = KeyEventType.KeyDown,
        isCtrlPressed = native.isControlDown,
        isAltPressed = native.isAltDown,
        nativeEvent = native,
    )
}

class StrokesTest : FunSpec({
    val controlAlt = InputEvent.CTRL_DOWN_MASK or InputEvent.ALT_DOWN_MASK
    val alternate = controlAlt or InputEvent.ALT_GRAPH_DOWN_MASK

    test("AltGr types its sign and is no shortcut, although Windows tells Control and Alt with it") {
        strokeOf(pressed(code = VK_Q, modifiers = alternate)) shouldBe null
        strokeOf(pressed(code = VK_Q, modifiers = controlAlt)) shouldBe Stroke(key = "Q", modifiers = control)
    }

    test("AltGr with a key that types nothing stays a shortcut") {
        strokeOf(pressed(code = VK_LEFT, modifiers = alternate)) shouldBe Stroke(key = "Left", modifiers = control)
    }

    test("a letter or a sign of any case has the name of its key") {
        listOf('z' to "Z", 'Z' to "Z", '7' to "7", '/' to "Slash", '[' to "LeftBracket", 'ß' to null, 'я' to null)
            .forEach { [character, name] -> KeyNames.nameOf(character) shouldBe name }
    }

    test("the keys of the number pad are those of the row") {
        KeyNames.nameOf(Key.NumPad7) shouldBe "7"
        KeyNames.nameOf(Key.NumPadEnter) shouldBe "Enter"
        KeyNames.nameOf(Key.Unknown) shouldBe null
        "${Stroke(key = "Q", modifiers = control)}" shouldBe "Stroke(Q, modifiers=[Control, Alt])"
    }
})
