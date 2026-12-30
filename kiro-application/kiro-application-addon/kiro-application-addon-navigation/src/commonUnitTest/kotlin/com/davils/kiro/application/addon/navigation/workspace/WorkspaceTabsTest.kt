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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.fixture.DialogRoute
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.Editor
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.editorsWith
import com.davils.kiro.application.addon.navigation.fixture.name
import com.davils.kiro.application.addon.navigation.fixture.office
import com.davils.kiro.application.addon.navigation.fixture.page
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.fixture.treeOf
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.menu
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.async

private val Side: MenuKey = MenuKey("side")

private fun dialogsWith(door: Door): Destination<DialogRoute, Editor> = screen(id = "dialogs", sample = DialogRoute) {
    presentation = Presentation.Dialog
    controller { _ -> Editor(door) }
}

class WorkspaceTabsTest : FunSpec({
    coroutineTestScope = true

    context("a page") {
        test("opens as a tab beside the start page, which shows again without a tab") {
            office {
                window.page?.route shouldBe HomeRoute
                server(1).isSuccess shouldBe true
                server(2).isSuccess shouldBe true

                groups shouldBe listOf(listOf("#1", "#2"))
                window.page?.route shouldBe ServerRoute(id = 2)
                window.name shouldBe "Server 2"
                workspace.home.page?.route shouldBe HomeRoute

                workspace.close(listOf("#1", "#2")) shouldBe true
                settle()
                groups shouldBe emptyList()
                window.page?.route shouldBe HomeRoute
            }
        }

        test("comes to the front instead of opening twice") {
            office {
                val _ = server(1)
                val _ = server(2)
                server(1).shouldBeInstanceOf<NavigationResult.Navigated>()

                groups shouldBe listOf(listOf("#1", "#2"))
                front.active shouldBe "#1"
            }
        }

        test("that is the start is shown by the start and needs no tab") {
            office {
                window.pages.navigate(HomeRoute).isSuccess shouldBe true
                groups shouldBe emptyList()
            }
        }

        test("opens beside the one in use on request") {
            office {
                val _ = server(1)
                workspace.open(ServerRoute(id = 2), isBeside = true).isSuccess shouldBe true
                groups shouldBe listOf(listOf("#1"), listOf("#2"))
                front.active shouldBe "#2"
                val _ = server(3)
                groups shouldBe listOf(listOf("#1"), listOf("#2", "#3"))
            }
        }

        test("nobody declares is not found") {
            office {
                window.pages.navigate(PROJECT) shouldBe NavigationResult.NotFound
                workspace.open(PROJECT) shouldBe NavigationResult.NotFound
                groups shouldBe emptyList()
            }
        }

        test("is refused once the workspace is full") {
            office {
                repeat(Limits.MAX_VIEWS) { index -> server(index.toLong()).isSuccess shouldBe true }
                server(Limits.MAX_VIEWS.toLong()) shouldBe NavigationResult.Denied(Denial.WORKSPACE_FULL)
                views.size shouldBe Limits.MAX_VIEWS
                desk.log.denied.value shouldBe listOf(Denial.WORKSPACE_FULL)
                server(0).isSuccess shouldBe true
            }
        }
    }

    context("the pages of a tab") {
        test("keep a history of their own") {
            val door = Door()
            office(dialogsWith(door)) {
                val _ = server(1)
                window.pages.navigate(DialogRoute).isSuccess shouldBe true
                depthOf("#1") shouldBe 2
                val _ = server(2)
                depthOf("#2") shouldBe 1
                window.pages.back() shouldBe NavigationResult.NoHistory

                workspace.change { layout -> layout.open("#1") } shouldBe true
                val stack = window.pages.stack.value
                stack.entries.size shouldBe 2
                window.pages.back().isSuccess shouldBe true
                depthOf("#1") shouldBe 1
                viewOf("#1").links shouldBe listOf(checkNotNull(RouteLink.parse("/servers/1").getOrNull()))
            }
        }

        test("go back to the first one when it is opened again from in front") {
            office(dialogsWith(Door())) {
                val _ = server(1)
                val _ = window.pages.navigate(DialogRoute)
                server(1).isSuccess shouldBe true
                depthOf("#1") shouldBe 1
                groups shouldBe listOf(listOf("#1"))
            }
        }
    }

    context("closing tabs") {
        test("asks each of them first and keeps all of them if one refuses") {
            val door = Door(LeaveDecision.Stay)
            val editors = editorsWith(door)
            office(editors) {
                val _ = server(1)
                window.pages.navigate(PROJECT).isSuccess shouldBe true
                workspace.close(listOf("#1", "#2")) shouldBe false
                groups shouldBe listOf(listOf("#1", "#2"))

                door.decision.value = LeaveDecision.Leave
                workspace.close(listOf("#1", "#2")) shouldBe true
                groups shouldBe emptyList()
                door.reasons shouldBe listOf(LeaveReason.CloseView, LeaveReason.CloseView)
                settle()
                val closed = desk.journal.closed.value
                closed.all { [_, reason] -> reason == LeaveReason.CloseView } shouldBe true
            }
        }

        test("brings a tab to the front that has a question") {
            val door = Door()
            office(editorsWith(door)) {
                val _ = window.pages.navigate(PROJECT)
                val _ = server(1)
                door.confirmation.value = window.pages.confirmation
                front.active shouldBe "#2"

                val closing = desk.scope.async { workspace.close(listOf("#1")) }
                scheduler.runCurrent()
                front.active shouldBe "#1"
                val confirmation = window.pages.confirmation
                confirmation.pending.value?.reason shouldBe LeaveReason.CloseView
                confirmation.confirm()
                closing.await() shouldBe true
                groups shouldBe listOf(listOf("#2"))
            }
        }
    }

    context("a menu") {
        test("opens tabs, brings them to the front and marks the one in front") {
            office {
                val menu = menu(Side) {
                    item(ServerRoute(id = 1))
                    item(ServerRoute(id = 2))
                }
                val tree = desk.treeOf(window, menu)

                fun items(): List<MenuNode.Item> = tree.nodes.value.filterIsInstance<MenuNode.Item>()

                items().map { item -> item.isActive } shouldBe listOf(false, false)
                tree.select(items().last()).isSuccess shouldBe true
                settle()
                items().last().isActive shouldBe true
                tree.selectBeside(items().first()).isSuccess shouldBe true
                groups shouldBe listOf(listOf("#1"), listOf("#2"))
                tree.select(items().last()).isSuccess shouldBe true
                settle()
                front.active shouldBe "#1"
                items().last().isActive shouldBe true
            }
        }
    }
})
