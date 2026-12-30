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

import com.davils.kaddon.testing.RecordingLogger
import com.davils.kaddon.testing.RecordingTracer
import com.davils.kaddon.testing.recorderOf
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.addon.navigation.fixture.BrokenCondition
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.Lock
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.Search
import com.davils.kiro.application.addon.navigation.fixture.SearchRoute
import com.davils.kiro.application.addon.navigation.fixture.TabsRoute
import com.davils.kiro.application.addon.navigation.fixture.awaiting
import com.davils.kiro.application.addon.navigation.fixture.hosted
import com.davils.kiro.application.addon.navigation.fixture.officeKind
import com.davils.kiro.application.addon.navigation.fixture.panelsOf
import com.davils.kiro.application.addon.navigation.fixture.router
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.link.LinkResult
import com.davils.kiro.application.addon.navigation.route.LinkRefusal
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.window.LastWindowPolicy
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.addon.navigation.workspace.ViewChange
import com.davils.kiro.application.core.controller.NoController
import com.davils.konfetti.testing.EventRecorder
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.principal.principal
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val SECRET: String = "s3cr3t"
private const val FIRST_VIEW: String = "#1"

private val LOCKED: Denial = Denial("servers.locked")

private suspend fun EventRecorder<NavigationEvent>.awaitPayloads(
    predicate: (List<NavigationEvent>) -> Boolean,
): List<NavigationEvent> {
    val _ = withTimeoutOrNull(5.seconds) { while (!predicate(payloads)) delay(10.milliseconds) }
    return payloads
}

class NavigationTelemetryTest : FunSpec({
    context("the telemetry of the navigation") {
        test("reports events, meters, spans and logs that show nothing of a route or a link") {
            hosted { scope ->
                val tracer = RecordingTracer()
                val logger = RecordingLogger()
                val locked = MutableStateFlow(false)
                val principal = MutableStateFlow(principal("alice", "admin"))
                val denied = screen<ProjectRoute, NoController>(id = "denied", sample = PROJECT) {
                    guard { _ -> GuardDecision.Deny(LOCKED) }
                }
                val admins = screen<TabsRoute, NoController>(
                    id = "admins",
                    sample = TabsRoute,
                ) { requires("admin") }
                val main = windowKind<NoController>(id = "main") {
                    start(Home)
                    onLastClosed = LastWindowPolicy.KeepRunning
                }
                val host = testHost(scope) {
                    this.logger = logger
                    telemetry { this.tracer = tracer }
                    install(Navigation) {
                        windows(main)
                        destinations(Home, Search, Lock, denied, admins)
                        principal(principal)
                        redirectWhen(locked, FilesRoute)
                    }
                }
                val events = recorderOf(scope, host.events, NavigationEvent.TOPIC)
                host.start().failureOrNull() shouldBe null
                val router = host.router
                val window = router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                val search = SearchRoute(text = SECRET, page = null)
                window.pages.navigate(Search, search).isSuccess shouldBe true
                window.pages.navigate(denied, PROJECT) shouldBe
                    NavigationResult.Denied(
                        LOCKED,
                    )
                window.pages.navigate(admins, TabsRoute).isSuccess shouldBe
                    true
                principal.value = principal("alice")
                window.pages.stack.awaiting { stack -> stack.top?.destination == Search }
                router.links.open("/$SECRET%00").isSuccess shouldBe false
                router.links.open("/nowhere/$SECRET") shouldBe LinkResult.NotFound
                locked.value = true
                window.pages.stack.awaiting { stack -> stack.top?.route == FilesRoute }
                locked.value = false
                window.pages.stack.awaiting { stack -> stack.top?.destination == Search }
                router.windows.close(window)
                val expected = listOf(
                    NavigationEvent.WindowOpened(window = window.id, kind = "main"),
                    NavigationEvent.Navigated(
                        window = window.id,
                        destination = "search",
                        kind = NavigationKind.Navigate,
                    ),
                    NavigationEvent.Denied(window = window.id, destination = "denied", denial = LOCKED),
                    NavigationEvent.Revoked(window = window.id, entries = 1),
                    NavigationEvent.LinkRejected(LinkRefusal.ControlCharacter),
                    NavigationEvent.ConditionEntered(window = window.id, destination = "lock"),
                    NavigationEvent.ConditionLeft(window = window.id, destination = "lock"),
                    NavigationEvent.WindowClosed(window = window.id, kind = "main", reason = LeaveReason.CloseWindow),
                )
                val recorded = events.awaitPayloads { payloads -> payloads.containsAll(expected) }
                recorded shouldContainAll expected
                val spans = tracer.spans.filter { span -> span.operation == "kiro.navigation.navigate" }
                spans.map { span -> span.attributes["kiro.navigation.destination"] } shouldContainAll listOf("search")
                tracer.spans.any { span -> span.operation == "kiro.navigation.window" } shouldBe true
                val families = host.meters
                    .snapshot()
                    .families
                    .map { family -> family.descriptor.name.toString() }
                families shouldContainAll listOf(
                    "kiro.navigation.requests",
                    "kiro.navigation.guard.duration",
                    "kiro.navigation.windows.open",
                    "kiro.navigation.stack.depth",
                )
                val _ = host.stop()
                val text = recorded.joinToString() +
                    tracer.spans.joinToString { span -> span.attributes.toString() } +
                    logger.records.joinToString { record -> record.message + record.fields }
                text shouldNotContain SECRET
                logger.records.map { record -> record.message } shouldContainAll listOf(
                    "A window opened",
                    "A navigation was denied",
                    "A link was refused",
                    "Entries were revoked",
                    "A reactive redirect began",
                )
            }
        }

        test("logs a close handler and a redirect condition that fail with the class of the failure only") {
            hosted { scope ->
                val logger = RecordingLogger()
                val panels = panelsOf { panel -> panel.context.onClose { _ -> error(SECRET) } }
                val broken = BrokenCondition(SECRET)
                val main = windowKind<NoController>(id = "main") {
                    start(Home)
                    onLastClosed = LastWindowPolicy.KeepRunning
                }
                val host = testHost(scope) {
                    this.logger = logger
                    install(Navigation) {
                        windows(main)
                        destinations(Home, panels, Lock)
                        redirectWhen(broken, FilesRoute)
                    }
                }
                host.start().failureOrNull() shouldBe null
                val window = host.router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                window.pages.navigate(panels, PROJECT).isSuccess shouldBe true
                window.pages.back().isSuccess shouldBe true
                val messages = listOf("The close of an entry failed", "The condition of a reactive redirect failed")
                val _ = withTimeoutOrNull(5.seconds) {
                    while (!logger.records.map { record -> record.message }.containsAll(messages)) {
                        delay(10.milliseconds)
                    }
                }
                val _ = host.stop()
                logger.records.map { record -> record.message } shouldContainAll messages
                logger.records.joinToString { record -> record.message + record.fields } shouldNotContain SECRET
            }
        }

        test("names how a request ended that opened something else or nothing") {
            hosted { scope ->
                val tracer = RecordingTracer()
                val moved = screen<ProjectRoute, NoController>(id = "moved", sample = PROJECT) {
                    guard { _ -> GuardDecision.Redirect(SearchRoute(text = SECRET, page = null)) }
                }
                val broken = screen<TabsRoute, NoController>(id = "broken", sample = TabsRoute) {
                    guard { _ -> error(SECRET) }
                }
                val main = windowKind<NoController>(id = "main") { start(Home) }
                val host = testHost(scope) {
                    telemetry { this.tracer = tracer }
                    install(Navigation) {
                        windows(main)
                        destinations(Home, Search, moved, broken)
                    }
                }
                val events = recorderOf(scope, host.events, NavigationEvent.TOPIC)
                host.start().failureOrNull() shouldBe null
                val window = host.router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                window.pages.back() shouldBe NavigationResult.NoHistory
                window.pages.navigate(broken, TabsRoute).isSuccess shouldBe false
                window.pages.navigate(moved, PROJECT).isSuccess shouldBe true
                val redirected =
                    NavigationEvent.Redirected(window = window.id, from = "moved", destination = Search.id)
                events.awaitPayloads { payloads -> redirected in payloads } shouldContainAll listOf(redirected)
                val _ = host.stop()
                val results = tracer.spans.map { span -> "${span.attributes["kiro.navigation.result"]}" }
                results shouldContainAll listOf("navigated", "redirected")
                tracer.spans.joinToString { span -> "${span.attributes}" } shouldNotContain SECRET
            }
        }

        test("tells what happens to the views of a workspace and nothing of what they show") {
            hosted { scope ->
                val logger = RecordingLogger()
                val host = testHost(scope) {
                    this.logger = logger
                    install(Navigation) {
                        windows(officeKind())
                        destinations(Home, Search)
                    }
                }
                val events = recorderOf(scope, host.events, NavigationEvent.TOPIC)
                host.start().failureOrNull() shouldBe null
                val window = host.router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                val workspace = checkNotNull(window.workspace)
                workspace.open(SearchRoute(text = SECRET, page = null)).isSuccess shouldBe true
                workspace.fail(FIRST_VIEW) shouldBe true
                val expected = listOf(ViewChange.Opened, ViewChange.Failed).map { change ->
                    NavigationEvent.ViewChanged(window = window.id, destination = Search.id, change = change)
                }
                val recorded = events.awaitPayloads { payloads -> payloads.containsAll(expected) }
                recorded shouldContainAll expected
                val _ = host.stop()
                val changes = logger.records.filter { record -> record.message == "A view of a workspace changed" }
                val text = changes.joinToString { record -> "${record.level} ${record.fields}" }
                text shouldContain ViewChange.Opened.name
                text shouldContain FIRST_VIEW
                val warned = changes.filter { record -> record.level == LogLevel.Warn }
                warned.joinToString { record -> "${record.fields}" } shouldContain ViewChange.Failed.name
                text shouldNotContain SECRET
            }
        }

        test("logs that the application runs without a window when the first one is refused") {
            hosted { scope ->
                val logger = RecordingLogger()
                val closed = screen<ProjectRoute, NoController>(id = "closed", sample = PROJECT) {
                    guard { _ -> GuardDecision.Deny(LOCKED) }
                }
                val main = windowKind<NoController>(id = "main") { start(closed, PROJECT) }
                val host = testHost(scope) {
                    this.logger = logger
                    install(Navigation) {
                        windows(main)
                        destinations(closed)
                    }
                }
                val _ = host.start()
                val message = "The first window did not open, the application runs without a window"
                val _ = withTimeoutOrNull(5.seconds) {
                    while (logger.records.none { record -> record.message == message }) delay(10.milliseconds)
                }
                host.router.windows.windows.value shouldBe emptyList()
                val _ = host.stop()
                logger.records.map { record -> record.message } shouldContainAll listOf(message)
            }
        }
    }
})
