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

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davils.kiro.ui.terminal.fixture.Heard
import com.davils.kiro.ui.terminal.fixture.Themed
import com.davils.kiro.ui.terminal.input.TerminalPointerKind
import com.davils.kiro.ui.terminal.screen.ScreenCursor
import com.davils.kiro.ui.terminal.screen.ScreenLine
import com.davils.kiro.ui.terminal.screen.ScreenRun
import com.davils.kiro.ui.terminal.screen.TerminalScreen
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val LABEL: String = "Terminal"

private val SCREEN = TerminalScreen(
    columns = 40,
    lines = listOf(ScreenLine(listOf(ScreenRun(column = 2, columns = 5, text = "hello")))),
    cursors = listOf(ScreenCursor(column = 7, row = 0)),
)

class TerminalViewTest : FunSpec({
    test("it tells how many cells fit and what it shows") {
        val heard = Heard()
        val state = TerminalViewState(SCREEN)
        runComposeUiTest {
            setContent {
                Themed {
                    TerminalView(
                        state = state,
                        input = heard,
                        modifier = Modifier.size(width = 400.dp, height = 200.dp),
                    )
                }
            }
            waitForIdle()
            onNode(hasText("  hello")).assertExists()
            val grid = state.grid.shouldNotBeNull()
            heard.grids.last() shouldBe grid
            (grid.columns > 1 && grid.rows > 1) shouldBe true
        }
    }

    test("it tells how many cells fit again with a larger text and for another terminal") {
        val heard = Heard()
        val shown = mutableStateOf(TerminalViewState(SCREEN))
        val size = mutableStateOf(12.sp)
        runComposeUiTest {
            setContent {
                Themed {
                    val usual = terminalViewStyle()
                    TerminalView(
                        state = shown.value,
                        input = heard,
                        modifier = Modifier.size(width = 400.dp, height = 200.dp),
                        style = usual.copy(text = usual.text.copy(fontSize = size.value)),
                    )
                }
            }
            waitForIdle()
            val before = heard.grids.last()
            size.value = 24.sp
            waitForIdle()
            val after = heard.grids.last()
            (after.columns < before.columns && after.rows < before.rows) shouldBe true
            shown.value = TerminalViewState(SCREEN)
            waitForIdle()
            shown.value.grid shouldBe after
        }
    }

    test("a click gives it the keyboard and tells its cell, and its keys are its own") {
        val heard = Heard()
        val state = TerminalViewState(SCREEN)
        runComposeUiTest {
            setContent {
                Themed {
                    TerminalView(
                        state = state,
                        input = heard,
                        modifier = Modifier.size(width = 400.dp, height = 200.dp),
                    )
                }
            }
            waitForIdle()
            onNodeWithContentDescription(LABEL).performMouseInput { click() }
            waitForIdle()
            heard.focuses shouldBe listOf(true)
            heard.pointers.map { pointer -> pointer.kind } shouldContain TerminalPointerKind.Press
            onNodeWithContentDescription(LABEL).performKeyInput { pressKey(Key.Tab) }
            heard.keys.shouldNotBeEmpty()
            heard.focuses shouldBe listOf(true)
        }
    }
})
