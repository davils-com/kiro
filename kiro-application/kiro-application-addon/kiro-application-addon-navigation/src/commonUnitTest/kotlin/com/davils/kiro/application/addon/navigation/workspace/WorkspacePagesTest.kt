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
import com.davils.kiro.application.addon.navigation.fixture.Access
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.SearchRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.office
import com.davils.kiro.application.addon.navigation.fixture.page
import com.davils.kiro.application.addon.navigation.fixture.panelsOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageResult
import com.davils.kiro.application.addon.navigation.stack.ResultKey
import com.davils.kiro.application.addon.navigation.stack.resultKey
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.principal.principal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.async

private const val ANSWER: String = "answer"
private const val ALICE: String = "alice"
private const val ADMIN: String = "reports.admin"

private val PICKED: ResultKey<String> = resultKey(name = "picked")

class WorkspacePagesTest : FunSpec({
    coroutineTestScope = true

    context("the pages of a window with a workspace") {
        test("deliver what a page answers that was opened within the tab") {
            val panels = panelsOf()
            office(panels) {
                val _ = server(1)
                val picking = desk.scope.async { window.pages.navigateForResult(panels, PROJECT, key = PICKED) }
                settle()
                depthOf("#1") shouldBe 2
                val page = checkNotNull(window.page)
                val panel = checkNotNull(page.controllerOf(panels))
                panel.context.setResult(PICKED, ANSWER)
                window.pages.back().isSuccess shouldBe true
                picking.await() shouldBe PageResult.Delivered(ANSWER)
                groups shouldBe listOf(listOf("#1"))
            }
        }

        test("open several routes as one tab with a history") {
            office {
                window.pages.setStack(listOf(ServerRoute(id = 1), ServerRoute(id = 2))).isSuccess shouldBe true
                settle()
                groups shouldBe listOf(listOf("#1"))
                depthOf("#1") shouldBe 2
                window.page?.route shouldBe ServerRoute(id = 2)
                val stack = window.pages.stack.value
                window.pages.backTo(stack.entries.first().id).isSuccess shouldBe true
                window.page?.route shouldBe ServerRoute(id = 1)
                window.pages.forward().isSuccess shouldBe true
                window.page?.route shouldBe ServerRoute(id = 2)
            }
        }

        test("open beside through the workspace, and nothing nobody declares") {
            office {
                workspace.open(ServerRoute(id = 1)).isSuccess shouldBe true
                workspace.open(ServerRoute(id = 2), isBeside = true).isSuccess shouldBe true
                workspace.open(SearchRoute("a")) shouldBe NavigationResult.NotFound
                groups shouldBe listOf(listOf("#1"), listOf("#2"))
            }
        }

        test("that are taken from the user leave a tab that opens them again once they may be seen") {
            val reports = screen<ProjectRoute, NoController>(id = "reports", sample = PROJECT) { requires(ADMIN) }
            val access = Access(principal = principal(ALICE, ADMIN))
            office(reports, options = DeskOptions(access = access)) {
                window.pages.navigate(reports, PROJECT).isSuccess shouldBe true
                access.principal.value = principal(ALICE)
                settle()
                viewOf("#1").state.value.shouldBeInstanceOf<WorkspaceViewState.Refused>()
                access.principal.value = principal(ALICE, ADMIN)
                settle()
                window.page?.route shouldBe PROJECT
            }
        }

        test("open nothing for routes that are unknown, too many or none") {
            office {
                val pages = window.pages
                pages.setStack(listOf(ServerRoute(id = 1), SearchRoute("a"))) shouldBe NavigationResult.NotFound
                val many = List(Limits.MAX_STACK_DEPTH + 1) { index -> ServerRoute(id = index.toLong()) }
                pages.setStack(many) shouldBe NavigationResult.Denied(Denial.STACK_FULL)
                shouldThrow<IllegalArgumentException> { pages.setStack(emptyList()) }
                groups shouldBe emptyList()
            }
        }
    }
})
