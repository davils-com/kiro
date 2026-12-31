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

import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.fixture.Access
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.MemoryWorkspace
import com.davils.kiro.application.addon.navigation.fixture.Notices
import com.davils.kiro.application.addon.navigation.fixture.OverviewRoute
import com.davils.kiro.application.addon.navigation.fixture.Problems
import com.davils.kiro.application.addon.navigation.fixture.codesOf
import com.davils.kiro.application.addon.navigation.fixture.office
import com.davils.kiro.application.addon.navigation.fixture.officeKind
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockTarget
import com.davils.kore.core.principal.principal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow

private const val PROBLEMS: String = "problems"
private const val ROLE: String = "problems.read"
private val KEPT: String = listOf(
    "kiro-workspace 1",
    "view problems",
    "home problems end",
    "panel problems end hidden",
).joinToString(separator = "\n")

private fun readable(): Destination<FilesRoute, NoController> = screen(id = PROBLEMS, sample = FilesRoute) {
    requires(ROLE)
    tool { edge = DockEdge.Bottom }
}

private fun lower(): Destination<FilesRoute, NoController> = screen(id = PROBLEMS, sample = FilesRoute) {
    tool {
        edge = DockEdge.Bottom
        edges = setOf(DockEdge.Bottom)
    }
}

class WorkspaceToolsTest : FunSpec({
    coroutineTestScope = true

    context("a tool window") {
        test("lies on its edge, open or closed as declared, and opens its page once it is shown") {
            office(Notices, Problems) {
                layout.panelOf(Notices.id)?.edge shouldBe DockEdge.End
                layout.panelOf(Notices.id)?.isOpen shouldBe false
                layout.panelOf(Problems.id)?.edge shouldBe DockEdge.Bottom
                layout.panelOf(Problems.id)?.isOpen shouldBe true
                viewOf(Problems.id).state.value.shouldBeInstanceOf<WorkspaceViewState.Open>()
                viewOf(Notices.id).state.value.shouldBeInstanceOf<WorkspaceViewState.Waiting>()
                viewOf(Notices.id).title.value.literal shouldBe Notices.id
                viewOf(Notices.id).tool shouldBe Notices.tool

                window.pages.navigate(OverviewRoute).isSuccess shouldBe true
                layout.panelOf(Notices.id)?.isOpen shouldBe true
                viewOf(Notices.id).state.value.shouldBeInstanceOf<WorkspaceViewState.Open>()
                groups shouldBe emptyList()
            }
        }

        test("becomes no tab, and goes back to its stripe instead of closing") {
            office(Notices) {
                val _ = server(1)
                val before = layout
                workspace.change { layout ->
                    layout.move(view = Notices.id, target = DockTarget.Tab())
                } shouldBe true
                layout shouldBe before
                val _ = popOut(Notices.id)
                groups shouldBe listOf(listOf("#1"), listOf(Notices.id))
                workspace.close(listOf(Notices.id)) shouldBe true
                groups shouldBe listOf(listOf("#1"))
                layout.panelOf(Notices.id)?.isOpen shouldBe false
            }
        }

        test("comes to the first edge there is") {
            val kind = officeKind { edges = setOf(DockEdge.End) }
            office(Problems, kind = kind) { layout.panelOf(Problems.id)?.edge shouldBe DockEdge.End }
        }

        test("lies only at the edges it may lie at, also after it was kept at another one") {
            val problems = lower()
            val store = MemoryWorkspace(KEPT)
            office(problems, kind = officeKind { store { _ -> store } }) {
                layout.panelOf(problems.id)?.edge shouldBe DockEdge.Bottom
                layout.panelOf(problems.id)?.isIconShown shouldBe false
                val before = layout
                workspace.change { layout ->
                    layout.move(view = problems.id, target = DockTarget.Stripe(DockEdge.End))
                } shouldBe true
                layout shouldBe before
                workspace.open(FilesRoute).isSuccess shouldBe true
                layout.panelOf(problems.id)?.isIconShown shouldBe true
            }
        }

        test("stays at the first edge there is where the workspace has none of its own") {
            val problems = lower()
            office(problems, kind = officeKind { edges = setOf(DockEdge.End) }) {
                layout.panelOf(problems.id)?.edge shouldBe DockEdge.End
                layout.limits shouldBe mapOf(problems.id to setOf(DockEdge.End))
            }
        }

        test("comes first to an edge it may lie at") {
            shouldThrow<IllegalArgumentException> {
                screen<FilesRoute, NoController>(id = PROBLEMS, sample = FilesRoute) {
                    tool { edges = setOf(DockEdge.Bottom) }
                }
            }
        }

        test("nobody may see is not offered, and comes back at its place") {
            val access = Access()
            val problems = readable()
            office(problems, options = DeskOptions(access = access)) {
                layout.views shouldBe emptyList()
                access.principal.value = principal(id = "ada") { roles(ROLE) }
                settle()
                layout.panelOf(problems.id)?.edge shouldBe DockEdge.Bottom
                workspace.change { layout ->
                    layout.move(view = problems.id, target = DockTarget.Stripe(DockEdge.Start))
                } shouldBe true

                access.principal.value = null
                settle()
                layout.views shouldBe emptyList()
                access.principal.value = principal(id = "ada") { roles(ROLE) }
                settle()
                layout.panelOf(problems.id)?.edge shouldBe DockEdge.Start
            }
        }

        test("that has just arrived opens before the window was told of it") {
            val gone = MutableStateFlow<Set<Destination<*, *>>>(setOf(Problems))
            office(Notices, Problems, options = DeskOptions(gone = gone)) {
                layout.panelOf(Problems.id).shouldBeNull()
                workspace.open(FilesRoute) shouldBe NavigationResult.NotFound
                gone.value = emptySet()
                workspace.open(FilesRoute).isSuccess shouldBe true
                val view = viewOf(Problems.id)
                view.state.value.shouldBeInstanceOf<WorkspaceViewState.Open>()
                window.withdraw()
                settle()
                viewOf(Problems.id) shouldBe view
                layout.panelOf(Problems.id)?.isOpen shouldBe true
            }
        }

        test("that is withdrawn leaves its stripe, and its window says so until it is back") {
            val gone = MutableStateFlow<Set<Destination<*, *>>>(emptySet())
            office(Notices, Problems, options = DeskOptions(gone = gone)) {
                val _ = popOut(Notices.id)
                settle()
                gone.value = setOf(Notices, Problems)
                window.withdraw()
                settle()
                layout.panelOf(Problems.id).shouldBeNull()
                groups shouldBe listOf(listOf(Notices.id))
                viewOf(Notices.id).state.value shouldBe WorkspaceViewState.Missing

                gone.value = emptySet()
                window.withdraw()
                settle()
                layout.panelOf(Problems.id)?.isOpen shouldBe true
                viewOf(Notices.id).state.value.shouldBeInstanceOf<WorkspaceViewState.Open>()
            }
        }
    }

    context("a destination") {
        test("is no tool window as a dialog") {
            codesOf {
                screen<OverviewRoute, NoController>(id = "dialog", sample = OverviewRoute) {
                    presentation = Presentation.Dialog
                    tool()
                }
            } shouldBe setOf(ViolationCodes.INVALID_PRESENTATION)
        }
    }
})
