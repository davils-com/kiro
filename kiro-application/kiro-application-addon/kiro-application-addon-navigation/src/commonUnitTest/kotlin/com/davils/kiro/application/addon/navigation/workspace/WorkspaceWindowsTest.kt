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

package com.davils.kiro.application.addon.navigation.workspace

import androidx.compose.runtime.snapshots.Snapshot
import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.FREE
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.MemoryWorkspace
import com.davils.kiro.application.addon.navigation.fixture.Notices
import com.davils.kiro.application.addon.navigation.fixture.OverviewRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.Problems
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.SinglePlatform
import com.davils.kiro.application.addon.navigation.fixture.editorsWith
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.name
import com.davils.kiro.application.addon.navigation.fixture.office
import com.davils.kiro.application.addon.navigation.fixture.officeKind
import com.davils.kiro.application.addon.navigation.fixture.page
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.window.WindowClosing
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowMode
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.WindowState
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockPlace
import com.davils.kiro.ui.components.docking.layout.DockRules
import com.davils.kiro.ui.components.docking.layout.DockTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private val PLACE: WindowGeometry = WindowGeometry(x = 40, y = 20, width = 700, height = 500)

class WorkspaceWindowsTest : FunSpec({
    coroutineTestScope = true

    context("a workspace that opens while a window is drawn") {
        test("can be read by the frame that began before it was there") {
            val frame = Snapshot.takeSnapshot()
            office {
                val dock = workspace.dock
                frame.enter { dock.dragged } shouldBe null
                frame.dispose()
            }
        }
    }

    context("a tab that is taken out") {
        test("gets a window of its own that belongs to the first one and is in front") {
            office {
                val _ = server(1)
                val _ = server(2)
                val entry = window.page
                val part = popOut("#2")

                desk.windows shouldBe listOf(window, part)
                desk.router.focused.value shouldBe part
                part.parent shouldBe window.id
                part.kind shouldBe window.kind
                part.workspace shouldBe window.workspace
                part.name shouldBe "Server 2"
                part.page shouldBe entry
                window.page?.route shouldBe ServerRoute(id = 1)
                desk.log.opened.value shouldBe listOf(window, part)
            }
        }

        test("stays alone in its window, and what opens from there becomes a tab of the first one") {
            office {
                val _ = server(1)
                val part = popOut("#1")
                part.pages.navigate(HomeRoute).isSuccess shouldBe true
                groups shouldBe listOf(listOf("#1"))
                part.pages.navigate(ServerRoute(id = 2)).isSuccess shouldBe true
                groups shouldBe listOf(listOf("#2"), listOf("#1"))
                desk.router.focused.value shouldBe window
                part.page?.route shouldBe ServerRoute(id = 1)
                workspace.open(route = ServerRoute(id = 1)).isSuccess shouldBe true
                desk.router.focused.value shouldBe part
                workspace.open(route = ServerRoute(id = 3), isBeside = true).isSuccess shouldBe true
                groups shouldBe listOf(listOf("#2"), listOf("#3"), listOf("#1"))
                workspace.change { found -> found.ruled(FREE) } shouldBe true
                layout.rules shouldBe DockRules()
            }
        }

        test("opens further tabs in its own window where the rules allow it") {
            office(kind = officeKind { rules = FREE }) {
                val _ = server(1)
                val part = popOut("#1")
                window.page?.route shouldBe HomeRoute
                part.pages.navigate(ServerRoute(id = 2)).isSuccess shouldBe true
                groups shouldBe listOf(listOf("#1", "#2"))
                window.pages.navigate(ServerRoute(id = 1)).isSuccess shouldBe true
                desk.router.focused.value shouldBe part
                window.pages.navigate(ServerRoute(id = 3)).isSuccess shouldBe true
                desk.router.focused.value shouldBe window
                groups shouldBe listOf(listOf("#3"), listOf("#1", "#2"))
            }
        }

        test("comes back without closing its page") {
            office {
                val _ = server(1)
                val part = popOut("#1")
                val entry = part.page
                val id = checkNotNull(part.part)
                workspace.change { layout -> layout.attach(id) } shouldBe true

                desk.windows shouldBe listOf(window)
                desk.router.focused.value shouldBe window
                part.state.value shouldBe WindowState.Closed
                window.page shouldBe entry
                desk.journal.closed.value shouldBe emptyList()
            }
        }

        test("closes with its window after its guard agreed") {
            val door = Door(LeaveDecision.Stay)
            office(Notices, editorsWith(door), kind = officeKind { rules = FREE }) {
                val _ = window.pages.navigate(PROJECT)
                val part = popOut("#1")
                workspace.change { layout ->
                    val group = layout.groupOf("#1")?.id
                    layout.move(view = Notices.id, target = DockTarget.Tab(group))
                } shouldBe true
                settle()
                part.page?.route shouldBe OverviewRoute

                desk.router.close(part).shouldBeInstanceOf<WindowCloseResult.Refused>()
                part.state.value shouldBe WindowState.Open
                door.decision.value = LeaveDecision.Leave
                desk.router.close(part) shouldBe WindowCloseResult.Closed
                desk.windows shouldBe listOf(window)
                groups shouldBe emptyList()
                layout.panelOf(Notices.id)?.edge shouldBe DockEdge.End
                door.reasons shouldBe listOf(LeaveReason.CloseWindow, LeaveReason.CloseWindow)
            }
        }
    }

    context("the owner") {
        test("closes with its windows once every page agreed") {
            val door = Door(LeaveDecision.Stay)
            office(editorsWith(door)) {
                val _ = window.pages.navigate(PROJECT)
                val part = popOut("#1")
                desk.router.close(window).shouldBeInstanceOf<WindowCloseResult.Refused>()
                desk.windows shouldBe listOf(window, part)
                part.state.value shouldBe WindowState.Open

                door.decision.value = LeaveDecision.Leave
                desk.router.close(window) shouldBe WindowCloseResult.Closed
                desk.windows shouldBe emptyList()
                part.state.value shouldBe WindowState.Closed
                desk.exits.value shouldBe 1
            }
        }

        test("takes along what was opened from a window of its own, also after that one is gone") {
            val dialog = kindOf(id = "dialog")
            val kind = kindOf {
                closing = WindowClosing.Children
                workspace()
            }
            office(kind = kind, options = DeskOptions(main = kind)) {
                val _ = server(1)
                val part = popOut("#1")
                val opened = desk.router.open(dialog)
                val child = opened.shouldBeInstanceOf<WindowOpenResult.Opened>().window
                child.parent shouldBe part.id
                desk.router.close(part) shouldBe WindowCloseResult.Closed
                desk.windows shouldBe listOf(window, child)
                desk.router.close(window) shouldBe WindowCloseResult.Closed
                desk.windows shouldBe emptyList()
            }
        }
    }

    context("the place of a window") {
        test("is kept in the layout") {
            office {
                val _ = server(1)
                val part = popOut("#1")
                part.geometry.value.shouldBeNull()
                desk.router.reportGeometry(part, PLACE) shouldBe true
                val maximized = WindowGeometry(x = 1, y = 2, width = 3, height = 4, mode = WindowMode.Maximized)
                layout.windowOf("#1")?.place shouldBe DockPlace(x = 40, y = 20, width = 700, height = 500)
                desk.router.reportGeometry(part, maximized) shouldBe true
                layout.windowOf("#1")?.place?.isMaximized shouldBe true
                part.geometry.value shouldBe maximized
            }
        }

        test("is where a tab was dropped, in the size of the kind") {
            val kind = officeKind {
                windowWidth = PLACE.width
                windowHeight = PLACE.height
            }
            office(kind = kind) {
                val _ = server(1)
                val target = DockTarget.Window(DockPlace(x = PLACE.x, y = PLACE.y))
                workspace.change { layout -> layout.move(view = "#1", target = target) } shouldBe true
                parts.single().geometry.value shouldBe PLACE
            }
        }
    }

    context("a window more than there may be") {
        test("is not opened and the tab stays") {
            office {
                repeat(Limits.MAX_WINDOWS) { index -> server(index.toLong()).isSuccess shouldBe true }
                repeat(Limits.MAX_WINDOWS - 1) { index ->
                    val _ = popOut("#${index + 1}")
                }
                desk.windows.size shouldBe Limits.MAX_WINDOWS
                val last = "#${Limits.MAX_WINDOWS}"
                workspace.change { layout -> layout.move(view = last, target = DockTarget.Window()) } shouldBe false
                desk.windows.size shouldBe Limits.MAX_WINDOWS
                layout.windowOf(last).shouldBeNull()
                desk.log.denied.value shouldBe listOf(Denial.TOO_MANY_WINDOWS)
            }
        }

        test("is every one where the kind keeps its views together, also a saved one") {
            val text = listOf(
                "kiro-workspace 1",
                "view #1",
                "link /servers/1",
                "window 10 20 300 400 floating",
                "group #1 #1",
            ).joinToString(separator = "\n")
            val kind = officeKind {
                isDetachable = false
                store { _ -> MemoryWorkspace(text) }
            }
            office(kind = kind) {
                groups shouldBe listOf(listOf("#1"))
                parts.shouldBeEmpty()
                val target = DockTarget.Window()
                workspace.change { layout -> layout.move(view = "#1", target = target) } shouldBe false
                parts.shouldBeEmpty()
            }
        }

        test("is every one where the platform has a single window") {
            office(options = DeskOptions(platform = SinglePlatform)) {
                val _ = server(1)
                workspace.dock.isDetachable shouldBe false
                workspace.change { layout -> layout.move(view = "#1", target = DockTarget.Window()) } shouldBe false
                desk.windows shouldBe listOf(window)
            }
        }
    }

    context("a change") {
        test("that would lose or invent a view is not taken") {
            office(Problems) {
                val _ = server(1)
                workspace.change { layout -> layout.remove("#1") } shouldBe false
                workspace.change { layout -> layout.settle(view = "other", edge = DockEdge.End) } shouldBe false
                views.map { view -> view.id }.toSet() shouldBe setOf("#1", Problems.id)
            }
        }
    }
})
