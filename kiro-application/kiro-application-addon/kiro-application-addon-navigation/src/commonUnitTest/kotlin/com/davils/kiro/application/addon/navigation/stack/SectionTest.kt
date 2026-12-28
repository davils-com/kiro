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

package com.davils.kiro.application.addon.navigation.stack

import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.OverviewRoute
import com.davils.kiro.application.addon.navigation.fixture.Panel
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.TabsRoute
import com.davils.kiro.application.addon.navigation.fixture.Workspace
import com.davils.kiro.application.addon.navigation.fixture.bench
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.core.controller.NoController
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs

private fun PageRouter.routes(): List<Any> = stack.value.entries.map { entry -> entry.route }

class SectionTest : FunSpec({
    coroutineTestScope = true

    context("sections") {
        test("open each section with its start route in a stack of its own") {
            val fixture = Workspace()
            bench(fixture.tabs, fixture.overview, fixture.files) {
                router.setStack(HomeRoute, TabsRoute)
                val sections = checkNotNull(top.sections)
                sections.toString() shouldBe "SectionRouter(sections=2)"
                val (overview, files) = sections.sections
                overview.toString() shouldBe "Section(overview)"
                overview.start shouldBe OverviewRoute
                sections.selected.value shouldBeSameInstanceAs overview
                val pages = sections.pages(files)
                pages.routes() shouldBe listOf(FilesRoute)
                sections.select(files)
                sections.selected.value shouldBeSameInstanceAs files
                pages.navigate(ServerPage, ServerRoute(id = 1)).isSuccess shouldBe true
                pages.routes() shouldBe listOf(FilesRoute, ServerRoute(id = 1))
                depth shouldBe 2
                stack.entries.first().sections shouldBe null
            }
        }

        test("refuse a section of another entry") {
            val fixture = Workspace()
            val other = Workspace()
            bench(fixture.tabs, fixture.overview, fixture.files) {
                router.setStack(TabsRoute)
                val sections = checkNotNull(top.sections)
                val foreign = other.tabs.sections.first()
                shouldThrow<IllegalArgumentException> { sections.pages(foreign) }
                shouldThrow<IllegalArgumentException> { sections.select(foreign) }
            }
        }

        test("ask the leave guards of their entries and close with the entry") {
            val fixture = Workspace(door = Door(LeaveDecision.Stay))
            bench(fixture.tabs, fixture.overview, fixture.files) {
                router.setStack(HomeRoute, TabsRoute)
                val sections = checkNotNull(top.sections)
                val overview = sections.pages(sections.sections.first())
                val blocked = router.back().shouldBeInstanceOf<NavigationResult.Blocked>()
                blocked.entry.destination shouldBeSameInstanceAs fixture.overview
                fixture.door.decision.value = LeaveDecision.Leave
                router.back().isSuccess shouldBe true
                fixture.closers.calls.value shouldBe listOf(Workspace.FILES to LeaveReason.Back)
                overview.routes() shouldBe emptyList()
            }
        }

        test("fail the entry when a section fails") {
            val fixture = Workspace()
            val broken = screen<FilesRoute, Panel>(id = "broken", sample = FilesRoute) {
                controller { _ -> error("broken") }
            }
            val tabs = screen<TabsRoute, NoController>(id = "tabs", sample = TabsRoute) {
                sections {
                    section(fixture.overview, OverviewRoute)
                    section(broken, FilesRoute)
                }
            }
            bench(tabs, fixture.overview, broken) {
                router.setStack(HomeRoute)
                val failed = router.navigate(tabs, TabsRoute).shouldBeInstanceOf<NavigationResult.Failed>()
                failed.stage shouldBe NavigationStage.Controller
                depth shouldBe 1
            }
        }
    }
})
