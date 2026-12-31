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

package com.davils.kiro.application.addon.navigation.workspace.area

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.requestFocus
import com.davils.kiro.application.addon.navigation.bench.EDITOR_PAGE
import com.davils.kiro.application.addon.navigation.bench.HOME_PAGE
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.bench.waitForGone
import com.davils.kiro.application.addon.navigation.fixture.LostBadge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState
import com.davils.kiro.application.addon.navigation.workspace.fixture.CLEARED
import com.davils.kiro.application.addon.navigation.workspace.fixture.LockedRoute
import com.davils.kiro.application.addon.navigation.workspace.fixture.PRESS
import com.davils.kiro.application.addon.navigation.workspace.fixture.Page
import com.davils.kiro.application.addon.navigation.workspace.fixture.StudioWindows
import com.davils.kiro.application.addon.navigation.workspace.fixture.pages
import com.davils.kiro.application.addon.navigation.workspace.fixture.studio
import com.davils.kiro.application.addon.navigation.workspace.fixture.studioKind
import com.davils.kiro.application.addon.navigation.workspace.fixture.studioTest
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.components.docking.layout.DockTarget
import com.davils.kiro.ui.components.docking.style.dockAreaStyle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.icons.lucide.Box
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow

private const val ONE: String = "Open one"
private const val TWO: String = "Open two"
private const val FIRST_PAGE: String = "Server page 1"
private const val SECOND_PAGE: String = "Server page 2"
private const val FIRST_TAB: String = "Server 1"
private const val PRESSED: String = "Pressed 1 of 1"
private const val STAY: String = "Stay"
private const val MESSAGES: String = "Messages of 7"
private const val FRAMES: Int = 5
private const val AREA: String = "area"
private const val OWN_BADGE: String = "Own badge"
private const val GONE: String = "Own words"

@OptIn(ExperimentalTestApi::class)
class WorkspaceAreaTest : FunSpec({
    context("the tabs") {
        test("take the place of the start page and follow the menu") {
            studioTest { scene, _ ->
                onNodeWithText(HOME_PAGE).assertExists()
                scene.open(entry = ONE, page = FIRST_PAGE)
                onNodeWithText(HOME_PAGE).assertDoesNotExist()
                scene.tab(FIRST_TAB).assertIsSelected()
                scene.open(entry = TWO, page = SECOND_PAGE)
                onNodeWithText(FIRST_PAGE).assertDoesNotExist()
                scene.open(entry = ONE, page = FIRST_PAGE)
                scene.groups shouldBe listOf(listOf("#1", "#2"))
            }
        }

        test("keep what a page remembers while another one is in front") {
            studioTest { scene, _ ->
                scene.open(entry = ONE, page = FIRST_PAGE)
                scene.press(1)
                scene.open(entry = TWO, page = SECOND_PAGE)
                scene.tab(FIRST_TAB).performClick()
                waitFor(PRESSED)
            }
        }

        test("close from the keyboard after they were asked") {
            studioTest { scene, _ ->
                scene.open(entry = ONE, page = FIRST_PAGE)
                scene.tab(FIRST_TAB).requestFocus()
                scene.keys(key = Key.Delete, held = emptyList())
                waitFor(HOME_PAGE)
                scene.groups shouldBe emptyList()
            }
        }

        test("open beside with the primary key held") {
            studioTest(isBesideHeld = true) { scene, _ ->
                scene.open(entry = ONE, page = FIRST_PAGE)
                scene.open(entry = TWO, page = SECOND_PAGE)
                onNodeWithText(FIRST_PAGE).assertExists()
                scene.groups shouldBe listOf(listOf("#1"), listOf("#2"))
            }
        }
    }

    context("the focus") {
        test("goes to the page that is opened and to the next one when it closes") {
            studioTest { scene, _ ->
                scene.open(entry = ONE, page = FIRST_PAGE)
                onNodeWithTag("$PRESS 1").assertIsFocused()
                scene.open(entry = TWO, page = SECOND_PAGE)
                onNodeWithTag("$PRESS 2").assertIsFocused()
                scene.tab(FIRST_TAB).performClick()
                scene.open(entry = TWO, page = SECOND_PAGE)
                onNodeWithTag("$PRESS 2").assertIsFocused()
            }
        }
    }

    context("the look of an area") {
        test("comes from the application") {
            val kind = studioKind()
            val shell = Shell {
                WorkspaceArea(
                    modifier = Modifier.testTag(AREA),
                    style = dockAreaStyle(),
                    isFocusMoved = false,
                    icon = { _ -> IconKey("server") },
                    icons = { _ -> Lucide.Box },
                    badge = { _ -> OWN_BADGE },
                    placeholder = { view, _ -> Text("$GONE ${view.id}") },
                )
            }
            benchUiTest(navigation = studio(kind), kind = kind) { bench ->
                val workspace = checkNotNull(bench.window.workspace)
                setContent { Themed { WindowContent(router = bench.router, window = bench.window, shell = shell) } }
                onNodeWithTag(AREA).assertExists()
                onNodeWithText(OWN_BADGE).assertExists()
                val _ = bench.real { workspace.open(ServerRoute(id = 1)) }
                waitFor(FIRST_PAGE)
                runOnIdle { workspace.fail("#1") shouldBe true }
                waitFor("$GONE #1")
            }
        }

        test("changes the pages of a tool window at once, unless they are animated") {
            listOf(false, true).forEach { isAnimated ->
                val kind = studioKind { isToolAnimated = isAnimated }
                benchUiTest(navigation = studio(kind), kind = kind) { bench ->
                    setContent { ThemeProvider(theme = Theme.light()) { StudioWindows(bench.router) } }
                    onNodeWithContentDescription("Messages").performClick()
                    waitFor(MESSAGES)
                    val workspace = checkNotNull(bench.window.workspace)
                    val views = workspace.state.value.views
                    val tool = views.first { view -> view.tool?.icon == IconKey("bell") }
                    val open = tool.state.value.shouldBeInstanceOf<WorkspaceViewState.Open>()
                    mainClock.autoAdvance = false
                    val _ = bench.real { open.pages.navigate(Page, ServerRoute(id = 3)) }
                    repeat(FRAMES) { mainClock.advanceTimeByFrame() }
                    onAllNodesWithText(MESSAGES).assertCountEquals(listOf(MESSAGES).count { _ -> isAnimated })
                }
            }
        }

        test("goes on without the badge of a tool window that fails") {
            val broken = destination<LockedRoute, NoController>(id = "broken", path = "broken") {
                content { _ -> Text(GONE) }
                decode { LockedRoute }
                title { _ -> "Broken" }
                tool { badge = LostBadge }
            }
            studioTest(more = { destinations(broken) }) { scene, _ ->
                scene.icon("Broken").performClick()
                waitFor(GONE)
            }
        }
    }

    context("a tool window") {
        test("opens from its icon with its badge and its own actions") {
            studioTest { scene, _ ->
                onNodeWithText(MESSAGES).assertDoesNotExist()
                onNodeWithText("4").assertExists()
                scene.icon("Messages").performClick()
                waitFor(MESSAGES)
                onNodeWithText("Clear 7").performClick()
                waitFor(CLEARED)
                onNodeWithText(HOME_PAGE).assertExists()
            }
        }
    }

    context("a window of its own") {
        test("shows the view with what it remembered and closes when it comes back") {
            studioTest { scene, _ ->
                scene.open(entry = ONE, page = FIRST_PAGE)
                scene.press(1)
                scene.open(entry = TWO, page = SECOND_PAGE)
                scene.change { layout -> layout.move(view = "#1", target = DockTarget.Window()) }
                val part = scene.parts.single().part
                scene.within(part = part, text = PRESSED).assertExists()
                scene.within(part = null, text = SECOND_PAGE).assertExists()
                scene.change { layout -> layout.attach(checkNotNull(part)) }
                scene.parts shouldHaveSize 0
                scene.within(part = null, text = PRESSED).assertExists()
            }
        }
    }

    context("the question of a leave guard") {
        test("appears once, in the window that shows the page") {
            studioTest { scene, bench ->
                scene.open(entry = "Open editor", page = EDITOR_PAGE)
                scene.open(entry = TWO, page = SECOND_PAGE)
                scene.change { layout -> layout.move(view = "#1", target = DockTarget.Window()) }
                val _ = bench.async { scene.workspace.close(listOf("#1")) }
                waitFor(STAY)
                onAllNodesWithText(STAY).assertCountEquals(1)
                onNodeWithText("Close this tab?").assertExists()
                onNodeWithText(STAY).performClick()
                waitForGone(STAY)
                scene.parts shouldHaveSize 1
                val _ = bench.async { scene.workspace.close(listOf("#1")) }
                waitFor("Leave")
                onNodeWithText("Leave").performClick()
                scene.until { scene.parts.isEmpty() }
                scene.groups shouldBe listOf(listOf("#2"))
            }
        }
    }

    context("a redirect") {
        test("covers the tabs of every window and gives them back as they were") {
            val locked = MutableStateFlow(false)
            studioTest(more = { redirectWhen(condition = locked, to = HomeRoute) }) { scene, _ ->
                scene.open(entry = ONE, page = FIRST_PAGE)
                scene.press(1)
                scene.open(entry = TWO, page = SECOND_PAGE)
                scene.change { layout -> layout.move(view = "#2", target = DockTarget.Window()) }
                locked.value = true
                waitForGone(PRESSED)
                onNodeWithText(SECOND_PAGE).assertDoesNotExist()
                onNodeWithText(HOME_PAGE).assertExists()
                locked.value = false
                waitFor(PRESSED)
                waitFor(SECOND_PAGE)
            }
        }
    }

    context("a navigation") {
        test("within a tab stays in it and moves the focus along") {
            studioTest { scene, bench ->
                scene.open(entry = ONE, page = FIRST_PAGE)
                val state = scene.workspace.state.value
                val view = checkNotNull(state.viewOf("#1"))
                val tab = checkNotNull(view.pages)
                val _ = bench.real { tab.navigate(Page, ServerRoute(id = 9)) {} }
                waitFor("Server page 9")
                waitForIdle()
                onNodeWithTag("$PRESS 9").assertIsFocused()
                scene.tab("Server 9").assertIsSelected()
                scene.groups shouldBe listOf(listOf("#1"))
            }
        }
    }
})
