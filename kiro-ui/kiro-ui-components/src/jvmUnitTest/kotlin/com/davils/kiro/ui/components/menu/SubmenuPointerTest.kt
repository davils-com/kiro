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

package com.davils.kiro.ui.components.menu

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.menu.fixture.HOST
import com.davils.kiro.ui.components.menu.fixture.Menu
import com.davils.kiro.ui.components.menu.fixture.MenuHost
import com.davils.kiro.ui.components.menu.fixture.open
import com.davils.kiro.ui.components.menu.fixture.pointAt
import com.davils.kiro.ui.components.menu.fixture.press
import com.davils.kiro.ui.components.menu.fixture.settle
import com.davils.kiro.ui.components.menubar.Menubar
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly

private const val START: String = "Start pump"
private const val MORE: String = "More"
private const val DRAIN: String = "Drain"
private const val RINSE: String = "Rinse"
private const val HELP: String = "Help"
private const val ABOUT: String = "About"
private const val STEP: Long = 8L
private const val PATH: Int = 10
private val nudge = Offset(x = 3f, y = 0f)

private fun MenuScope.pump(onRun: (String) -> Unit) {
    sub(label = MORE) {
        item(label = DRAIN, onClick = { onRun(DRAIN) })
        item(label = RINSE, onClick = { onRun(RINSE) })
    }
    item(label = START, onClick = { onRun(START) })
}

@OptIn(ExperimentalTestApi::class)
private fun running(host: MenuHost, act: ComposeUiTest.() -> Unit): List<String> {
    val ran = mutableListOf<String>()
    runComposeUiTest {
        setContent { Themed(theme = reducedMotion) { host.Menu { pump { label -> ran += label } } } }
        open(host)
        act()
    }
    return ran
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.slideFrom(from: String, to: String) {
    val start = onNodeWithText(from).fetchSemanticsNode().boundsInRoot.center
    val end = onNodeWithText(to).fetchSemanticsNode().boundsInRoot.center
    repeat(PATH) {
        onNodeWithText(from).performMouseInput { moveBy((end - start) / PATH.toFloat()) }
        mainClock.advanceTimeBy(STEP)
        waitForIdle()
    }
}

@OptIn(ExperimentalTestApi::class)
class SubmenuPointerTest : FunSpec({
    MenuHost.entries.forEach { host ->
        context("a menu of the kind $host with an open submenu") {
            test("runs the entry of the level above that is clicked") {
                running(host) {
                    pointAt(MORE)
                    onNodeWithText(START).performClick()
                    settle()
                    onNodeWithText(START).assertDoesNotExist()
                } shouldContainExactly listOf(START)
            }

            test("runs the entry of the level above that is touched") {
                running(host) {
                    onNodeWithText(MORE).performClick()
                    settle()
                    onNodeWithText(START).performTouchInput { click() }
                    settle()
                } shouldContainExactly listOf(START)
            }

            test("closes the submenu when the pointer rests on another entry") {
                running(host) {
                    pointAt(MORE)
                    onNodeWithText(DRAIN).assertExists()
                    pointAt(START)
                    onNodeWithText(DRAIN).assertDoesNotExist()
                    press(Key.Enter)
                    settle()
                } shouldContainExactly listOf(START)
            }

            test("stays open when the entry of the submenu is clicked again") {
                running(host) {
                    pointAt(MORE)
                    onNodeWithText(MORE).performClick()
                    settle()
                    onNodeWithText(RINSE).performClick()
                    settle()
                } shouldContainExactly listOf(RINSE)
            }

            test("stays open while the pointer goes across the entries towards the submenu") {
                running(host) {
                    pointAt(MORE)
                    slideFrom(from = MORE, to = RINSE)
                    settle()
                    onNodeWithText(RINSE).performClick()
                    settle()
                } shouldContainExactly listOf(RINSE)
            }

            listOf(Key.Escape, Key.DirectionLeft).forEach { key ->
                test("stays closed after $key while the pointer rests and opens again when it moves") {
                    running(host) {
                        pointAt(MORE)
                        press(key)
                        settle()
                        onNodeWithText(DRAIN).assertDoesNotExist()
                        onNodeWithText(START).assertExists()
                        onNodeWithText(MORE).performMouseInput { moveBy(nudge) }
                        settle()
                        onNodeWithText(DRAIN).assertExists()
                    }
                }
            }

            test("closes the menu with the second Escape") {
                running(host) {
                    pointAt(MORE)
                    press(Key.Escape)
                    settle()
                    press(Key.Escape)
                    settle()
                    onNodeWithText(START).assertDoesNotExist()
                }
            }
        }
    }

    context("a menubar with an open submenu") {
        test("switches to the menu whose trigger the pointer reaches") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Menubar {
                            menu(label = HOST) { pump {} }
                            menu(label = HELP) { item(label = ABOUT, onClick = {}) }
                        }
                    }
                }

                open(MenuHost.Bar)
                pointAt(MORE)
                pointAt(HELP)
                onNodeWithText(ABOUT).assertExists()
                onNodeWithText(START).assertDoesNotExist()
                press(Key.Escape)
                settle()
                onNodeWithText(ABOUT).assertDoesNotExist()
            }
        }
    }
})
