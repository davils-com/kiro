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
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.addon.navigation.fixture.Breakage
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.auditorOf
import com.davils.kiro.application.addon.navigation.fixture.awaiting
import com.davils.kiro.application.addon.navigation.fixture.breakerOf
import com.davils.kiro.application.addon.navigation.fixture.denierOf
import com.davils.kiro.application.addon.navigation.fixture.hosted
import com.davils.kiro.application.addon.navigation.fixture.router
import com.davils.kiro.application.addon.navigation.fixture.watcherOf
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.internal.PipelineFailure
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.addon.navigation.window.LastWindowPolicy
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.time.Duration.Companion.milliseconds

private val AUDITED: Denial = Denial("servers.audited")

private const val SERVERS: String = "servers.detail"

private const val SPARE: String = "spare"

private val Main = windowKind<NoController>(id = "main") {
    start(Home)
    onLastClosed = LastWindowPolicy.KeepRunning
}

private val Spare = windowKind<NoController>(id = SPARE) { start(Home) }

class NavigationPipelineTest : FunSpec({
    context("the pipelines of the navigation") {
        test("are seen by an auditing addon after every navigation and window") {
            hosted { scope ->
                val seen = MutableStateFlow<List<String>>(emptyList())
                val host = testHost(scope) {
                    install(Navigation) {
                        windows(Main)
                        destinations(Home, ServerPage)
                    }
                    install(auditorOf(seen))
                }
                host.start().failureOrNull() shouldBe null
                val window = host.router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                window.pages.navigate(ServerPage, ServerRoute(id = 1)).isSuccess shouldBe true
                seen.value shouldBe listOf(
                    "home:Navigated(home)",
                    "main:true",
                    "servers.detail:Navigated(servers.detail)",
                )
                val _ = host.stop()
            }
        }

        test("deny what an intercepting addon denies") {
            hosted { scope ->
                val seen = MutableStateFlow<List<String>>(emptyList())
                val host = testHost(scope) {
                    install(Navigation) {
                        windows(Main, Spare)
                        destinations(Home, ServerPage)
                    }
                    install(denierOf(names = setOf(SERVERS, SPARE), denial = AUDITED))
                    install(watcherOf(seen))
                }
                host.start().failureOrNull() shouldBe null
                val router = host.router
                val window = router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                window.pages.navigate(ServerPage, ServerRoute(id = 1)) shouldBe NavigationResult.Denied(AUDITED)
                router.windows
                    .open(Spare)
                    .shouldBeInstanceOf<WindowOpenResult.Denied>()
                    .denial shouldBe AUDITED
                seen.value shouldBe listOf(
                    "NavigationExchange(denial=, isSettled=true)",
                    "WindowExchange(denial=, isSettled=true)",
                    "NavigationExchange(denial=${AUDITED.code}, isSettled=false)",
                    "WindowExchange(denial=${AUDITED.code}, isSettled=false)",
                )
                val _ = host.stop()
            }
        }

        test("end with a timeout, a failure or a denial when an interceptor hangs, fails or finishes") {
            val expected = mapOf(
                Breakage.Hang to NavigationResult.TimedOut(NavigationStage.Pipeline),
                Breakage.Finish to NavigationResult.Denied(Denial.INTERCEPTED),
            )
            Breakage.entries.forEach { mode ->
                hosted { scope ->
                    val logger = RecordingLogger()
                    val host = testHost(scope) {
                        this.logger = logger
                        install(Navigation) {
                            windows(Main, Spare)
                            destinations(Home, ServerPage)
                            timeouts { pipeline = 100.milliseconds }
                        }
                        install(breakerOf(destination = SERVERS, mode = mode))
                    }
                    host.start().failureOrNull() shouldBe null
                    val router = host.router
                    val window = router.windows.windows
                        .awaiting { found -> found.size == 1 }
                        .single()
                    val result = window.pages.navigate(ServerPage, ServerRoute(id = 1))
                    when (mode) {
                        Breakage.Fail -> {
                            val failed = result.shouldBeInstanceOf<NavigationResult.Failed>()
                            failed.stage shouldBe NavigationStage.Pipeline
                            failed.cause.shouldBeInstanceOf<PipelineFailure>()
                        }

                        Breakage.Hang, Breakage.Finish -> {
                            result shouldBe expected.getValue(mode)
                        }
                    }
                    val messages = logger.records.map { record -> record.message }
                    val isTimedOut = "A run of a pipeline of the navigation timed out" in messages
                    isTimedOut shouldBe (mode == Breakage.Hang)
                    val stack = window.pages.stack.value
                    stack.entries.size shouldBe 1
                    val _ = host.stop()
                }
            }
        }

        test("refuse a window when an interceptor hangs, fails or finishes") {
            Breakage.entries.forEach { mode ->
                hosted { scope ->
                    val logger = RecordingLogger()
                    val host = testHost(scope) {
                        this.logger = logger
                        install(Navigation) {
                            windows(Main, Spare)
                            destinations(Home)
                            timeouts { pipeline = 100.milliseconds }
                        }
                        install(breakerOf(destination = SPARE, mode = mode))
                    }
                    host.start().failureOrNull() shouldBe null
                    val router = host.router
                    val _ = router.windows.windows.awaiting { found -> found.size == 1 }
                    val result = router.windows.open(Spare)
                    result.isSuccess shouldBe false
                    when (mode) {
                        Breakage.Hang -> {
                            result.shouldBeInstanceOf<WindowOpenResult.Refused>().navigation shouldBe
                                NavigationResult.TimedOut(NavigationStage.Pipeline)
                        }

                        Breakage.Fail -> {
                            result
                                .shouldBeInstanceOf<WindowOpenResult.Refused>()
                                .navigation
                                .shouldBeInstanceOf<NavigationResult.Failed>()
                        }

                        Breakage.Finish -> {
                            result.shouldBeInstanceOf<WindowOpenResult.Denied>().denial shouldBe
                                Denial.INTERCEPTED
                        }
                    }
                    val _ = host.stop()
                }
            }
        }
    }
})
