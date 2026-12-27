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

@file:OptIn(ExperimentalTestApi::class)

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.type
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyPress
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.platform.web.page.WebDialog
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kiro.platform.web.page.WebPageState
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.web.fixture.ShownPage
import com.davils.kiro.ui.web.fixture.TAG
import com.davils.kiro.ui.web.fixture.Themed
import com.davils.kiro.ui.web.fixture.composed
import io.kotest.core.spec.style.FunSpec
import io.kotest.extensions.system.withSystemProperty
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import java.awt.Container
import java.awt.event.InputEvent
import java.awt.event.KeyEvent as AwtKeyEvent

private const val BLENDING: String = "compose.interop.blending"
private const val KEYS: Int = 6
private const val DETACH: String = "detach"
private const val KEYBOARD_IN: String = "focus true"
private const val KEYBOARD_OUT: String = "focus false"
private const val EDITING: String = "edit"
private const val TITLE: String = "Save?"
private const val COMMAND: Int = InputEvent.META_DOWN_MASK
private const val SHIFTED: Int = COMMAND or InputEvent.SHIFT_DOWN_MASK

private fun showing(shown: ShownPage, content: @Composable () -> Unit, test: ComposeUiTest.() -> Unit) {
    withSystemProperty(key = BLENDING, value = "true") {
        runComposeUiTest {
            setContent { Themed { content() } }
            waitForIdle()
            test()
        }
    }
    shown.view.calls.last() shouldBe DETACH
}

private fun ComposeUiTest.type(code: Int, modifiers: Int = 0) {
    listOf(AwtKeyEvent.KEY_PRESSED, AwtKeyEvent.KEY_RELEASED).forEach { id ->
        val event = AwtKeyEvent(Container(), id, 0L, modifiers, code, AwtKeyEvent.CHAR_UNDEFINED)
        val _ = onNode(isFocused()).performKeyPress(composed(event))
    }
    waitForIdle()
}

private fun ComposeUiTest.enter(shown: ShownPage) {
    shown.view.focus.value = true
    waitForIdle()
    shown.keyboard shouldBe KEYBOARD_IN
}

class NativeSurfaceTest : FunSpec({
    test("a question of the page takes the keyboard from the page and gives it back") {
        val question = WebDialog(kind = WebDialogKind.Input, origin = null, text = "Name?", suggestion = "") {}

        listOf(true, false).forEach { isLayered ->
            val shown = ShownPage(isLayered)
            showing(shown = shown, content = { shown.Application() }) {
                enter(shown)
                shown.page.state.value = WebPageState(dialog = question)
                waitForIdle()
                shown.keyboard shouldBe KEYBOARD_OUT
                shown.page.state.value = WebPageState()
                waitForIdle()
                shown.keyboard shouldBe KEYBOARD_IN
            }
        }
    }

    test("a dialog and a menu take the keyboard from the page and give it back, and only a page on top steps back") {
        val layers = listOf<@Composable (Boolean) -> Unit>(
            { isOpen -> Dialog(open = isOpen, onOpenChange = {}) { Text(TITLE) } },
            { isOpen ->
                DropdownMenu(expanded = isOpen, onExpandedChange = {}, trigger = {}) {
                    item(label = TITLE, onClick = {})
                }
            },
        )
        layers.forEach { layer ->
            listOf(true, false).forEach { isLayered ->
                val shown = ShownPage(isLayered)
                var isOpen by mutableStateOf(false)
                val content = @Composable {
                    shown.Application()
                    layer(isOpen)
                }
                showing(shown = shown, content = content) {
                    enter(shown)
                    val size = shown.size
                    isOpen = true
                    waitForIdle()
                    shown.keyboard shouldBe KEYBOARD_OUT
                    shown.size shouldBe (size.takeIf { isLayered } ?: 0.0)
                    isOpen = false
                    waitForIdle()
                    shown.keyboard shouldBe KEYBOARD_IN
                    shown.size shouldBe size
                }
            }
        }
    }

    test("a page in a dialog has the keyboard") {
        val shown = ShownPage()

        showing(shown = shown, content = { Dialog(open = true, onOpenChange = {}) { shown.Application() } }) {
            enter(shown)
        }
    }

    test("a covered page has no keyboard and gets it back when nothing lies over it") {
        listOf(true, false).forEach { isLayered ->
            val shown = ShownPage(isLayered)
            showing(shown = shown, content = { shown.Application() }) {
                enter(shown)
                shown.isCovered = true
                waitForIdle()
                shown.keyboard shouldBe KEYBOARD_OUT
                shown.isCovered = false
                waitForIdle()
                shown.keyboard shouldBe KEYBOARD_IN
            }
        }
    }

    test("a covered page cannot take the keyboard, and it does not come back once it went elsewhere") {
        val shown = ShownPage()

        showing(shown = shown, content = { shown.Application() }) {
            shown.isCovered = true
            waitForIdle()
            shown.view.focus.value = true
            waitForIdle()
            shown.view.calls shouldNotContain KEYBOARD_IN
            shown.keyboard shouldBe KEYBOARD_OUT
            onNodeWithText(ShownPage.BEFORE).requestFocus()
            shown.isCovered = false
            waitForIdle()
            shown.keyboard shouldBe KEYBOARD_OUT
        }
    }

    test("a page that has the keyboard keeps its keys, and only what comes first sees them before") {
        val shown = ShownPage()

        showing(shown = shown, content = { shown.Application() }) {
            enter(shown)
            type(code = AwtKeyEvent.VK_Z, modifiers = COMMAND)
            type(code = AwtKeyEvent.VK_BACK_SPACE, modifiers = COMMAND)
            type(AwtKeyEvent.VK_F12)
            shown.seen.size shouldBe KEYS
            shown.left.shouldBeEmpty()
            onNodeWithText(ShownPage.BEFORE).requestFocus()
            waitForIdle()
            type(code = AwtKeyEvent.VK_BACK_SPACE, modifiers = COMMAND)
            shown.left.size shouldBe 2
        }
    }

    test("the keys for editing work once in the page that has the keyboard") {
        val shown = ShownPage()

        showing(shown = shown, content = { shown.Application() }) {
            enter(shown)
            val keys = listOf(AwtKeyEvent.VK_C, AwtKeyEvent.VK_X, AwtKeyEvent.VK_V, AwtKeyEvent.VK_A, AwtKeyEvent.VK_Z)
            keys.forEach { code -> type(code = code, modifiers = COMMAND) }
            type(code = AwtKeyEvent.VK_Z, modifiers = SHIFTED)
            val expected = listOf("Copy", "Cut", "Paste", "SelectAll", "Undo", "Redo").map { name -> "$EDITING $name" }
            shown.edits shouldContainExactly expected
            type(AwtKeyEvent.VK_C)
            type(code = AwtKeyEvent.VK_C, modifiers = SHIFTED)
            type(code = AwtKeyEvent.VK_C, modifiers = COMMAND or InputEvent.ALT_DOWN_MASK)
            shown.edits shouldContainExactly expected
        }
    }

    test("the keys for editing stay in the application while it has the keyboard") {
        val shown = ShownPage()

        showing(shown = shown, content = { shown.Application() }) {
            onNodeWithText(ShownPage.BEFORE).requestFocus()
            type(code = AwtKeyEvent.VK_C, modifiers = COMMAND)
            shown.edits.shouldBeEmpty()
            shown.left.count { event -> event.type == KeyEventType.KeyDown } shouldBe 1
        }
    }

    test("every press says when it happened") {
        val shown = ShownPage()

        showing(shown = shown, content = { shown.Application() }) {
            onNodeWithTag(TAG).performMouseInput {
                moveTo(center)
                press()
                release()
                advanceEventTime()
                press()
                release()
            }
            waitForIdle()
            val [first, second] = shown.view.presses
            (second - first).toDouble() shouldBeGreaterThan 0.0
        }
    }

    test("a page that moves to another place stays in its window, there and back") {
        val shown = ShownPage()

        showing(
            shown = shown,
            content = {
                LaunchedEffect(shown.state) { shown.state.keep() }
                Crossfade(shown.isLarge) { isLarge ->
                    shown.Page(ShownPage.LARGE.takeIf { isLarge } ?: ShownPage.SMALL)
                }
            },
        ) {
            val small = shown.size
            listOf(true, false).forEach { isLarge ->
                shown.isLarge = isLarge
                waitForIdle()
                shown.view.calls shouldNotContain DETACH
                (shown.size > small) shouldBe isLarge
            }
        }
    }

    test("the place that stays gets the page back when a later one goes") {
        val shown = ShownPage()

        showing(
            shown = shown,
            content = {
                LaunchedEffect(shown.state) { shown.state.keep() }
                Column {
                    if (!shown.isGone) shown.Page()
                    if (!shown.isAlone) shown.Page(ShownPage.LARGE)
                }
            },
        ) {
            val small = shown.size
            shown.isAlone = false
            waitForIdle()
            shown.size shouldBeGreaterThan small
            shown.isAlone = true
            waitForIdle()
            shown.size shouldBe small
            shown.view.calls shouldNotContain DETACH
            shown.isGone = true
            waitForIdle()
            shown.view.calls shouldContain DETACH
        }
    }
})
