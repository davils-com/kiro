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

package com.davils.kiro.application.addon.navigation.state

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.fixture.Access
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.Lock
import com.davils.kiro.application.addon.navigation.fixture.OverviewRoute
import com.davils.kiro.application.addon.navigation.fixture.Search
import com.davils.kiro.application.addon.navigation.fixture.SearchRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.conditionOf
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.fixture.snapshotsOf
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowInstances
import com.davils.kiro.application.addon.navigation.window.WindowMode
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.outcome.Outcome
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow

private const val NEWLINE: String = "\n"

private const val HEADER: String = "kiro-navigation 3"

private const val FOCUS: String = "focus 0"

private const val MAIN: String = "window main"

private const val ROOT: String = "link /"

private const val SERVER: String = "link /servers/3"

private const val SERVERS_ID: String = "servers"

private const val FOCUS_SECOND: String = "focus 1"

private const val SERVERS: String = "link /servers"

private fun textOf(vararg lines: String): String = lines.joinToString(separator = NEWLINE)

private fun WindowHandle.routes(): List<Route> = pages.stack.value.entries
    .map { entry -> entry.route }

private fun parsed(text: String): NavigationSnapshot =
    NavigationSnapshot.parse(text).shouldBeInstanceOf<Outcome.Success<NavigationSnapshot>>().value

class SnapshotsTest : FunSpec({
    coroutineTestScope = true

    context("a snapshot") {
        test("restores the windows, their stacks and the focus it captured") {
            val main = kindOf()
            val searches = kindOf(id = "searches") { destinations(Home, Search) }
            val text = MutableStateFlow("")
            desk(Search) {
                router.open(main, ServerRoute(id = 3))
                val second = router
                    .open(searches, SearchRoute(text = "a b", page = 2))
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                router.open(main)
                router.focus(second)
                text.value = snapshotsOf(main, searches).capture().text
            }
            text.value shouldBe textOf(
                HEADER,
                FOCUS_SECOND,
                MAIN,
                ROOT,
                SERVER,
                "window searches",
                ROOT,
                "link /search/a%20b?page=2",
                MAIN,
                ROOT,
            )
            desk(Search) {
                val restored = snapshotsOf(main, searches).restore(parsed(text.value))
                restored.map { window -> window.routes() } shouldBe listOf(
                    listOf(HomeRoute, ServerRoute(id = 3)),
                    listOf(HomeRoute, SearchRoute(text = "a b", page = 2)),
                    listOf(HomeRoute),
                )
                router.focused.value shouldBe restored[1]
                snapshotsOf(main).toString() shouldBe "Snapshots(windows=3)"
            }
        }

        test("keeps the geometry each window reported and opens a restored window with it") {
            val main = kindOf()
            val placed = WindowGeometry(x = 40, y = -20, width = 900, height = 700, mode = WindowMode.Maximized)
            val text = MutableStateFlow("")
            desk {
                val first = router.open(main).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val second = router.open(main).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                first.geometry.value shouldBe null
                router.reportGeometry(first, placed) shouldBe true
                first.geometry.value shouldBe placed
                text.value = snapshotsOf(main).capture().text
                router.close(second)
                router.reportGeometry(second, placed) shouldBe false
            }
            text.value shouldBe textOf(
                HEADER,
                FOCUS_SECOND,
                "place main maximized 40 -20 900 700",
                MAIN,
                "geometry maximized 40 -20 900 700",
                ROOT,
                MAIN,
                ROOT,
            )
            desk {
                val restored = snapshotsOf(main).restore(parsed(text.value))
                restored.map { window -> window.geometry.value } shouldBe listOf(placed, null)
            }
        }

        test("leaves the geometry of an open single window as it is") {
            val single = kindOf { instances = WindowInstances.Single }
            val placed = WindowGeometry(x = 1, y = 2, width = 3, height = 4)
            desk {
                val window = router.open(single).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val restored = snapshotsOf(single).restore(
                    parsed(textOf(HEADER, FOCUS, MAIN, "geometry floating 9 9 9 9", ROOT, SERVER)),
                )
                restored shouldBe listOf(window)
                window.geometry.value shouldBe null
                router.reportGeometry(window, placed) shouldBe true
                window.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 3))
            }
        }

        test("runs every guard again and cuts the stack where one refuses") {
            val gate = Gate()
            val guarded = screen<OverviewRoute, NoController>(id = SERVERS_ID, sample = OverviewRoute) { guard(gate) }
            val snapshot = parsed(textOf(HEADER, FOCUS, MAIN, ROOT, SERVERS, SERVER))
            desk(guarded) {
                gate.decision.value = GuardDecision.Deny(Denial.ROLE_REQUIRED)
                val restored = snapshotsOf(kindOf()).restore(snapshot)
                restored.single().routes() shouldBe listOf(HomeRoute)
                gate.kinds shouldBe listOf(NavigationKind.Restore)
            }
        }

        test("opens the start, then the fallback, when the first entry is refused") {
            val gate = Gate(GuardDecision.Deny(Denial.ROLE_REQUIRED))
            val guarded = screen<OverviewRoute, NoController>(id = SERVERS_ID, sample = OverviewRoute) { guard(gate) }
            val snapshot = parsed(textOf(HEADER, FOCUS, MAIN, SERVERS))
            desk(guarded) {
                val restored = snapshotsOf(kindOf()).restore(snapshot)
                restored.single().routes() shouldBe listOf(HomeRoute)
            }
            val fallback = checkNotNull(Lock.targetOf(FilesRoute))
            val start = screen<OverviewRoute, NoController>(id = SERVERS_ID, sample = OverviewRoute) { guard(gate) }
            desk(start, Lock, options = DeskOptions(access = Access(fallback = fallback))) {
                val kind = kindOf(id = "servers") { start(start) }
                val restored = snapshotsOf(kind).restore(
                    parsed(textOf(HEADER, FOCUS, "window servers", SERVERS)),
                )
                restored.single().routes() shouldBe listOf(FilesRoute)
            }
        }

        test("skips unknown kinds and cuts at unknown links") {
            val snapshot = parsed(
                textOf(HEADER, FOCUS_SECOND, "window gone", ROOT, MAIN, ROOT, "link /nowhere", SERVER),
            )
            desk {
                val restored = snapshotsOf(kindOf()).restore(snapshot)
                restored.single().routes() shouldBe listOf(HomeRoute)
                router.focused.value shouldBe restored.single()
            }
        }

        test("holds no entry of a reactive redirect") {
            val locked = MutableStateFlow(false)
            desk(Lock, options = DeskOptions(conditions = listOf(conditionOf(locked)))) {
                val window = router
                    .open(kindOf(), ServerRoute(id = 3))
                    .shouldBeInstanceOf<WindowOpenResult.Opened>()
                    .window
                locked.value = true
                testCoroutineScheduler.runCurrent()
                window.routes().last() shouldBe FilesRoute
                snapshotsOf(kindOf()).capture().text shouldBe textOf(HEADER, FOCUS, MAIN, ROOT, SERVER)
            }
        }

        test("stays within its bounds") {
            val long = "x".repeat(Limits.MAX_PARAMETER_LENGTH)
            desk(Search) {
                val main = kindOf()
                repeat(Limits.MAX_WINDOWS) {
                    val window = router.open(main).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                    repeat(Limits.MAX_STACK_DEPTH - 1) { index ->
                        window.pages.navigate(Search, SearchRoute(text = long, page = index))
                    }
                }
                val snapshot = snapshotsOf(main).capture()
                snapshot.text.length shouldBeLessThanOrEqual Limits.MAX_SNAPSHOT_BYTES
                parsed(snapshot.text).windows.size shouldBe snapshot.windows.size
            }
        }
    }
})
