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

package com.davils.kiro.application.addon.navigation.link

import com.davils.kiro.application.addon.navigation.fixture.Access
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.Help
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.LinkLog
import com.davils.kiro.application.addon.navigation.fixture.Lock
import com.davils.kiro.application.addon.navigation.fixture.OverviewRoute
import com.davils.kiro.application.addon.navigation.fixture.Search
import com.davils.kiro.application.addon.navigation.fixture.SearchRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.Servers
import com.davils.kiro.application.addon.navigation.fixture.conditionOf
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.linksOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.route.LinkRefusal
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.window.WindowInstances
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.identity.UuidV7
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow

private const val SECRET: String = "s3cr3t"

private const val WINDOWS: Int = 3

private const val SERVER: String = "/servers/3"

private fun WindowHandle.routes(): List<Route> = pages.stack.value.entries
    .map { entry -> entry.route }

class LinksTest : FunSpec({
    coroutineTestScope = true

    context("a link") {
        test("opens the stack of every prefix a destination matches in the focused window") {
            desk(Servers) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val links = linksOf(kindOf())
                val result = links.open(SERVER).shouldBeInstanceOf<LinkResult.Navigated>()
                result.window shouldBe window
                result.isSuccess shouldBe true
                window.routes() shouldBe listOf(HomeRoute, OverviewRoute, ServerRoute(id = 3))
                links.linkOf(window)?.text shouldBe SERVER
                val back = RouteLink.parse("/").getOrNull()
                links.open(checkNotNull(back)).isSuccess shouldBe true
                window.routes() shouldBe listOf(HomeRoute)
            }
        }

        test("prefers the destination with more literal segments") {
            desk(Search, Help) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val links = linksOf(kindOf())
                links.open("/search/help").isSuccess shouldBe true
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
                links.open("/search/helpers").isSuccess shouldBe true
                window.routes() shouldBe listOf(HomeRoute, SearchRoute(text = "helpers", page = null))
            }
        }

        test("refuses hostile text before any other work") {
            val log = LinkLog()
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val links = linksOf(kindOf(), observer = log)
                val hostile = listOf(
                    "/" + "a".repeat(3_000),
                    "/servers/%00",
                    "/servers/../admin",
                    "/a".repeat(40),
                    "https://example.com/servers/3",
                    "/servers/3#top",
                )
                val results = hostile.map { text -> links.open(text) }
                results.map { result -> (result as LinkResult.Rejected).refusal } shouldBe listOf(
                    LinkRefusal.TooLong,
                    LinkRefusal.ControlCharacter,
                    LinkRefusal.DotSegment,
                    LinkRefusal.TooManySegments,
                    LinkRefusal.NotAbsolute,
                    LinkRefusal.Fragment,
                )
                log.refusals.value.size shouldBe hostile.size
                window.routes() shouldBe listOf(HomeRoute)
                results.first().isSuccess shouldBe false
                results.first().toString() shouldBe "Rejected(TooLong)"
            }
        }

        test("opens the fallback when no destination matches") {
            val log = LinkLog()
            val fallback = checkNotNull(Lock.targetOf(FilesRoute))
            desk(Lock, options = DeskOptions(access = Access(fallback = fallback))) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                linksOf(kindOf(), observer = log).open("/nowhere/$SECRET").isSuccess shouldBe true
                window.routes() shouldBe listOf(HomeRoute, FilesRoute)
                log.unknown.value shouldBe 1
            }
            desk {
                val links = linksOf(kindOf(), observer = log)
                links.open("/nowhere") shouldBe LinkResult.NotFound
                LinkResult.NotFound.isSuccess shouldBe false
                links.open(SERVER, LinkTarget.Window(WindowId(UuidV7.random()))) shouldBe LinkResult.NotOpen
            }
        }

        test("opens a window when none is focused or the focused one may not show it") {
            desk(Search) {
                val main = kindOf { destinations(Home) }
                val searches = kindOf(id = "searches") { destinations(Home, Search) }
                val links = linksOf(main, searches)
                val first = links.open("/search/a").shouldBeInstanceOf<LinkResult.Opened>()
                first.isSuccess shouldBe true
                val window = first.window.shouldBeInstanceOf<WindowOpenResult.Opened>().window
                window.kind shouldBe searches
                window.routes() shouldBe listOf(HomeRoute, SearchRoute(text = "a", page = null))
                val home = links.open("/", LinkTarget.NewWindow).shouldBeInstanceOf<LinkResult.Opened>()
                val homeWindow = home.window.shouldBeInstanceOf<WindowOpenResult.Opened>().window
                homeWindow.kind shouldBe main
                links.open("/search/b").shouldBeInstanceOf<LinkResult.Opened>()
                windows.size shouldBe WINDOWS
                links.open("/search/c", LinkTarget.Window(window.id)).shouldBeInstanceOf<LinkResult.Navigated>()
                router.focused.value shouldBe window
                window.routes() shouldBe listOf(HomeRoute, SearchRoute(text = "c", page = null))
                links.open("/search/d", LinkTarget.Window(homeWindow.id)) shouldBe LinkResult.NotFound
                linksOf(main).open("/search/e", LinkTarget.NewWindow) shouldBe LinkResult.NotFound
            }
        }

        test("replaces the stack of the window of a kind with a single instance") {
            desk {
                val main = kindOf { instances = WindowInstances.Single }
                val links = linksOf(main)
                val window = router.open(main).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val result = links.open(SERVER, LinkTarget.NewWindow).shouldBeInstanceOf<LinkResult.Opened>()
                val focused = result.window.shouldBeInstanceOf<WindowOpenResult.Focused>()
                focused.window shouldBe window
                window.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 3))
            }
        }

        test("runs the route guards with the kind of a link") {
            val gate = Gate()
            val guarded = screen<OverviewRoute, NoController>(id = "servers", sample = OverviewRoute) { guard(gate) }
            desk(guarded) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val links = linksOf(kindOf())
                links.open(SERVER).isSuccess shouldBe true
                gate.kinds shouldBe listOf(NavigationKind.Link)
                gate.decision.value = GuardDecision.Deny(Denial.ROLE_REQUIRED)
                val denied = links.open("/servers/4").shouldBeInstanceOf<LinkResult.Navigated>()
                denied.navigation.shouldBeInstanceOf<NavigationResult.Denied>()
                denied.isSuccess shouldBe false
                window.routes() shouldBe listOf(HomeRoute, OverviewRoute, ServerRoute(id = 3))
            }
        }

        test("of a window is the page a reactive redirect covers") {
            val locked = MutableStateFlow(false)
            desk(Lock, options = DeskOptions(conditions = listOf(conditionOf(locked)))) {
                val window = router
                    .open(kindOf(), ServerRoute(id = 3))
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                val links = linksOf(kindOf())
                locked.value = true
                testCoroutineScheduler.runCurrent()
                window.routes().last() shouldBe FilesRoute
                links.linkOf(window)?.text shouldBe SERVER
                router.close(window)
                links.linkOf(window) shouldBe null
            }
        }

        test("shows nothing of its text") {
            desk(Search) {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val links = linksOf(kindOf())
                val result = links.open("/search/$SECRET")
                val text = listOf(result, LinkTarget.Focused, LinkTarget.NewWindow, LinkTarget.Window(window.id), links)
                    .joinToString()
                text shouldNotContain SECRET
                LinkTarget.Window(window.id) shouldBe LinkTarget.Window(window.id)
                LinkTarget.Window(window.id).hashCode() shouldBe window.id.hashCode()
                val link = checkNotNull(RouteLink.parse("/search/$SECRET").getOrNull())
                links.open(link, LinkTarget.Focused).toString() shouldBe
                    "Navigated(${window.id}, Navigated(search))"
            }
        }
    }
})
