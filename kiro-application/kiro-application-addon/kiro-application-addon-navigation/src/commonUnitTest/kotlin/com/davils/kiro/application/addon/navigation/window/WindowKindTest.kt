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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.fixture.DialogRoute
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.OverviewRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.TabsRoute
import com.davils.kiro.application.addon.navigation.fixture.codesOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.core.controller.NoController
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs

private val DIALOG: Destination<DialogRoute, NoController> = screen(id = "dialog", sample = DialogRoute) {
    presentation = Presentation.Dialog
}

class WindowKindTest : FunSpec({
    context("a window kind") {
        test("keeps its description") {
            val overview = screen<OverviewRoute, NoController>(id = "overview", sample = OverviewRoute)
            val tabs = screen<TabsRoute, NoController>(id = "tabs", sample = TabsRoute) {
                sections { section(overview, OverviewRoute) }
            }
            val kind = windowKind<NoController>(id = "projects.window") {
                start(Home)
                destinations(Home, tabs)
                instances = WindowInstances.Single
                onLastClosed = LastWindowPolicy.KeepRunning
            }
            kind.id shouldBe "projects.window"
            kind.start shouldBeSameInstanceAs Home
            kind.destinations shouldBe setOf(Home, tabs)
            kind.instances shouldBe WindowInstances.Single
            kind.onLastClosed shouldBe LastWindowPolicy.KeepRunning
            kind.allows(overview) shouldBe true
            kind.allows(ServerPage) shouldBe false
            kind.startTarget()?.route shouldBe HomeRoute
            kind.toString() shouldBe "WindowKind(projects.window)"
        }

        test("starts with a route of its own or none for a destination with parameters") {
            val second = windowKind<NoController>(id = "servers") { start(ServerPage, ServerRoute(id = 2)) }
            second.startTarget()?.route shouldBe ServerRoute(id = 2)
            windowKind<NoController>(id = "servers") { start(ServerPage) }.startTarget() shouldBe null
            val defaults = windowKind<NoController>(id = "main") { start(Home) }
            defaults.instances shouldBe WindowInstances.Multiple
            defaults.onLastClosed shouldBe LastWindowPolicy.Exit
            defaults.allows(ServerPage) shouldBe true
        }

        test("starts without a route when its destination cannot make one without parameters") {
            val broken = screen<FilesRoute, NoController>(id = "files", sample = FilesRoute) {
                decode { error("broken") }
            }
            windowKind<NoController>(id = "files") { start(broken) }.startTarget() shouldBe null
        }

        test("is refused when it breaks a rule") {
            codesOf { windowKind<NoController>(id = "Main") { start(Home) } } shouldBe setOf(ViolationCodes.INVALID_ID)
            codesOf { windowKind<NoController>(id = "main") {} } shouldBe setOf(ViolationCodes.MISSING_START)
            codesOf {
                windowKind<NoController>(id = "main") { start(DIALOG) }
            } shouldBe setOf(ViolationCodes.INVALID_PRESENTATION)
            val locked = screen<FilesRoute, NoController>(id = "locked", sample = FilesRoute) { requires("admin") }
            codesOf {
                windowKind<NoController>(id = "main") { start(locked) }
            } shouldBe setOf(ViolationCodes.START_REQUIRES_ROLE)
            codesOf {
                windowKind<NoController>(id = "main") {
                    start(Home)
                    destinations(ServerPage)
                }
            } shouldBe setOf(ViolationCodes.START_NOT_ALLOWED)
            val many = (0..Limits.MAX_DESTINATIONS).map { index ->
                screen<FilesRoute, NoController>(id = "files.n$index", sample = FilesRoute)
            }
            codesOf {
                windowKind<NoController>(id = "main") {
                    start(Home)
                    destinations(Home)
                    many.forEach { found -> destinations(found) }
                }
            } shouldBe setOf(ViolationCodes.TOO_MANY)
        }
    }
})
