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
import androidx.compose.ui.Alignment
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.window.fixture.Themed
import com.davils.kiro.ui.window.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.window.host.LocalWindowHost
import com.davils.kiro.ui.window.testing.DetachedWindowHost
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TITLE: String = "kiro"

@OptIn(ExperimentalTestApi::class)
class ChromeWindowHostTest : FunSpec({
    context("chrome window") {
        test("opens a framed window with the title in its bar and closes on request") {
            val host = DetachedWindowHost()
            val isClosed = runRecordingComposeUiTest(initial = false) { record ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalWindowHost provides host) {
                            ChromeWindow(
                                onCloseRequest = { record(true) },
                                title = TITLE,
                                platform = DesktopPlatform.Windows,
                            ) { Text("Content") }
                        }
                    }
                }

                onNodeWithText(TITLE).assertIsDisplayed()
                onNodeWithText("Content").assertIsDisplayed()
                onNodeWithContentDescription("Close").performClick()
            }

            host.opened.single().title shouldBe TITLE
            isClosed shouldBe true
        }
    }

    context("position") {
        test("opens a window that names none in the middle of the screen, and any other where it was") {
            val saved = WindowPosition(x = 40.dp, y = 60.dp)
            val states = listOf(WindowState(), WindowState(position = saved))
            val host = DetachedWindowHost()

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalWindowHost provides host) {
                            states.forEach { state ->
                                ChromeWindow(
                                    onCloseRequest = {},
                                    title = TITLE,
                                    state = rememberChromeWindowState(state),
                                ) { Text("Placed") }
                            }
                        }
                    }
                }
                waitForIdle()
            }

            val places = host.opened.map { window -> window.state.position }
            places.distinct() shouldBe listOf(WindowPosition(Alignment.Center), saved)
        }
    }

    context("theme") {
        test("carries the theme of the application into the window") {
            val current = runRecordingComposeUiTest<Theme?>(initial = null) { record ->
                setContent {
                    ApplicationThemeProvider(theme = Theme.dark()) {
                        CompositionLocalProvider(LocalWindowHost provides DetachedWindowHost()) {
                            ChromeWindow(onCloseRequest = {}, title = TITLE) { record(Theme.current) }
                        }
                    }
                }
                waitForIdle()
            }

            current?.isDark shouldBe true
            current?.colors shouldBe Theme.dark().colors
        }
    }

    context("options") {
        test("hands the key handlers and the visibility to the window and draws nothing of a hidden one") {
            val host = DetachedWindowHost()
            val options = WindowOptions(isVisible = false, onPreviewKeyEvent = { true })

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalWindowHost provides host) {
                            ChromeWindow(onCloseRequest = {}, title = TITLE, options = options) { Text("Hidden") }
                        }
                    }
                }
                waitForIdle()

                onNodeWithText("Hidden").assertDoesNotExist()
            }

            host.opened.single().options shouldBe options
        }
    }
})
