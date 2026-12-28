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

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.kaddon.core.addon.AddonId
import com.davils.katalog.files.FilePath
import com.davils.katalog.files.PathStyle
import com.davils.kiro.application.addon.navigation.bench.EDITOR_PAGE
import com.davils.kiro.application.addon.navigation.bench.Editor
import com.davils.kiro.application.addon.navigation.bench.EditorRoute
import com.davils.kiro.application.addon.navigation.bench.Home
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.standardNavigation
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.bench.waitForGone
import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.ui.fixture.PART_ID
import com.davils.kiro.application.addon.navigation.ui.fixture.partAddon
import com.davils.kiro.application.addon.navigation.ui.fixture.stageUiTest
import com.davils.kiro.application.addon.navigation.window.LastWindowPolicy
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.components.text.Text
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.failure.UnexpectedFailure
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import java.net.URI
import java.util.concurrent.CopyOnWriteArrayList

private const val HOME: String = "Home"

private const val QUIT: String = "Quit the application?"

private const val TRAY: String = "A tray"

private const val MENU_CALLS: Int = 3

private val Staying = windowKind<NoController>(id = "staying") {
    start(Home)
    onLastClosed = LastWindowPolicy.KeepRunning
}

@OptIn(ExperimentalTestApi::class)
private fun pathOf(text: String): FilePath = checkNotNull(FilePath.parseOrNull(text, PathStyle.Posix))

class DesktopMenuTest : FunSpec({
    context("quit") {
        test("shuts the application down once every window closed and keeps it running while a guard refuses") {
            stageUiTest { stage ->
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles == listOf(HOME) }
                val window = stage.router.windows.windows.value
                    .single()
                val _ = stage.real { window.pages.navigate(Editor, EditorRoute) {} }
                waitFor(EDITOR_PAGE)
                runOnIdle { stage.desktop.requestQuit() }
                waitFor(QUIT)
                onNodeWithText("Stay").performClick()
                waitUntil(timeoutMillis = WAIT) { stage.desktop.quitAnswers == listOf(false) }
                waitForGone(QUIT)
                stage.isRunning shouldBe true
                runOnIdle { stage.desktop.requestQuit() }
                waitFor(QUIT)
                onNodeWithText("Leave").performClick()
                waitUntil(timeoutMillis = WAIT) { stage.hasExited }
                stage.desktop.quitAnswers shouldBe listOf(false)
                stage.answer()
                stage.desktop.quitAnswers shouldBe listOf(false, true)
                stage.outcome shouldStartWith "Success("
            }
        }
    }

    context("the application menu") {
        test("calls what the interface describes with the session") {
            val calls = CopyOnWriteArrayList<String>()
            stageUiTest(
                describe = {
                    desktop = {
                        about { calls += "about $router".substringBefore('(') }
                        settings { calls += "settings" }
                        openFiles { files -> calls += files.map { file -> file.name.orEmpty() } }
                        links(target = LinkTarget.Focused) { result -> calls += "link ${result.isSuccess}" }
                    }
                },
            ) { stage ->
                waitUntil(timeoutMillis = WAIT) { stage.desktop.hasAboutHandler }
                runOnIdle {
                    stage.desktop.showSettings()
                    stage.desktop.open(listOf(pathOf("/inventory.kide")))
                    stage.desktop.open(URI("kiro://app/servers/3"))
                }
                waitUntil(timeoutMillis = WAIT) { calls.size == MENU_CALLS }
                calls shouldBe listOf("settings", "inventory.kide", "link true")
                runOnIdle { stage.desktop.showAbout() }
                waitUntil(timeoutMillis = WAIT) { calls.size == MENU_CALLS + 1 }
                val window = stage.router.windows.windows.value
                    .single()
                val stack = window.pages.stack.value
                stack.entries.last().route shouldBe ServerRoute(id = 3)
            }
        }

        test("leaves out what the interface does not describe") {
            stageUiTest { stage ->
                waitUntil(timeoutMillis = WAIT) { stage.desktop.hasQuitHandler }
                stage.desktop.hasAboutHandler shouldBe false
                stage.desktop.hasSettingsHandler shouldBe false
                stage.desktop.hasOpenFilesHandler shouldBe false
                stage.desktop.hasOpenUriHandler shouldBe true
            }
        }

        test("reports what a callback throws and goes on") {
            val failures = CopyOnWriteArrayList<UnexpectedFailure>()
            stageUiTest(
                describe = {
                    application = {
                        failure { sinks { sink(name = "crashes", sink = { report -> failures += report.failure }) } }
                    }
                    desktop = { about { error("broken") } }
                },
            ) { stage ->
                waitUntil(timeoutMillis = WAIT) { stage.desktop.hasAboutHandler }
                runOnIdle { stage.desktop.showAbout() }
                waitUntil(timeoutMillis = WAIT) { failures.size == 1 }
                failures.single().origin shouldBe FailureOrigin.Component(kind = "navigation", name = "about")
                stage.isRunning shouldBe true
            }
        }
    }

    context("a part of the application") {
        test("stays while no window is open, opens one again and leaves with its addon") {
            val sessions = CopyOnWriteArrayList<DesktopSession>()
            val part = ApplicationPart { session ->
                if (sessions.isEmpty()) sessions += session
                Text(text = TRAY)
            }
            stageUiTest(
                describe = {
                    navigation = {
                        standardNavigation()
                        windows(Staying)
                    }
                    addons = { install(partAddon(part)) }
                },
            ) { stage ->
                waitFor(TRAY)
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles == listOf(HOME) }
                val session = sessions.single()
                "$session" shouldStartWith "DesktopSession(Application("
                val _ = stage.real { router.windows.open(Staying) }
                val windows = stage.router.windows.windows.value
                val _ = stage.real { router.windows.close(windows.first()) }
                val _ = stage.real { router.windows.close(windows.last()) }
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles.isEmpty() }
                stage.isRunning shouldBe true
                onNodeWithText(TRAY).assertExists()
                runOnIdle { session.show() }
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles == listOf(HOME) }
                runOnIdle { session.show() }
                val open = stage.router.windows.windows
                open.value.size shouldBe 1
                runOnIdle { session.launch { router.links.open("/servers/3") } }
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles == listOf("Server 3") }
                val _ = stage.real { application.host.unload(AddonId(PART_ID)) }
                waitForGone(TRAY)
                runOnIdle { session.quit() }
                waitUntil(timeoutMillis = WAIT) { stage.hasExited }
            }
        }

        test("shuts the application down in order when it exits the application") {
            val exits = CopyOnWriteArrayList<() -> Unit>()
            val part = ApplicationPart { _ ->
                val scope = this
                if (exits.isEmpty()) exits += { scope.exitApplication() }
            }
            stageUiTest(describe = { addons = { install(partAddon(part)) } }) { stage ->
                waitUntil(timeoutMillis = WAIT) { exits.size == 1 }
                runOnIdle { exits.single()() }
                waitUntil(timeoutMillis = WAIT) { stage.hasExited }
                stage.outcome shouldStartWith "Success("
            }
        }
    }
})
