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

package com.davils.kiro.ui.terminal.view

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseButton
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.terminal.fixture.Heard
import com.davils.kiro.ui.terminal.fixture.Themed
import com.davils.kiro.ui.terminal.fixture.differences
import com.davils.kiro.ui.terminal.fixture.reducedMotion
import com.davils.kiro.ui.terminal.input.TerminalPointerKind
import com.davils.kiro.ui.terminal.screen.ScreenCursor
import com.davils.kiro.ui.terminal.screen.ScreenLine
import com.davils.kiro.ui.terminal.screen.ScreenRun
import com.davils.kiro.ui.terminal.screen.TerminalScreen
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.awaitCancellation

private const val LABEL: String = "Terminal"

private const val ABOVE: Float = -50f

private const val QUARTER: Float = 0.25f

private const val SOON: Long = 50

private val CLICKS = listOf(1, 2, 3, 1)

private val TURNS = listOf(3, -1, -1)

private const val NEXT: String = "next"

private const val LONG: Long = 600

private val LINE = ScreenLine(listOf(ScreenRun(column = 0, columns = 5, text = "hello")))

private val SCREEN = TerminalScreen(
    columns = 40,
    lines = List(4) { LINE },
    cursors = listOf(ScreenCursor(column = 2, row = 1, isBlinking = true)),
    top = 10,
    first = 0,
    bottom = 20,
)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.show(state: TerminalViewState, heard: Heard, theme: Theme = reducedMotion) {
    setContent {
        Themed(theme) {
            Column {
                TerminalView(state = state, input = heard, modifier = Modifier.size(width = 400.dp, height = 200.dp))
                Box(Modifier.size(10.dp).testTag(NEXT).focusable())
            }
        }
    }
    waitForIdle()
}

private suspend fun PointerInputScope.watch(seen: MutableList<Boolean>) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            if (event.type == PointerEventType.Press) seen += event.changes.any { change -> change.isConsumed }
        }
    }
}

@OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class)
class TerminalHandTest : FunSpec({
    test("a press, a drag and a release tell their cells") {
        val heard = Heard()
        val state = TerminalViewState(SCREEN)
        runComposeUiTest {
            show(state, heard)
            val grid = state.grid.shouldNotBeNull()
            val inset = 8f
            val cell = Offset(x = inset + grid.cellWidth * 2.5f, y = inset + grid.cellHeight * 1.5f)
            onNodeWithContentDescription(LABEL).performMouseInput {
                moveTo(cell)
                press(MouseButton.Secondary)
                moveTo(cell + Offset(x = grid.cellWidth * 2f, y = 0f))
                release(MouseButton.Secondary)
                exit()
            }
            waitForIdle()
        }
        val kinds = heard.pointers.map { pointer -> pointer.kind }
        kinds.distinct() shouldContainExactly listOf(
            TerminalPointerKind.Move,
            TerminalPointerKind.Press,
            TerminalPointerKind.Drag,
            TerminalPointerKind.Release,
            TerminalPointerKind.Leave,
        )
        val press = heard.pointers.first { pointer -> pointer.kind == TerminalPointerKind.Press }
        press.row shouldBe 1
        press.button shouldBe PointerButton.Secondary
        val drag = heard.pointers.first { pointer -> pointer.kind == TerminalPointerKind.Drag }
        drag.column shouldBe press.column + 2
        heard.pointers.last().button shouldBe null
    }

    test("a press the terminal has no use for goes on to what is around it") {
        val heard = Heard()
        val around = mutableListOf<Boolean>()
        runComposeUiTest {
            setContent {
                Themed(reducedMotion) {
                    Box(Modifier.size(200.dp).pointerInput(Unit) { watch(around) }) {
                        TerminalView(state = TerminalViewState(SCREEN), input = heard, modifier = Modifier.size(200.dp))
                    }
                }
            }
            listOf(false, true).forEach { isUsed ->
                heard.isPointerUsed = isUsed
                onNodeWithContentDescription(LABEL).performMouseInput { click(center, MouseButton.Secondary) }
                waitForIdle()
            }
        }
        around shouldBe listOf(false, true)
        val kinds = heard.pointers.map { pointer -> pointer.kind }
        kinds.count { kind -> kind == TerminalPointerKind.Press } shouldBe 2
        kinds.count { kind -> kind == TerminalPointerKind.Release } shouldBe 1
    }

    test("quick presses at one place are counted, a later one starts again") {
        val heard = Heard()
        runComposeUiTest {
            show(TerminalViewState(SCREEN), heard)
            onNodeWithContentDescription(LABEL).performMouseInput {
                moveTo(center)
                repeat(CLICKS.max()) {
                    press()
                    release()
                    advanceEventTime(SOON)
                }
                advanceEventTime(LONG)
                press()
                release()
            }
            waitForIdle()
        }
        val presses = heard.pointers.filter { pointer -> pointer.kind == TerminalPointerKind.Press }
        presses.map { pointer -> pointer.clicks } shouldBe CLICKS
    }

    test("a drag beyond the edge goes on while the pointer rests") {
        val heard = Heard()
        runComposeUiTest {
            show(TerminalViewState(SCREEN), heard)
            onNodeWithContentDescription(LABEL).performMouseInput {
                moveTo(center)
                press()
                moveTo(Offset(x = center.x, y = ABOVE))
            }
            val before = heard.pointers.size
            mainClock.advanceTimeBy(LONG)
            waitForIdle()
            heard.pointers.size shouldBeGreaterThan before + 2
            onNodeWithContentDescription(LABEL).performMouseInput { release() }
        }
    }

    test("the wheel turns by whole lines and keeps the rest") {
        val heard = Heard()
        runComposeUiTest {
            show(TerminalViewState(SCREEN), heard)
            onNodeWithContentDescription(LABEL).performMouseInput {
                moveTo(center)
                scroll(1f)
                repeat(TURNS.size) { scroll(-QUARTER) }
            }
            waitForIdle()
        }
        heard.turns shouldBe TURNS
    }

    test("the keys with control leave it, and no other key does") {
        val heard = Heard()
        val state = TerminalViewState(SCREEN)
        runComposeUiTest {
            show(state, heard)
            runOnIdle { state.focus() }
            onNodeWithContentDescription(LABEL).performKeyInput {
                withKeyDown(Key.CtrlLeft) { pressKey(Key.Tab) }
            }
            onNodeWithTag(NEXT).assertIsFocused()
        }
        heard.focuses shouldBe listOf(true, false)
        heard.keys.map { event -> event.key } shouldContain Key.CtrlLeft
    }

    test("a blinking cursor blinks, unless motion is reduced") {
        listOf(Theme.light(), reducedMotion).forEach { theme ->
            val state = TerminalViewState(SCREEN)
            runComposeUiTest {
                mainClock.autoAdvance = false
                show(state = state, heard = Heard(), theme = theme)
                state.focus()
                mainClock.advanceTimeBy(SOON)
                val before = onNodeWithContentDescription(LABEL).captureToImage()
                mainClock.advanceTimeBy(LONG)
                val after = onNodeWithContentDescription(LABEL).captureToImage()
                val differences = before.toPixelMap().differences(after.toPixelMap())
                (differences > 0) shouldBe !theme.motion.isReduced
            }
        }
    }

    test("an input method writes where the cursor is, as long as the terminal has the keyboard") {
        val state = TerminalViewState(SCREEN)
        val heard = Heard()
        val carets = mutableListOf<Float>()
        runComposeUiTest {
            setContent {
                InterceptPlatformTextInput(
                    interceptor = { request, _ ->
                        carets += request.focusedRectInRoot().shouldNotBeNull().left
                        request.editText { setComposingText("ni", 1) }
                        carets += request.focusedRectInRoot().shouldNotBeNull().left
                        request.editText { commitText("日", 1) }
                        request.editText { setComposingText("ho", 1) }
                        awaitCancellation()
                    },
                ) {
                    Themed {
                        Column {
                            TerminalView(state = state, input = heard, modifier = Modifier.size(100.dp))
                            Box(Modifier.size(10.dp).testTag(NEXT).focusable())
                        }
                    }
                }
            }
            waitForIdle()
            runOnIdle { state.focus() }
            waitForIdle()
            state.draft shouldBe "ho"
            onNodeWithContentDescription(LABEL).performKeyInput {
                withKeyDown(Key.CtrlLeft) { pressKey(Key.Tab) }
            }
            waitForIdle()
            state.draft shouldBe ""
        }
        heard.texts shouldBe listOf("日")
        (carets.last() > carets.first()) shouldBe true
    }
})
