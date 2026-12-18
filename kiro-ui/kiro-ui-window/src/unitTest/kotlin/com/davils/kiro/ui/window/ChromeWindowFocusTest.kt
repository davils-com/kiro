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

package com.davils.kiro.ui.window

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.window.WindowState
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.window.fixture.FocusableWindow
import com.davils.kiro.ui.window.fixture.Themed
import com.davils.kiro.ui.window.host.LocalWindowHost
import com.davils.kiro.ui.window.testing.DetachedWindowHost
import com.davils.kiro.ui.window.testing.WindowFrameMock
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TITLE: String = "kiro"

private const val CONTENT: String = "Content"

@OptIn(ExperimentalTestApi::class)
class ChromeWindowFocusTest : FunSpec({
    context("focus requests") {
        test("bring a minimized window to the front, restore it and ask for the keyboard focus") {
            val api = WindowFrameMock()
            val state = ChromeWindowState(WindowState(isMinimized = true))

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalWindowHost provides DetachedWindowHost(api)) {
                            ChromeWindow(onCloseRequest = {}, title = TITLE, state = state) { Text(CONTENT) }
                        }
                    }
                }
                waitForIdle()
                api.raises shouldBe 0

                runOnIdle { state.requestFocus() }
                waitForIdle()
            }

            api.raises shouldBe 1
            api.focusRequests shouldBe 1
            state.window.isMinimized shouldBe false
        }

        test("made before the window is shown are carried out once it is, and only once") {
            val api = WindowFrameMock()
            val state = ChromeWindowState()
            state.requestFocus()
            state.requestFocus()

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalWindowHost provides DetachedWindowHost(api)) {
                            ChromeWindow(onCloseRequest = {}, title = TITLE, state = state) { Text(CONTENT) }
                        }
                    }
                }
                waitForIdle()
            }

            api.raises shouldBe 1
            api.focusRequests shouldBe 1
        }
    }

    context("focus") {
        test("follows the focus of the window and ends when the window is no longer shown") {
            val window = FocusableWindow()
            val state = ChromeWindowState()
            var isShown by mutableStateOf(true)
            val focus = mutableListOf<Boolean>()

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(
                            LocalWindowHost provides DetachedWindowHost(),
                            LocalWindowInfo provides window,
                        ) {
                            if (isShown) {
                                ChromeWindow(onCloseRequest = {}, title = TITLE, state = state) { Text(CONTENT) }
                            }
                        }
                    }
                }
                waitForIdle()
                focus += state.isFocused

                runOnIdle { window.isFocused = true }
                waitForIdle()
                focus += state.isFocused

                runOnIdle { window.isFocused = false }
                waitForIdle()
                focus += state.isFocused

                runOnIdle { window.isFocused = true }
                waitForIdle()
                runOnIdle { isShown = false }
                waitForIdle()
                focus += state.isFocused
            }

            focus shouldBe listOf(false, true, false, false)
        }
    }
})
