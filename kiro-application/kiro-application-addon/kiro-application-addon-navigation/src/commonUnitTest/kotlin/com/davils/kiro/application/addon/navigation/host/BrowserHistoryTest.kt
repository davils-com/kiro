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

package com.davils.kiro.application.addon.navigation.host

import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.FakeBrowser
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.Visit
import com.davils.kiro.application.addon.navigation.fixture.awaiting
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.editorsWith
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.linksOf
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.host.internal.BrowserHistory
import com.davils.kiro.application.addon.navigation.host.internal.HistoryEvent
import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch

private const val SERVER: String = "/servers/3"

private const val BASE: String = "/console"

private const val TWO: String = "/servers/2"

private const val SEVEN: String = "/servers/7"

private const val FIVE: String = "$BASE/servers/5"

private const val ROOT: String = "$BASE/"

private const val STEPS: Int = 3

private suspend fun WindowHandle.replace(route: ServerRoute): Boolean =
    pages.navigate(ServerPage, route) { launch = Launch.Replace }.isSuccess

class BrowserHistoryTest : FunSpec({
    coroutineTestScope = true

    context("the history of the browser") {
        test("opens the address it starts with and marks its entry") {
            browsing(SERVER) {
                browser.awaitVisits(Visit(marker = 0, url = SERVER))
                window.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 3))
                browser.position.value shouldBe 0
            }
        }

        test("keeps the start page and its address when the address it starts with is no link") {
            browsing("/nowhere") {
                browser.awaitVisits(Visit(marker = 0, url = "/"))
                window.routes() shouldBe listOf(HomeRoute)
            }
        }

        test("pushes a new page and goes back and forward with the buttons of the browser") {
            browsing("/") {
                browser.awaitVisits(Visit(marker = 0, url = "/"))
                val _ = window.pages.navigate(ServerPage, ServerRoute(id = 4)) {}
                browser.awaitVisits(Visit(marker = 0, url = "/"), Visit(marker = 1, url = "/servers/4"))
                browser.back()
                window.pages.stack.awaiting { stack -> stack.entries.size == 1 }
                browser.position.value shouldBe 0
                browser.forward()
                window.pages.stack.awaiting { stack -> stack.top?.route == ServerRoute(id = 4) }
                browser.awaitVisits(Visit(marker = 0, url = "/"), Visit(marker = 1, url = "/servers/4"))
                browser.position.value shouldBe 1
            }
        }

        test("follows a step back of the application with the history instead of a new entry") {
            browsing("/") {
                browser.awaitVisits(Visit(marker = 0, url = "/"))
                val pages = window.pages
                for (id in 1..STEPS) {
                    val _ = pages.navigate(ServerPage, ServerRoute(id = id.toLong())) {}
                    browser.position.awaiting { found -> found == id }
                }
                val _ = pages.back()
                browser.position.awaiting { found -> found == 2 }
                val entries = pages.stack.value.entries
                val home = entries.first()
                val _ = pages.backTo(home.id)
                browser.position.awaiting { found -> found == 0 }
                val _ = pages.navigate(ServerPage, ServerRoute(id = 5)) {}
                browser.awaitVisits(Visit(marker = 0, url = "/"), Visit(marker = 1, url = "/servers/5"))
            }
        }

        test("goes on when the browser does not move") {
            browsing("/") {
                browser.awaitVisits(Visit(marker = 0, url = "/"))
                val pages = window.pages
                val _ = pages.navigate(ServerPage, ServerRoute(id = 1)) {}
                browser.position.awaiting { found -> found == 1 }
                browser.stuck.value = true
                val _ = pages.back()
                browser.awaitStep("/")
                browser.stuck.value = false
                val _ = pages.navigate(ServerPage, ServerRoute(id = 2)) {}
                browser.awaitStep(TWO)
            }
        }

        test("adds the pages it could not write once the browser takes changes again") {
            browsing("/") {
                browser.awaitVisits(Visit(marker = 0, url = "/"))
                val pages = window.pages
                browser.capacity.value = 0
                for (id in 1..2) {
                    pages.navigate(ServerPage, ServerRoute(id = id.toLong())).isSuccess shouldBe true
                    testCoroutineScheduler.runCurrent()
                }
                browser.visits.value shouldBe listOf(Visit(marker = 0, url = "/"))
                window.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 1), ServerRoute(id = 2))
                browser.capacity.value = Int.MAX_VALUE
                browser.awaitVisits(
                    Visit(marker = 0, url = "/"),
                    Visit(marker = 1, url = "/servers/1"),
                    Visit(marker = 2, url = TWO),
                )
                browser.back()
                window.pages.stack.awaiting { stack -> stack.top?.route == ServerRoute(id = 1) }
            }
        }

        test("writes the last address of quick changes once the browser takes changes again") {
            browsing(SERVER) {
                browser.awaitVisits(Visit(marker = 0, url = SERVER))
                browser.capacity.value = STEPS
                for (id in 1..STEPS * 2) {
                    window.replace(ServerRoute(id = id.toLong())) shouldBe true
                    testCoroutineScheduler.runCurrent()
                }
                browser.visits.value shouldBe listOf(Visit(marker = 0, url = "/servers/$STEPS"))
                browser.capacity.value = Int.MAX_VALUE
                browser.awaitVisits(Visit(marker = 0, url = "/servers/${STEPS * 2}"))
            }
        }

        test("leads back to the page whose address the browser shows, also after a refusal") {
            browsing(SERVER) {
                browser.awaitVisits(Visit(marker = 0, url = SERVER))
                browser.capacity.value = 0
                window.replace(ServerRoute(id = 9)) shouldBe true
                testCoroutineScheduler.runCurrent()
                browser.capacity.value = Int.MAX_VALUE
                browser.arrive(SEVEN)
                window.pages.stack.awaiting { stack -> stack.top?.route == ServerRoute(id = 7) }
                browser.back()
                window.pages.stack.awaiting { stack -> stack.top?.route == ServerRoute(id = 3) }
                browser.visit.url shouldBe SERVER
            }
        }

        test("steps back once the browser takes changes again") {
            browsing("/") {
                browser.awaitVisits(Visit(marker = 0, url = "/"))
                val _ = window.pages.navigate(ServerPage, ServerRoute(id = 1)) {}
                browser.position.awaiting { found -> found == 1 }
                browser.capacity.value = 0
                window.pages.back().isSuccess shouldBe true
                testCoroutineScheduler.runCurrent()
                browser.position.value shouldBe 1
                browser.capacity.value = Int.MAX_VALUE
                browser.position.awaiting { found -> found == 0 }
            }
        }

        test("gives every page an entry of its own when several are opened before the history follows") {
            browsing("/") {
                browser.awaitVisits(Visit(marker = 0, url = "/"))
                val pages = window.pages
                history.hold()
                val _ = pages.navigate(ServerPage, ServerRoute(id = 1)) {}
                val _ = pages.navigate(ServerPage, ServerRoute(id = 2)) {}
                history.release()
                browser.awaitVisits(
                    Visit(marker = 0, url = "/"),
                    Visit(marker = 1, url = "/servers/1"),
                    Visit(marker = 2, url = TWO),
                )
                browser.back()
                window.pages.stack.awaiting { stack -> stack.top?.route == ServerRoute(id = 1) }
                browser.position.value shouldBe 1
            }
        }

        test("writes no address into another entry when the browser steps back twice before the first step is done") {
            browsing("/") {
                browser.awaitVisits(Visit(marker = 0, url = "/"))
                val pages = window.pages
                for (id in 1..2) {
                    val _ = pages.navigate(ServerPage, ServerRoute(id = id.toLong())) {}
                    browser.position.awaiting { found -> found == id }
                }
                val written = browser.visits.value
                browser.back()
                browser.back()
                window.pages.stack.awaiting { stack -> stack.entries.size == 1 }
                browser.position.value shouldBe 0
                browser.visits.value shouldBe written
                browser.forward()
                browser.forward()
                window.pages.stack.awaiting { stack -> stack.top?.route == ServerRoute(id = 2) }
                browser.visits.value shouldBe written
            }
        }

        test("returns to the page the guard keeps when the browser steps back twice and the guard refuses") {
            val door = Door(LeaveDecision.Stay)
            val editors = editorsWith(door)
            browsing("/", editors) {
                browser.awaitVisits(Visit(marker = 0, url = "/"))
                val _ = window.pages.navigate(ServerPage, ServerRoute(id = 1)) {}
                browser.position.awaiting { found -> found == 1 }
                val _ = window.pages.navigate(editors, PROJECT) {}
                browser.position.awaiting { found -> found == 2 }
                val written = browser.visits.value
                browser.back()
                browser.back()
                door.requests.awaiting { found -> found.size == 2 }
                browser.position.awaiting { found -> found == 2 }
                window.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 1), PROJECT)
                browser.visits.value shouldBe written
            }
        }

        test("restores the address when a leave guard refuses the step back") {
            val door = Door(LeaveDecision.Stay)
            val editors = editorsWith(door)
            browsing("/", editors) {
                browser.awaitVisits(Visit(marker = 0, url = "/"))
                val _ = window.pages.navigate(editors, PROJECT) {}
                browser.position.awaiting { found -> found == 1 }
                browser.back()
                door.requests.awaiting { found -> found.isNotEmpty() }
                browser.position.awaiting { found -> found == 1 }
                window.routes() shouldBe listOf(HomeRoute, PROJECT)
                door.decision.value = LeaveDecision.Leave
                browser.back()
                window.pages.stack.awaiting { stack -> stack.entries.size == 1 }
                browser.position.value shouldBe 0
            }
        }

        test("replaces the address when a link replaces the page") {
            browsing(SERVER) {
                browser.awaitVisits(Visit(marker = 0, url = SERVER))
                val links = desk.linksOf(kindOf())
                links.open(text = "/servers/9", target = LinkTarget.Window(window.id)).isSuccess shouldBe true
                browser.awaitVisits(Visit(marker = 0, url = "/servers/9"))
            }
        }

        test("opens an address the browser arrives at without an entry of its own and refuses one that is no link") {
            browsing("/") {
                browser.awaitVisits(Visit(marker = 0, url = "/"))
                browser.arrive(SEVEN)
                browser.awaitVisits(Visit(marker = 0, url = "/"), Visit(marker = 1, url = SEVEN))
                window.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 7))
                browser.arrive("/nowhere")
                browser.position.awaiting { found -> found == 1 }
                window.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 7))
                browser.arrive(SEVEN)
                browser.awaitVisits(
                    Visit(marker = 0, url = "/"),
                    Visit(marker = 1, url = SEVEN),
                    Visit(marker = 2, url = SEVEN),
                )
            }
        }

        test("continues the marks of a reloaded page under its base path and opens the entries it does not know") {
            browsing(FIVE, marker = 2, basePath = BASE) {
                window.pages.stack.awaiting { stack -> stack.top?.route == ServerRoute(id = 5) }
                browser.awaitVisits(Visit(marker = 2, url = FIVE))
                browser.visits.value = listOf(Visit(marker = 1, url = BASE), browser.visit)
                browser.position.value = 1
                browser.back()
                browser.awaitVisits(Visit(marker = 1, url = ROOT), Visit(marker = 2, url = FIVE))
                window.routes() shouldBe listOf(HomeRoute)
                browser.visits.value = browser.visits.value + Visit(marker = 4, url = "$BASE/servers/6")
                browser.move(2)
                window.pages.stack.awaiting { stack -> stack.top?.route == ServerRoute(id = 6) }
                browser.awaitVisits(
                    Visit(marker = 1, url = ROOT),
                    Visit(marker = 2, url = FIVE),
                    Visit(marker = 4, url = "$BASE/servers/6"),
                )
            }
        }

        test("leaves an address outside its base path as it is") {
            browsing("/elsewhere", basePath = BASE) {
                browser.awaitVisits(Visit(marker = 0, url = ROOT))
                window.routes() shouldBe listOf(HomeRoute)
            }
        }

        test("keeps the address of the browser for a window whose links it does not know") {
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                desk {
                    val browser = FakeBrowser(url = SERVER)
                    val history = BrowserHistory(
                        links = linksOf(kindOf()),
                        window = window,
                        browser = browser,
                        basePath = "",
                    )
                    val job = scope.launch { history.run() }
                    browser.awaitVisits(Visit(marker = 0, url = SERVER))
                    val _ = window.pages.navigate(ServerPage, ServerRoute(id = 4)) {}
                    browser.awaitVisits(Visit(marker = 0, url = SERVER), Visit(marker = 1, url = SERVER))
                    browser.arrive(SEVEN)
                    browser.position.awaiting { found -> found == 1 }
                    window.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 4))
                    job.cancelAndJoin()
                }
            }
        }

        test("names only the window and its position") {
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val browser = FakeBrowser(url = "/servers/123456")
                val history = BrowserHistory(
                    links = linksOf(kindOf()),
                    window = window,
                    browser = browser,
                    basePath = "",
                )
                history.toString() shouldBe "BrowserHistory(${window.id}, position=0)"
                history.toString() shouldNotContain "123456"
                HistoryEvent.Changed.toString() shouldBe "Changed"
                HistoryEvent.Retried.toString() shouldBe "Retried"
                HistoryEvent.Popped(marker = 1).toString() shouldBe "Popped(1)"
                HistoryEvent.Popped(marker = null).toString() shouldBe "Popped(none)"
            }
        }
    }
})
