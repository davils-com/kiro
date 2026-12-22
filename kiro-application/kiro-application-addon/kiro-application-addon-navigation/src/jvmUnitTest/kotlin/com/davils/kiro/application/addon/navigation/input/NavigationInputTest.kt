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

package com.davils.kiro.application.addon.navigation.input

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseButton
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.bench.DrawerRoute
import com.davils.kiro.application.addon.navigation.bench.EditorRoute
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
import com.davils.kiro.application.addon.navigation.bench.PickerRoute
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.PrimaryKey
import com.davils.kiro.application.addon.navigation.bench.Secondary
import com.davils.kiro.application.addon.navigation.bench.ServerPage
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.SystemBack
import com.davils.kiro.application.addon.navigation.bench.TAG
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.menuNavigation
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.ui.core.focus.focusRegion
import com.davils.kiro.ui.core.focus.initialFocus
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

@OptIn(ExperimentalTestApi::class)
class NavigationInputTest : FunSpec({
    context("the navigation input") {
        test("goes back and forward with the keys of the platform") {
            benchUiTest { bench ->
                setContent {
                    Themed {
                        NavigationInput(pages = bench.pages) { Box(modifier = Modifier.fillMaxSize().testTag(TAG)) }
                    }
                }
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 1)) {} }
                waitForIdle()
                onNodeWithTag(TAG).performKeyInput { withKeyDown(PrimaryKey) { pressKey(Key.LeftBracket) } }
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute) }
                onNodeWithTag(TAG).performKeyInput { withKeyDown(PrimaryKey) { pressKey(Key.RightBracket) } }
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute, ServerRoute(id = 1)) }
                onNodeWithTag(TAG).performKeyInput { pressKey(Key.A) }
                waitForIdle()
                bench.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 1))
            }
        }

        test("goes back and forward with the buttons of the mouse") {
            benchUiTest { bench ->
                setContent {
                    Themed {
                        NavigationInput(pages = bench.pages) { Box(modifier = Modifier.fillMaxSize().testTag(TAG)) }
                    }
                }
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 1)) {} }
                waitForIdle()
                onNodeWithTag(TAG).performMouseInput { click(button = MouseButton(BACK)) }
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute) }
                onNodeWithTag(TAG).performMouseInput { click(button = MouseButton(FORWARD)) }
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute, ServerRoute(id = 1)) }
                onNodeWithTag(TAG).performMouseInput { click() }
                waitForIdle()
                bench.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 1))
            }
        }

        test("binds the shortcuts of the menus and goes back on the system back") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menus = listOf(Primary, Secondary).mapNotNull { key ->
                    bench.router.menuOf(
                        window = bench.window,
                        key = key,
                    )
                }
                val back = SystemBack()
                setContent {
                    Themed {
                        back.Around {
                            NavigationInput(pages = bench.pages, menus = menus) {
                                Box(
                                    modifier = Modifier.fillMaxSize().testTag(TAG),
                                )
                            }
                        }
                    }
                }
                onNodeWithTag(TAG).performKeyInput {
                    withKeyDown(PrimaryKey) {
                        withKeyDown(Key.ShiftLeft) {
                            pressKey(
                                Key.S,
                            )
                        }
                    }
                }
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute, ServerRoute(id = 1)) }
                onNodeWithTag(TAG).performKeyInput { withKeyDown(PrimaryKey) { pressKey(Key.E) } }
                waitUntil(timeoutMillis = WAIT) { bench.routes().last() == EditorRoute }
                onNodeWithTag(TAG).performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.P) } }
                waitUntil(timeoutMillis = WAIT) { bench.routes().last() == PickerRoute }
                onNodeWithTag(TAG).performKeyInput { withKeyDown(PrimaryKey) { pressKey(Key.LeftBracket) } }
                waitUntil(timeoutMillis = WAIT) { bench.routes().last() == EditorRoute }
                waitForIdle()
                runOnIdle { back.press() }
                waitUntil(timeoutMillis = WAIT) { bench.routes().last() == ServerRoute(id = 1) }
            }
        }

        test("binds nothing while disabled") {
            benchUiTest(navigation = menuNavigation) { bench ->
                setContent {
                    Themed {
                        NavigationInput(pages = bench.pages, isEnabled = false) {
                            Box(
                                modifier = Modifier.fillMaxSize().testTag(TAG),
                            )
                        }
                    }
                }
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 1)) {} }
                waitForIdle()
                onNodeWithTag(TAG).performKeyInput { withKeyDown(PrimaryKey) { pressKey(Key.LeftBracket) } }
                onNodeWithTag(TAG).performMouseInput { click(button = MouseButton(BACK)) }
                onNodeWithTag(TAG).performKeyInput { pressKey(Key.Escape) }
                waitForIdle()
                bench.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 1))
                bench.routes().contains(DrawerRoute) shouldBe false
            }
        }

        test("moves between the regions of the window with F6") {
            benchUiTest { bench ->
                val names = listOf("menu", "page")
                setContent {
                    Themed {
                        NavigationInput(pages = bench.pages) {
                            Row {
                                names.forEach { name ->
                                    Box(modifier = Modifier.focusRegion()) {
                                        val part = Modifier.size(20.dp).testTag(name).initialFocus()
                                        Box(modifier = part.focusable())
                                    }
                                }
                            }
                        }
                    }
                }
                onNodeWithTag("menu").requestFocus()
                onNodeWithTag("menu").performKeyInput { pressKey(Key.F6) }
                waitForIdle()
                onNodeWithTag("page").assertIsFocused()
                onNodeWithTag("page").performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.F6) } }
                waitForIdle()
                onNodeWithTag("menu").assertIsFocused()
            }
        }
    }
})

private const val BACK: Int = 3

private const val FORWARD: Int = 4
