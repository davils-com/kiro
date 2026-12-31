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

package com.davils.kiro.application.addon.navigation.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.rememberWindowState
import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.appearance.ContrastMode
import com.davils.kiro.application.addon.navigation.appearance.MotionMode
import com.davils.kiro.application.addon.navigation.bench.EDITOR_PAGE
import com.davils.kiro.application.addon.navigation.bench.Editor
import com.davils.kiro.application.addon.navigation.bench.EditorRoute
import com.davils.kiro.application.addon.navigation.bench.Secondary
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.detachedScope
import com.davils.kiro.application.addon.navigation.bench.standardNavigation
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.ui.fixture.SPLASH
import com.davils.kiro.application.addon.navigation.ui.fixture.Splash
import com.davils.kiro.application.addon.navigation.ui.fixture.splashAddon
import com.davils.kiro.application.addon.navigation.ui.fixture.stageUiTest
import com.davils.kiro.application.testing.testApplication
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.window.WindowOptions
import com.davils.kiro.ui.window.chromeWindowStyle
import com.davils.kiro.ui.window.rememberChromeWindowState
import com.davils.kiro.ui.window.titlebar.WindowTitle
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import java.util.concurrent.CopyOnWriteArrayList

private const val HOME: String = "Home"

private const val FILE: String = "File"

private const val SYNC: String = "sync"

private suspend fun <T> scoped(block: suspend (CoroutineScope) -> T): T {
    val scope = detachedScope()
    try {
        return block(scope)
    } finally {
        scope.cancel()
    }
}

@OptIn(ExperimentalTestApi::class)
class InterfaceTest : FunSpec({
    context("the interface of the navigation") {
        test("changes its theme while the application runs, in its windows and in its start screen") {
            var isDark by mutableStateOf(false)
            val backgrounds = CopyOnWriteArrayList<Boolean>()
            val shell = Shell {
                val isShownDark = Theme.current.colors == Theme.dark().colors
                Text(text = "dark $isShownDark")
                backgrounds += isShownDark
            }
            stageUiTest(
                describe = {
                    ui = {
                        theme { Theme.dark().takeIf { isDark } ?: Theme.light() }
                        shell(shell)
                    }
                    addons = { install(splashAddon(Splash())) }
                },
            ) { _ ->
                waitFor("dark false")
                runOnIdle { isDark = true }
                waitFor("dark true")
            }
        }

        test("follows what the person asked the system for, until the application says otherwise") {
            val system = MutableStateFlow<AccessibilityPreferences?>(null)
            val routers = CopyOnWriteArrayList<Router>()
            val shown = Shell {
                val theme = Theme.current
                val scale = LocalDensity.current.fontScale
                Text(text = "${theme.contrast} ${theme.motion.isReduced} $scale")
            }
            stageUiTest(
                describe = {
                    ui = {
                        preferences { system }
                        shell { router ->
                            routers += router
                            shown
                        }
                    }
                },
            ) { _ ->
                waitFor("Standard false 1.0")
                system.value =
                    AccessibilityPreferences(contrast = Contrast.High, isMotionReduced = true, textScale = 1.5f)
                waitFor("High true 1.5")
                val _ = routers.first().appearance.change { appearance ->
                    appearance.copy(contrast = ContrastMode.Standard, motion = MotionMode.Full, textScale = 2f)
                }
                waitFor("Standard false 3.0")
            }
        }

        test("hands its title, shell, style, options, state and title bar to the windows") {
            val routers = CopyOnWriteArrayList<Router>()
            val size = DpSize(width = 640.dp, height = 480.dp)
            stageUiTest(
                describe = {
                    ui = {
                        title { _, text -> "$text · Studio" }
                        shell { router ->
                            routers += router
                            Shell { Text(text = "A shell") }
                        }
                    }
                    desktop = {
                        style { chromeWindowStyle().copy(minimumSize = size) }
                        options { _ -> WindowOptions(isVisible = false) }
                        state { _ -> rememberChromeWindowState(window = rememberWindowState(size = size)) }
                        titleBar { session, window, title ->
                            val windows = session.router.windows
                            center { WindowTitle("${windows.windows.value.size} ${window.kind.id} $title") }
                        }
                    }
                },
            ) { stage ->
                waitFor("A shell")
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles == listOf("$HOME · Studio") }
                waitFor("1 main $HOME · Studio")
                val state = stage.windows.stateTitled("$HOME · Studio")
                val options = stage.windows.specOf(state).options
                options.isVisible shouldBe false
                state.size shouldBe size
                routers shouldBe listOf(stage.router)
            }
        }

        test("puts its menu bar into the title bars of the windows it chooses") {
            val started = CopyOnWriteArrayList<String>()
            stageUiTest(
                describe = {
                    navigation = {
                        standardNavigation()
                        menu(Secondary) {
                            group(label = FILE) { action(id = SYNC, label = SYNC) { _ -> started += SYNC } }
                        }
                    }
                    desktop = {
                        platform = DesktopPlatform.Linux
                        menuBar(Secondary)
                        links()
                    }
                },
            ) { stage ->
                waitFor(FILE)
                onNodeWithText(FILE).performClick()
                waitFor(SYNC)
                onNodeWithText(SYNC).performClick()
                waitUntil(timeoutMillis = WAIT) { started == listOf(SYNC) }
                stage.windows.titles shouldBe listOf(HOME)
            }
        }

        test("asks with its own leave dialog") {
            val asked = MutableStateFlow<LeaveConfirmation?>(null)
            stageUiTest(
                describe = {
                    ui = {
                        leaveDialog { request, confirmation ->
                            asked.value = confirmation
                            if (request != null) Text(text = "Really?")
                        }
                    }
                },
            ) { stage ->
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles == listOf(HOME) }
                val window = stage.router.windows.windows.value
                    .single()
                val _ = stage.real { window.pages.navigate(Editor, EditorRoute) {} }
                waitFor(EDITOR_PAGE)
                runOnIdle { stage.desktop.requestQuit() }
                waitFor("Really?")
                runOnIdle { asked.value?.confirm() }
            }
        }
    }

    context("a navigation without an interface") {
        test("runs like any addon and draws nothing") {
            scoped { scope ->
                val application = testApplication(scope) { kaddon { install(Navigation) { standardNavigation() } } }
                val running = scope.async { application.run() }
                val _ = application.host.state.first { state -> state == HostState.Running }
                val _ = application.stop()
                "${running.await()}".startsWith("Success(") shouldBe true
            }
        }

        test("refuses a start screen, and a plain host refuses an interface") {
            scoped { scope ->
                shouldThrow<ValidationException> {
                    testApplication(scope) {
                        kaddon {
                            install(Navigation) { standardNavigation() }
                            install(splashAddon(Splash()))
                        }
                    }
                }
                shouldThrow<ValidationException> {
                    testHost(scope) {
                        install(Navigation) {
                            standardNavigation()
                            ui { theme { Theme.dark() } }
                        }
                    }
                }
            }
        }
    }

    context("a start screen that names an addon") {
        test("is refused while the application does not install it") {
            scoped { scope ->
                val named = setOf(Navigation.id, AddonId("com.acme.billing"))
                val refusal = shouldThrow<ValidationException> {
                    testApplication(scope) {
                        kaddon {
                            install(Navigation) {
                                standardNavigation()
                                ui {}
                            }
                            install(splashAddon(Splash(addons = named)))
                        }
                    }
                }
                val violation = refusal.report.violations.single()
                violation.code shouldBe ViolationCodes.UNKNOWN_ADDON
                "${violation.path}" shouldBe """addons["${Navigation.id.value}"].addons["com.acme.billing"]"""
            }
        }
    }

    context("two start screens") {
        test("are refused") {
            scoped { scope ->
                shouldThrow<ValidationException> {
                    testApplication(scope) {
                        kaddon {
                            install(Navigation) {
                                standardNavigation()
                                ui { desktop { name = SPLASH } }
                            }
                            install(splashAddon(Splash()))
                            install(splashAddon(Splash(), id = "com.acme.other"))
                        }
                    }
                }
            }
        }
    }
})
