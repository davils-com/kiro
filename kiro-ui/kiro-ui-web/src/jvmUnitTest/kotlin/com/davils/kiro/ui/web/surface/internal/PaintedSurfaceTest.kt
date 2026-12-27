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

@file:OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class)

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.PlatformTextInputInterceptor
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performKeyPress
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.davils.kiro.platform.web.page.WebDialog
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.page.WebPageState
import com.davils.kiro.platform.web.view.ViewBounds
import com.davils.kiro.platform.web.view.ViewMenu
import com.davils.kiro.platform.web.view.ViewModifier
import com.davils.kiro.platform.web.view.ViewOption
import com.davils.kiro.platform.web.view.ViewPointer
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.web.fixture.FakeEngine
import com.davils.kiro.ui.web.fixture.FakePage
import com.davils.kiro.ui.web.fixture.FakePaintedView
import com.davils.kiro.ui.web.fixture.TAG
import com.davils.kiro.ui.web.fixture.Themed
import com.davils.kiro.ui.web.fixture.composed
import com.davils.kiro.ui.web.view.WebView
import com.davils.kiro.ui.web.view.WebViewState
import com.davils.kiro.ui.web.view.rememberWebViewState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.awt.Container
import java.awt.event.InputEvent
import java.awt.event.KeyEvent as AwtKeyEvent

private const val BEFORE: String = "Before"
private const val FOCUS: String = "focus"
private const val SHOW: String = "show"
private const val SHOWN: String = "show true"
private const val HIDDEN: String = "show false"
private const val CARET: Double = 16.0
private const val INSIDE: Int = 40
private const val KEYBOARD_IN: String = "focus true"
private const val KEYBOARD_OUT: String = "focus false"

private val choice = ViewMenu(
    bounds = ViewBounds(left = 10.0, top = 10.0, width = 80.0, height = 20.0),
    options = listOf(
        ViewOption(label = "Fruit", isEnabled = false, isTitle = true),
        ViewOption(label = "Apple", isSelected = true),
        ViewOption(label = "Pear"),
    ),
)

@Composable
private fun Shown(page: FakePage) {
    Themed {
        Column {
            Button(onClick = {}) { Text(BEFORE) }
            Box(Modifier.testTag(TAG)) {
                WebView(state = rememberWebViewState(engine = FakeEngine(page)), modifier = Modifier.size(200.dp))
            }
            Button(onClick = {}) { Text("After") }
        }
    }
}

private fun showing(view: FakePaintedView, page: FakePage = FakePage(view), test: suspend ComposeUiTest.() -> Unit) {
    runComposeUiTest {
        setContent { Shown(page) }
        waitForIdle()
        test()
    }
}

private fun focusOf(view: FakePaintedView): String = view.input.calls.last { call -> call.startsWith(FOCUS) }

private fun ComposeUiTest.press(code: Int, modifiers: Int = 0) {
    listOf(AwtKeyEvent.KEY_PRESSED, AwtKeyEvent.KEY_RELEASED).forEach { id ->
        val event = AwtKeyEvent(Container(), id, 0L, modifiers, code, AwtKeyEvent.CHAR_UNDEFINED)
        val _ = onNode(isFocused()).performKeyPress(composed(event))
    }
    waitForIdle()
}

private fun ComposeUiTest.enter() {
    onNodeWithTag(TAG).performMouseInput {
        moveTo(center)
        press()
        release()
    }
    waitForIdle()
}

class PaintedSurfaceTest : FunSpec({
    test("shows the pictures of the page and stops them with the view") {
        val view = FakePaintedView()

        showing(view) {
            view.calls shouldContain "resize 196 196 1.0"
            listOf(Color.Red, Color.Blue).forEach { color ->
                view.paint(color.toArgb())
                waitForIdle()
                val image = onNodeWithTag(TAG).captureToImage()
                image.toPixelMap()[INSIDE, INSIDE] shouldBe color
            }
        }

        view.calls.first { call -> call.startsWith(SHOW) } shouldBe SHOWN
        view.calls.last() shouldBe HIDDEN
    }

    test("a page that failed is not shown and does not paint") {
        val view = FakePaintedView()
        val page = FakePage(view)

        showing(view = view, page = page) {
            page.state.value = WebPageState(failure = WebFailure(WebFailureReason.Crashed))
            waitForIdle()
            view.calls.last() shouldBe HIDDEN
        }
    }

    test("nothing of a page that failed is left to see, and nothing comes back before it paints again") {
        val view = FakePaintedView()
        val page = FakePage(view)
        val isRed: ComposeUiTest.() -> Boolean = {
            val picture = onNodeWithTag(TAG).captureToImage()
            picture.toPixelMap()[INSIDE, INSIDE] == Color.Red
        }

        showing(view = view, page = page) {
            view.paint(Color.Red.toArgb())
            waitForIdle()
            isRed() shouldBe true
            page.state.value = WebPageState(failure = WebFailure(WebFailureReason.Crashed))
            waitForIdle()
            isRed() shouldBe false
            view.clear()
            page.state.value = WebPageState()
            waitForIdle()
            isRed() shouldBe false
            view.paint(Color.Red.toArgb())
            waitForIdle()
            isRed() shouldBe true
        }
    }

    test("the pointer reaches the page with its buttons, its wheel and what is held") {
        val view = FakePaintedView()

        showing(view) {
            onNodeWithTag(TAG).performMouseInput {
                moveTo(Offset(x = 42f, y = 22f))
                press()
                release()
                scroll(2f)
                exit()
            }
            waitForIdle()
        }

        view.input.calls shouldContain "Enter 0"
        view.input.calls shouldContain "Press 1"
        view.input.calls shouldContain "Release 1"
        view.input.calls shouldContain "scroll 0.0 2.0"
        view.input.calls shouldContain "Leave 0"
        val start = view.input.points.first()
        Offset(x = start.left.toFloat(), y = start.top.toFloat()) shouldBe Offset(x = 40f, y = 20f)
    }

    test("a held key goes along with the pointer") {
        val view = FakePaintedView()

        showing(view) {
            enter()
            onNodeWithTag(TAG).performKeyInput { keyDown(Key.ShiftLeft) }
            onNodeWithTag(TAG).performMouseInput { moveBy(Offset(x = 5f, y = 5f)) }
            waitForIdle()
        }

        val last = view.input.points.last()
        last.modifiers shouldBe setOf(ViewModifier.Shift)
    }

    test("a click brings the keyboard, and the page gives it back") {
        val view = FakePaintedView()

        showing(view) {
            view.input.calls shouldNotContain KEYBOARD_IN
            enter()
            focusOf(view) shouldBe KEYBOARD_IN
            view.exits.emit(true)
            waitForIdle()
            focusOf(view) shouldBe KEYBOARD_OUT
            onNode(isFocused()).assertExists()
            enter()
            view.exits.emit(false)
            waitForIdle()
            focusOf(view) shouldBe KEYBOARD_OUT
        }
    }

    test("keys go to the page, and Control and Tab always lead out of it") {
        val view = FakePaintedView()

        showing(view) {
            enter()
            press(AwtKeyEvent.VK_A)
            press(AwtKeyEvent.VK_TAB)
            view.input.calls shouldContain "type A"
            view.input.calls.last() shouldBe "type ${AwtKeyEvent.getKeyText(AwtKeyEvent.VK_TAB)}"
            press(code = AwtKeyEvent.VK_TAB, modifiers = InputEvent.CTRL_DOWN_MASK)
            focusOf(view) shouldBe KEYBOARD_OUT
            enter()
            press(code = AwtKeyEvent.VK_TAB, modifiers = InputEvent.CTRL_DOWN_MASK or InputEvent.SHIFT_DOWN_MASK)
            focusOf(view) shouldBe KEYBOARD_OUT
        }
    }

    test("a covered page and one that asks something get no keys") {
        val view = FakePaintedView()
        val page = FakePage(view)
        val question = WebDialog(kind = WebDialogKind.Input, origin = null, text = "Name?", suggestion = "") {}
        showing(view = view, page = page) {
            enter()
            page.state.value = WebPageState(dialog = question)
            waitForIdle()
            focusOf(view) shouldBe KEYBOARD_OUT
            page.state.value = WebPageState()
            waitForIdle()
            focusOf(view) shouldBe KEYBOARD_IN
        }
    }

    test("a page that moves to another place is shown there, and every picture is read once in each") {
        val view = FakePaintedView()
        val state = WebViewState(FakeEngine(FakePage(view)))
        var isLarge by mutableStateOf(false)
        runComposeUiTest {
            setContent {
                Themed {
                    LaunchedEffect(state) { state.keep() }
                    Crossfade(isLarge) { isWide ->
                        WebView(state = state, modifier = Modifier.size(200.dp.takeIf { isWide } ?: 100.dp))
                    }
                }
            }
            waitForIdle()
            listOf(true, false).forEach { isWide ->
                isLarge = isWide
                waitForIdle()
                view.calls.last { call -> call.startsWith(SHOW) } shouldBe SHOWN
                view.calls.clear()
                view.paint(Color.Red.toArgb())
                waitForIdle()
                view.calls shouldBe listOf("read")
                view.calls += SHOWN
            }
        }
        view.calls.last() shouldBe HIDDEN
    }

    test("two places that show one page read every picture once") {
        val view = FakePaintedView()
        val state = WebViewState(FakeEngine(FakePage(view)))
        runComposeUiTest {
            setContent {
                Themed {
                    LaunchedEffect(state) { state.keep() }
                    Column { repeat(2) { WebView(state = state, modifier = Modifier.size(50.dp)) } }
                }
            }
            waitForIdle()
            view.calls.clear()
            view.paint(Color.Red.toArgb())
            waitForIdle()
            view.calls shouldBe listOf("read")
        }
    }

    test("the pointer looks as the page wants it") {
        val view = FakePaintedView()

        showing(view) {
            ViewPointer.entries.forEach { pointer ->
                view.pointer.value = pointer
                waitForIdle()
            }
            onNodeWithTag(TAG).assertExists()
        }
    }

    test("a choice of the page opens as a menu and keeps the keyboard in the page") {
        val view = FakePaintedView()

        showing(view) {
            enter()
            view.menu.value = choice
            waitForIdle()
            onNodeWithText("Fruit").assertExists()
            focusOf(view) shouldBe KEYBOARD_IN
            onNodeWithText("Pear").performClick()
            waitForIdle()
            view.calls shouldContain "choose 2"
            focusOf(view) shouldBe KEYBOARD_IN
            view.menu.value = choice
            waitForIdle()
            onNodeWithText("Apple").performKeyInput {
                keyDown(Key.Escape)
                keyUp(Key.Escape)
            }
            waitForIdle()
            view.calls shouldContain "choose nothing"
        }
    }

    test("an input method follows the caret of the page and writes into it") {
        val view = FakePaintedView()
        val requests = mutableListOf<PlatformTextInputMethodRequest>()
        val keeper = PlatformTextInputInterceptor { request, next ->
            requests += request
            next.startInputMethod(request)
        }

        runComposeUiTest {
            setContent { InterceptPlatformTextInput(keeper) { Shown(FakePage(view)) } }
            waitForIdle()
            enter()
            requests.size shouldBe 0
            view.writing.value = ViewBounds(left = 10.0, top = 20.0, width = 1.0, height = CARET)
            waitForIdle()
            val request = requests.single()
            val caret = request.focusedRectInRoot().shouldNotBeNull()
            caret.height shouldBe CARET.toFloat()
            runOnIdle { request.editText { setComposingText("ni", 1) } }
            request.state.composition shouldBe TextRange(start = 0, end = 2)
            runOnIdle { request.editText { commitText("你", 1) } }
            onNodeWithText(BEFORE).requestFocus()
            waitForIdle()
            view.writing.value = null
            waitForIdle()
            request.focusedRectInRoot() shouldBe null
        }

        view.input.calls.filter { call -> call.startsWith("compose") || call.startsWith("write") } shouldBe
            listOf("compose ni 2", "write 你")
    }
})
