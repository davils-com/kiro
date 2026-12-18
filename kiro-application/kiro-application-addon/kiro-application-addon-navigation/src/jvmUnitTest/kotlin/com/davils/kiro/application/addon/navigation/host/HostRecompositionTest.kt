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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.application.addon.navigation.outlet.LeaveDialog
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.window.WindowOptions
import com.davils.kiro.ui.window.application.LocalDesktopHandlers
import com.davils.kiro.ui.window.chromeWindowStyle
import com.davils.kiro.ui.window.testing.DesktopMock
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ROUNDS: Int = 3

private const val FIXED: String = "fixed"

@Composable
private fun Desk.Everything(label: String) {
    Windows(
        router = router,
        shell = PageShell,
        platform = DesktopPlatform.Linux,
        style = chromeWindowStyle(DesktopPlatform.Linux),
        title = { _, text -> "$text $label" },
        options = { _ -> WindowOptions() },
        state = { window -> stateOf(window) },
        shortcuts = setOf(Primary),
        onLastClosed = {},
        leaveDialog = { request, confirmation ->
            LeaveDialog(request = request, onLeave = confirmation::confirm, onStay = confirmation::cancel)
        },
        titleBar = { _, text -> center { Text(text) } },
    )
    ApplicationMenu(
        router = router,
        onAbout = {},
        onSettings = {},
        onOpenFiles = { _ -> },
        linkTarget = LinkTarget.Focused,
        onLink = { _ -> },
        onReopen = {},
    )
}

@OptIn(ExperimentalTestApi::class)
class HostRecompositionTest : FunSpec({
    context("the window hosts") {
        test("take every argument explicitly and recompose with changed and unchanged arguments") {
            val round = mutableIntStateOf(0)
            benchUiTest { bench ->
                val desk = Desk(bench.router)
                val fixed = Desk(bench.router)
                val desktop = DesktopMock()
                setContent {
                    CompositionLocalProvider(LocalDesktopHandlers provides desktop) {
                        val tick = round.intValue
                        desk.Show { Everything(label = "Round $tick") }
                        fixed.Show { Everything(label = FIXED) }
                    }
                }
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf("Home Round 0") }
                repeat(ROUNDS) { _ ->
                    round.intValue += 1
                    waitForIdle()
                }
                desk.host.titles shouldBe listOf("Home Round $ROUNDS")
                fixed.host.titles shouldBe listOf("Home $FIXED")
            }
            round.intValue shouldBe ROUNDS
        }
    }
})
