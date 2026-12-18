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

package com.davils.kiro.application.testing

import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.testing.fixture.Home
import com.davils.kiro.application.testing.fixture.HomeRoute
import com.davils.kiro.application.testing.fixture.MainWindow
import com.davils.kiro.application.testing.fixture.ServerRoute
import com.davils.kiro.application.testing.fixture.guardedServers
import com.davils.kiro.application.testing.fixture.hosted
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration.Companion.milliseconds

private const val CHECKS: Int = 3

private val Locked: Denial = Denial("servers.locked")

class ScriptedRouteGuardTest : FunSpec({
    context("a scripted route guard") {
        test("answers its script in order, then its default, and records every request") {
            hosted { scope ->
                val guard = ScriptedRouteGuard()
                val servers = guardedServers(guard)
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home, servers)
                }
                val pages = navigation.awaitWindow(MainWindow).pages
                guard.answer(GuardDecision.Deny(Locked), GuardDecision.Redirect(HomeRoute))

                guard.pending shouldBe 2
                guard.toString() shouldBe "ScriptedRouteGuard(requests=0, pending=2)"
                pages
                    .navigate(servers, ServerRoute(id = 1))
                    .shouldBeInstanceOf<NavigationResult.Denied>()
                    .denial shouldBe Locked
                pages.navigate(servers, ServerRoute(id = 2)).shouldBeInstanceOf<NavigationResult.Redirected>()
                pages.navigate(servers, ServerRoute(id = 3)).shouldBeInstanceOf<NavigationResult.Navigated>()
                guard.pending shouldBe 0
                val requests = guard.requests.value
                requests.map { request -> request.to } shouldBe
                    listOf(ServerRoute(id = 1), ServerRoute(id = 2), ServerRoute(id = 3))
                requests.forEach { request -> request.kind shouldBe NavigationKind.Navigate }
                val _ = navigation.stop()
            }
        }

        test("hangs until the guard timeout of the router and fails as scripted") {
            hosted { scope ->
                val guard = ScriptedRouteGuard(default = GuardDecision.Deny(Locked))
                val servers = guardedServers(guard)
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home, servers)
                    timeouts { this.guard = 100.milliseconds }
                }
                val pages = navigation.awaitWindow(MainWindow).pages
                guard.hang()
                guard.fail(IllegalStateException("guard"))

                pages
                    .navigate(servers, ServerRoute(id = 1))
                    .shouldBeInstanceOf<NavigationResult.TimedOut>()
                    .stage shouldBe NavigationStage.RouteGuard
                val failed = pages
                    .navigate(servers, ServerRoute(id = 1))
                    .shouldBeInstanceOf<NavigationResult.Failed>()
                failed.cause.shouldBeInstanceOf<IllegalStateException>()
                pages
                    .navigate(servers, ServerRoute(id = 1))
                    .shouldBeInstanceOf<NavigationResult.Denied>()
                    .denial shouldBe Locked
                guard.requests.value shouldHaveSize CHECKS
                val _ = navigation.stop()
            }
        }
    }
})
