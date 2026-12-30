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

package com.davils.kiro.application.addon.navigation.host

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Dp
import com.davils.kiro.application.addon.navigation.bench.PrimaryKey
import com.davils.kiro.application.addon.navigation.bench.ServerPage
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.window.titlebar.titleBarStyle
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FIRST: String = "first"
private const val SECOND: String = "second"

@OptIn(ExperimentalTestApi::class)
class TitleBarKeysTest : FunSpec({
    context("the title bar of a window") {
        test("leaves the shortcuts of the window working while one of its buttons has the focus") {
            benchUiTest { bench ->
                val desk = Desk(bench.router)
                val gaps = mutableListOf<Dp>()
                setContent {
                    desk.Show {
                        gaps += titleBarStyle(DesktopPlatform.Linux).gap
                        Windows(
                            router = router,
                            shell = PageShell,
                            platform = DesktopPlatform.Linux,
                            state = { window -> stateOf(window) },
                            titleBar = { _, _ ->
                                end {
                                    Button(onClick = {}, modifier = Modifier.testTag(FIRST)) { Text(FIRST) }
                                    Button(onClick = {}, modifier = Modifier.testTag(SECOND)) { Text(SECOND) }
                                }
                            },
                        )
                    }
                }
                val pages = bench.window.pages
                val _ = bench.real { this.pages.navigate(ServerPage, ServerRoute(id = 3)) {} }
                waitUntil(timeoutMillis = WAIT) { pages.stack.value.hasBack }
                onNodeWithTag(SECOND).requestFocus()
                onNodeWithTag(SECOND).assertIsFocused()
                onNodeWithTag(SECOND).performKeyInput { withKeyDown(PrimaryKey) { pressKey(Key.LeftBracket) } }
                waitUntil(timeoutMillis = WAIT) { !pages.stack.value.hasBack }
                val first = onNodeWithTag(FIRST).getUnclippedBoundsInRoot()
                val second = onNodeWithTag(SECOND).getUnclippedBoundsInRoot()
                second.left - first.right shouldBe gaps.last()
            }
        }
    }
})
