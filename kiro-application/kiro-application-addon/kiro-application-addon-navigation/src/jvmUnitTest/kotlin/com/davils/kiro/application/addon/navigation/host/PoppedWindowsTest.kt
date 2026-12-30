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

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.rememberWindowState
import com.davils.kiro.application.addon.navigation.bench.Bench
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.fixture.MemoryWorkspace
import com.davils.kiro.application.addon.navigation.workspace.fixture.studio
import com.davils.kiro.application.addon.navigation.workspace.fixture.studioKind
import com.davils.kiro.ui.components.docking.layout.DockPlace
import com.davils.kiro.ui.components.docking.layout.DockTarget
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.window.rememberChromeWindowState
import com.davils.kiro.ui.window.testing.ScreenMock
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HOME: String = "Home"
private const val FIRST: String = "Server 1"

private val OWN: DpSize = DpSize(width = 400.dp, height = 300.dp)
private val PARENT: WindowPosition = WindowPosition(x = 200.dp, y = 100.dp)

@OptIn(ExperimentalTestApi::class)
class PoppedWindowsTest : FunSpec({
    context("a window a view was moved to") {
        test("opens where the view was dropped, takes the keyboard and keeps where it is moved") {
            poppedTest { desk, bench ->
                pop(bench = bench, place = DockPlace(x = 600, y = 500, width = 700, height = 400))
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME, FIRST) }
                val window = desk.host.stateTitled(FIRST)
                window.position shouldBe WindowPosition(x = 600.dp, y = 500.dp)
                window.size shouldBe DpSize(width = 700.dp, height = 400.dp)
                desk.isFocusedOnOpen(FIRST) shouldBe true
                waitUntil(timeoutMillis = WAIT) { desk.host.frameOf(window).focusRequests > 0 }
                val moved = DockPlace(x = 20, y = 40, width = 700, height = 400)
                runOnIdle { window.position = WindowPosition(x = 20.dp, y = 40.dp) }
                waitUntil(timeoutMillis = WAIT) { bench.placed == moved }
            }
        }

        test("opens in the middle of the window it belongs to without a place") {
            poppedTest { desk, bench ->
                pop(bench = bench, place = null)
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME, FIRST) }
                val window = desk.host.stateTitled(FIRST)
                window.position shouldBe desk.middle()
                window.size shouldBe OWN
            }
        }

        test("moves onto its screen as far as it takes") {
            poppedTest { desk, bench ->
                pop(bench = bench, place = DockPlace(x = 1900, y = 1000, width = 800, height = 600))
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME, FIRST) }
                desk.host.stateTitled(FIRST).position shouldBe WindowPosition(x = 1120.dp, y = 432.dp)
            }
        }

        test("comes back without taking the keyboard, in the middle of its owner when its screen is gone") {
            val text = listOf(
                "kiro-workspace 1",
                "view #1 Server%201",
                "link /servers/1",
                "view #2 Server%202",
                "link /servers/2",
                "window 50 60 700 400 floating",
                "group #1 #1",
                "window 5000 3000 700 400 floating",
                "group #2 #2",
            ).joinToString(separator = "\n")
            poppedTest(MemoryWorkspace(text)) { desk, _ ->
                waitUntil(timeoutMillis = WAIT) { desk.host.titles == listOf(HOME, FIRST, "Server 2") }
                waitForIdle()
                val kept = desk.host.stateTitled(FIRST)
                kept.position shouldBe WindowPosition(x = 50.dp, y = 60.dp)
                desk.host.frameOf(kept).focusRequests shouldBe 0
                desk.isFocusedOnOpen(FIRST) shouldBe false
                desk.isFocusedOnOpen(HOME) shouldBe true
                desk.host.stateTitled("Server 2").position shouldBe desk.middle()
            }
        }
    }
})

private val Bench.placed: DockPlace?
    get() {
        val workspace = checkNotNull(window.workspace)
        val state = workspace.state.value
        return state.layout.windows
            .singleOrNull()
            ?.place
    }

private fun Desk.isFocusedOnOpen(title: String): Boolean {
    val spec = host.specOf(host.stateTitled(title))
    return spec.options.isFocusedOnOpen
}

private fun Desk.middle(): WindowPosition {
    val parent: WindowState = host.stateTitled(HOME)
    return WindowPosition(
        x = parent.position.x + (parent.size.width - OWN.width) / 2,
        y = parent.position.y + (parent.size.height - OWN.height) / 2,
    )
}

@OptIn(ExperimentalTestApi::class)
private suspend fun ComposeUiTest.pop(bench: Bench, place: DockPlace?) {
    val workspace = checkNotNull(bench.window.workspace)
    val _ = bench.real { pages.navigate(ServerRoute(id = 1)) }
    val target = DockTarget.Window(place)
    runOnIdle { workspace.change { layout -> layout.move(view = "#1", target = target) } shouldBe true }
}

@OptIn(ExperimentalTestApi::class)
private fun poppedTest(store: MemoryWorkspace = MemoryWorkspace(), test: suspend ComposeUiTest.(Desk, Bench) -> Unit) {
    val kind = studioKind(store)
    benchUiTest(navigation = studio(kind), kind = kind) { bench ->
        val desk = Desk(bench.router)
        setContent {
            desk.Show {
                Windows(
                    router = router,
                    shell = PageShell,
                    platform = DesktopPlatform.Linux,
                    screens = ScreenMock(),
                    minimumVisible = DpSize(width = 100.dp, height = 100.dp),
                    state = { window ->
                        val main = rememberWindowState(position = PARENT, width = 1200.dp, height = 800.dp)
                        val own = rememberWindowState(size = OWN)
                        rememberChromeWindowState(own.takeIf { window.parent != null } ?: main)
                    },
                )
            }
        }
        test(desk, bench)
    }
}
