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

package com.davils.kiro.application.addon.navigation.input.internal

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.input.pointer.PointerButton
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.awt.event.MouseEvent
import javax.swing.JPanel

private const val BACK: Int = 6
private const val FORWARD: Int = 7

private fun mouse(id: Int, button: Int): MouseEvent = MouseEvent(JPanel(), id, 0L, 0, 0, 0, 1, false, button)

@OptIn(ExperimentalComposeUiApi::class)
class SideButtonsTest : FunSpec({
    context("the side buttons of a mouse under X11") {
        test("are back and forward when they are pressed") {
            x11ButtonOf(mouse(id = MouseEvent.MOUSE_PRESSED, button = BACK)) shouldBe PointerButton.Back
            x11ButtonOf(mouse(id = MouseEvent.MOUSE_PRESSED, button = FORWARD)) shouldBe PointerButton.Forward
        }

        test("do nothing when they are released") {
            x11ButtonOf(mouse(id = MouseEvent.MOUSE_RELEASED, button = BACK)) shouldBe null
        }

        test("are not the other buttons") {
            x11ButtonOf(mouse(id = MouseEvent.MOUSE_PRESSED, button = MouseEvent.BUTTON1)) shouldBe null
        }
    }
})
