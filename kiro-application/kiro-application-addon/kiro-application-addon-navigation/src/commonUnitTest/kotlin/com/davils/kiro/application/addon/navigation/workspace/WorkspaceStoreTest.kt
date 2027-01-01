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

import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.FREE
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.MemoryWorkspace
import com.davils.kiro.application.addon.navigation.fixture.Notices
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.Problems
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.name
import com.davils.kiro.application.addon.navigation.fixture.office
import com.davils.kiro.application.addon.navigation.fixture.officeKind
import com.davils.kiro.application.addon.navigation.fixture.page
import com.davils.kiro.application.addon.navigation.fixture.projectsGuardedBy
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.workspace.internal.record.ViewRecord
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow

private val PLACE: WindowGeometry = WindowGeometry(x = 40, y = 20, width = 700, height = 500)

private val LOCKED: Denial = Denial("projects.locked")

private const val MANY: Int = 10
private const val PAGES: Int = 4
private val BROKEN: WorkspaceRecord = WorkspaceRecord(views = listOf(ViewRecord(id = "no view")))
private val SHARED: String = listOf(
    "kiro-workspace 1",
    "view #1",
    "link /servers/1",
    "view #2",
    "link /servers/2",
    "view #3",
    "link /servers/3",
    "home notices end",
    "main",
    "group #1 #1 notices",
    "window",
    "group #2 #3 #2",
).joinToString(separator = "\n")

private fun kindWith(store: WorkspaceStore): WindowKind<NoController> = officeKind { store { _ -> store } }

private suspend fun recordOfOffice(): WorkspaceRecord {
    val store = MemoryWorkspace()
    office(Notices, Problems, kind = kindWith(store)) {
        val _ = server(1)
        val _ = server(2)
        val _ = server(3)
        val _ = desk.router.reportGeometry(popOut("#2"), PLACE)
        val _ = workspace.change { layout ->
            layout.move(view = Problems.id, target = DockTarget.Stripe(DockEdge.Start))
        }
        settle()
    }
    return checkNotNull(store.record.value)
}

class WorkspaceStoreTest : FunSpec({
    coroutineTestScope = true

    context("a workspace") {
        test("comes back with its tabs, tool windows and windows, and opens only what is shown") {
            val store = MemoryWorkspace(recordOfOffice())
            office(Notices, Problems, kind = kindWith(store)) {
                groups shouldBe listOf(listOf("#1", "#3"), listOf("#2"))
                layout.panelOf(Problems.id)?.edge shouldBe DockEdge.Start
                layout.panelOf(Notices.id)?.edge shouldBe DockEdge.End
                parts.single().geometry.value shouldBe PLACE
                desk.router.focused.value shouldBe window
                parts.single().name shouldBe "Server 2"

                viewOf("#3").state.value.shouldBeInstanceOf<WorkspaceViewState.Open>()
                viewOf("#1").state.value.shouldBeInstanceOf<WorkspaceViewState.Waiting>()
                viewOf("#1").name shouldBe "Server 1"
                store.saves.value shouldBe 0

                workspace.change { layout -> layout.open("#1") } shouldBe true
                settle()
                window.page?.route shouldBe ServerRoute(id = 1)
                val _ = server(4)
                groups.first() shouldBe listOf("#1", "#4", "#3")
            }
        }

        test("that was kept under other rules follows its own, without losing a view") {
            val store = MemoryWorkspace(SHARED)
            office(Notices, kind = kindWith(store)) {
                groups shouldBe listOf(listOf("#1", "#3"), listOf("#2"))
                layout.panelOf(Notices.id)?.edge shouldBe DockEdge.End
                window.page?.route shouldBe ServerRoute(id = 1)
                parts.single().page?.route shouldBe ServerRoute(id = 2)
            }
            val free = officeKind {
                rules = FREE
                store { _ -> MemoryWorkspace(SHARED) }
            }
            office(Notices, kind = free) {
                groups shouldBe listOf(listOf("#1", Notices.id), listOf("#3", "#2"))
            }
        }

        test("moves its tool windows to an edge it still has") {
            val store = MemoryWorkspace(recordOfOffice())
            val kind = officeKind {
                edges = setOf(DockEdge.Bottom)
                store { _ -> store }
            }
            office(Notices, Problems, kind = kind) {
                layout.panelOf(Problems.id)?.edge shouldBe DockEdge.Bottom
                layout.panelOf(Notices.id)?.edge shouldBe DockEdge.Bottom
                groups shouldBe listOf(listOf("#1", "#3"), listOf("#2"))
            }
        }

        test("is saved shortly after a change and once more when it closes") {
            val store = MemoryWorkspace()
            office(kind = kindWith(store)) {
                val before = store.saves.value
                repeat(MANY) { index -> server(index.toLong()).isSuccess shouldBe true }
                store.saves.value shouldBe before
                settle()
                store.saves.value shouldBe before + 1
                val saved = store.record.value

                val _ = server(20)
                desk.router.close(window) shouldBe WindowCloseResult.Closed
                store.saves.value shouldBe before + 2
                store.record.value shouldNotBe saved
                settle()
                store.saves.value shouldBe before + 2
            }
        }

        test("keeps a page of a missing plugin and opens it once the plugin is there") {
            val gone = MutableStateFlow<Set<Destination<*, *>>>(setOf(ServerPage))
            val store = MemoryWorkspace(recordOfOffice())
            office(Notices, Problems, kind = kindWith(store), options = DeskOptions(gone = gone)) {
                viewOf("#3").state.value shouldBe WorkspaceViewState.Missing
                viewOf("#3").name shouldBe "Server 3"
                workspace.change { layout -> layout.open("#1") } shouldBe true
                settle()
                viewOf("#1").state.value shouldBe WorkspaceViewState.Missing
                store.links shouldBe PAGES

                gone.value = emptySet()
                window.withdraw()
                settle()
                viewOf("#1").state.value.shouldBeInstanceOf<WorkspaceViewState.Open>()
                viewOf("#3").state.value.shouldBeInstanceOf<WorkspaceViewState.Waiting>()
            }
        }
    }

    context("a record that is broken") {
        test("is told to the store, and the workspace starts empty") {
            val store = MemoryWorkspace(BROKEN)
            office(Notices, kind = kindWith(store)) {
                store.refused.value shouldBe listOf(BROKEN)
                desk.log.refusals.value shouldBe listOf(SnapshotRefusal.InvalidKind)
                groups shouldBe emptyList()
                layout.panelOf(Notices.id)?.edge shouldBe DockEdge.End
                store.record.value shouldNotBe BROKEN
            }
        }

        test("is never replaced if it could not be put aside") {
            val store = MemoryWorkspace(BROKEN)
            store.failure.value = IllegalStateException("disk")
            office(kind = kindWith(store)) {
                store.failure.value = null
                val _ = server(1)
                settle()
                store.record.value shouldBe BROKEN
                desk.log.failures.value shouldBe listOf("workspace-load")
            }
        }
    }

    context("a store that fails") {
        test("to put a broken record aside is told, and it stays") {
            val store = MemoryWorkspace(BROKEN)
            store.refusing.value = IllegalStateException("disk")
            office(kind = kindWith(store)) {
                val _ = server(1)
                settle()
                store.record.value shouldBe BROKEN
                desk.log.failures.value shouldBe listOf("workspace-refused")
            }
        }

        test("to save is told and tried again with the next change") {
            val store = MemoryWorkspace()
            office(kind = kindWith(store)) {
                store.failure.value = IllegalStateException("disk")
                val _ = server(1)
                settle()
                desk.log.failures.value shouldBe listOf("workspace-save")
                store.failure.value = null
                val _ = server(2)
                settle()
                store.links shouldBe 2
            }
        }

        test("to be made keeps the window open") {
            val kind = officeKind { store { _ -> error("no store") } }
            office(kind = kind) {
                server(1).isSuccess shouldBe true
                desk.journal.contained.value.size shouldBe 1
            }
        }
    }

    context("a view") {
        test("that is refused says why, and opens once it may") {
            val gate = Gate()
            val projects = projectsGuardedBy(gate)
            val store = MemoryWorkspace()
            office(projects, kind = kindWith(store)) {
                window.pages.navigate(projects, PROJECT).isSuccess shouldBe true
                desk.router.close(window) shouldBe WindowCloseResult.Closed
            }
            gate.decision.value = GuardDecision.Deny(LOCKED)
            office(projects, kind = kindWith(store)) {
                val refused = viewOf("#1").state.value.shouldBeInstanceOf<WorkspaceViewState.Refused>()
                refused.result shouldBe NavigationResult.Denied(LOCKED)
                workspace.reload("#1") shouldBe NavigationResult.Denied(LOCKED)
                gate.decision.value = GuardDecision.Allow
                workspace.reload("#1").isSuccess shouldBe true
                window.page?.route shouldBe PROJECT
                workspace.reload("#1") shouldBe NavigationResult.NotFound
            }
        }

        test("that waits says why it is refused once it is asked for") {
            val gate = Gate()
            val projects = projectsGuardedBy(gate)
            val store = MemoryWorkspace()
            office(projects, kind = kindWith(store)) {
                window.pages.navigate(projects, PROJECT).isSuccess shouldBe true
                server(1).isSuccess shouldBe true
                desk.router.close(window) shouldBe WindowCloseResult.Closed
            }
            office(projects, kind = kindWith(store)) {
                viewOf("#1").state.value.shouldBeInstanceOf<WorkspaceViewState.Waiting>()
                gate.decision.value = GuardDecision.Deny(LOCKED)
                window.pages.navigate(projects, PROJECT) shouldBe NavigationResult.Denied(LOCKED)
                gate.decision.value = GuardDecision.Allow
                window.pages.navigate(projects, PROJECT).isSuccess shouldBe true
                window.page?.route shouldBe PROJECT
                groups shouldBe listOf(listOf("#1", "#2"))
            }
        }

        test("that failed is drawn again once, and opened anew the second time") {
            office {
                val _ = server(1)
                val entry = window.page
                workspace.fail("#1") shouldBe true
                workspace.fail("#1") shouldBe false
                viewOf("#1").state.value.shouldBeInstanceOf<WorkspaceViewState.Failed>()
                window.page.shouldBeNull()

                workspace.reload("#1").isSuccess shouldBe true
                window.page shouldBe entry
                workspace.fail("#1") shouldBe true
                workspace.reload("#1").isSuccess shouldBe true
                window.page?.route shouldBe ServerRoute(id = 1)
                window.page shouldNotBe entry
            }
        }
    }
})
