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

package com.davils.kiro.application.addon.navigation

import com.davils.kaddon.core.HostState
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.addon.navigation.fixture.BrokenBadge
import com.davils.kiro.application.addon.navigation.fixture.BrokenCondition
import com.davils.kiro.application.addon.navigation.fixture.BrokenPlatform
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.Editor
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.Lock
import com.davils.kiro.application.addon.navigation.fixture.MemoryStore
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.awaiting
import com.davils.kiro.application.addon.navigation.fixture.editorsWith
import com.davils.kiro.application.addon.navigation.fixture.failureScene
import com.davils.kiro.application.addon.navigation.fixture.hosted
import com.davils.kiro.application.addon.navigation.fixture.panelsOf
import com.davils.kiro.application.addon.navigation.fixture.projectsGuardedBy
import com.davils.kiro.application.addon.navigation.fixture.router
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.menuKey
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.window.LastWindowPolicy
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.knot.failure.failures
import com.davils.knot.shutdown.ShutdownReason
import com.davils.knot.shutdown.shutdown
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.awaitCancellation
import kotlin.time.Duration.Companion.milliseconds

private const val SECRET: String = "s3cr3t"

private const val BROKEN_ID: String = "broken"

private const val UNTITLED_ID: String = "untitled"

private const val FAILING_ACTION: String = "app.fail"

private val Sidebar: MenuKey = menuKey("sidebar")

private val Main: WindowKind<NoController> = windowKind(id = "main") {
    start(Home)
    menus(Sidebar)
    onLastClosed = LastWindowPolicy.KeepRunning
}

class NavigationFailureTest : FunSpec({
    context("code of the application that fails in the navigation") {
        test("is logged and reported when a route guard throws, and the navigation is refused") {
            val guarded = projectsGuardedBy({ _ -> error(SECRET) })
            failureScene(Main, { destinations(Home, guarded) }) {
                window.pages.navigate(guarded, PROJECT).isSuccess shouldBe false
                awaitReport("navigation \"route-guard\"")
                calls() shouldContain "route-guard"
            }
        }

        test("is logged with its timeout and not reported when a route guard hangs") {
            val guarded = projectsGuardedBy({ _ -> awaitCancellation() })
            failureScene(Main, {
                destinations(Home, guarded)
                timeouts { guard = 20.milliseconds }
            }) {
                window.pages.navigate(guarded, PROJECT).isSuccess shouldBe false
                causes() shouldBe listOf("timeout")
                reported.value shouldBe emptyList()
            }
        }

        test("is logged and reported when a leave guard throws or hangs, and the page stays open") {
            val door = Door()
            val editors = editorsWith(door)
            failureScene(Main, {
                destinations(Home, editors)
                timeouts { leave = 20.milliseconds }
            }) {
                window.pages.navigate(editors, PROJECT).isSuccess shouldBe true
                door.failure.value = IllegalStateException(SECRET)
                window.pages.back().isSuccess shouldBe false
                awaitReport("navigation \"leave-guard\"")
                door.failure.value = null
                door.pause.value = 500.milliseconds
                window.pages.back().isSuccess shouldBe false
                calls() shouldBe listOf("leave-guard", "leave-guard")
            }
        }

        test("is logged and reported when the controller of a window throws") {
            val broken = windowKind<Editor>(id = BROKEN_ID) {
                start(Home)
                controller { _ -> error(SECRET) }
            }
            val configure: NavigationBuilder.() -> Unit = {
                windows(broken)
                destinations(Home)
            }
            failureScene(Main, configure) {
                val windows = host.router.windows
                windows.open(broken).shouldBeInstanceOf<WindowOpenResult.Refused>()
                awaitReport("navigation \"controller\"")
                calls() shouldContain "controller"
            }
        }

        test("is logged and reported when a controller throws") {
            val broken = screen<ProjectRoute, NoController>(id = BROKEN_ID, sample = PROJECT) {
                controller { _ -> error(SECRET) }
            }
            failureScene(Main, { destinations(Home, broken) }) {
                window.pages.navigate(broken, PROJECT).isSuccess shouldBe false
                awaitReport("navigation \"controller\"")
                calls() shouldContain "controller"
            }
        }

        test("is reported without a record when a title throws, and the id of the destination is shown") {
            val untitled: Destination<ProjectRoute, NoController> =
                screen(id = UNTITLED_ID, sample = PROJECT) { title { _ -> error(SECRET) } }
            failureScene(Main, {
                destinations(Home, untitled)
                menu(Sidebar) { item(route = PROJECT) }
            }) {
                window.pages.navigate(untitled, PROJECT).isSuccess shouldBe true
                window.title.awaiting { title -> title.literal == UNTITLED_ID }.literal shouldBe UNTITLED_ID
                val tree = checkNotNull(host.router.menuOf(window, Sidebar))
                val item = tree.nodes.value.single()
                item.shouldBeInstanceOf<MenuNode.Item>().label.literal shouldBe UNTITLED_ID
                awaitReport("navigation \"title\"")
                calls() shouldNotContain "title"
            }
        }

        test("is reported without a record when a badge throws, and the item shows none") {
            failureScene(Main, {
                destinations(Home)
                menu(Sidebar) { item(destination = Home, badge = BrokenBadge(SECRET)) }
            }) {
                val tree = checkNotNull(host.router.menuOf(window, Sidebar))
                val item = tree.nodes.value.single()
                item.shouldBeInstanceOf<MenuNode.Item>().badge shouldBe null
                awaitReport("navigation \"badge\"")
                calls() shouldNotContain "badge"
            }
        }

        test("is logged and reported when a menu action throws") {
            failureScene(Main, {
                destinations(Home)
                menu(Sidebar) { action(id = FAILING_ACTION, label = "Fail") { _ -> error(SECRET) } }
            }) {
                val tree = checkNotNull(host.router.menuOf(window, Sidebar))
                val action = tree.nodes.value.single()
                tree.run(action.shouldBeInstanceOf<MenuNode.Action>()) shouldBe false
                awaitReport("navigation \"menu-action\"")
                calls() shouldContain "menu-action"
            }
        }

        test("is logged and reported when the platform cannot open an external link") {
            failureScene(Main, {
                destinations(Home)
                platform = BrokenPlatform(SECRET)
            }) {
                host.router.windows.open(Main) shouldBe WindowOpenResult.Unsupported
                awaitReport("navigation \"external-link\"")
                calls() shouldContain "external-link"
            }
        }

        test("is reported when a close handler, a redirect condition or the snapshot store throws") {
            val panels = panelsOf { panel -> panel.context.onClose { _ -> error(SECRET) } }
            failureScene(Main, {
                destinations(Home, panels, Lock)
                redirectWhen(BrokenCondition(SECRET), FilesRoute)
                snapshots(MemoryStore(failure = IllegalStateException(SECRET)))
            }) {
                window.pages.navigate(panels, PROJECT).isSuccess shouldBe true
                window.pages.back().isSuccess shouldBe true
                awaitReport("navigation \"close-handler\"")
                awaitReport("navigation \"condition\"")
                awaitReport("navigation \"store-load\"")
            }
        }

        test("shuts the host down when the failure is classified as fatal") {
            hosted { scope ->
                val stopping = shutdown(scope) { name = "navigation" }
                val guarded = projectsGuardedBy({ _ -> error(SECRET) })
                val classified = failures(scope) {
                    this.shutdown = stopping
                    classify { fatal<IllegalStateException>() }
                }
                classified.use { handler ->
                    val host = testHost(scope) {
                        shutdown = stopping
                        telemetry { failures = handler }
                        install(Navigation) {
                            windows(Main)
                            destinations(Home, guarded)
                        }
                    }
                    host.start().failureOrNull() shouldBe null
                    val windows = host.router.windows.windows
                        .awaiting { found -> found.isNotEmpty() }
                    val pages = windows.first().pages
                    pages.navigate(guarded, PROJECT).isSuccess shouldBe false
                    val report = stopping.awaitTermination()
                    report.reason.shouldBeInstanceOf<ShutdownReason.FatalError>()
                    host.state.value shouldBe HostState.Stopped
                }
            }
        }
    }
})
