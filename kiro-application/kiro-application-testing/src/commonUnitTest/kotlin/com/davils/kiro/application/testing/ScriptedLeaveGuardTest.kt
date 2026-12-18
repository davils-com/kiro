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

import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.testing.fixture.EditorRoute
import com.davils.kiro.application.testing.fixture.Home
import com.davils.kiro.application.testing.fixture.MainWindow
import com.davils.kiro.application.testing.fixture.editor
import com.davils.kiro.application.testing.fixture.hosted
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration.Companion.milliseconds

private const val CHECKS: Int = 3

class ScriptedLeaveGuardTest : FunSpec({
    context("a scripted leave guard") {
        test("answers its script in order, then its default, and records every request") {
            hosted { scope ->
                val guard = ScriptedLeaveGuard()
                val editor = editor(guard)
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home, editor)
                }
                val pages = navigation.awaitWindow(MainWindow).pages
                pages.navigate(editor, EditorRoute).isSuccess shouldBe true
                guard.answer(LeaveDecision.Stay)

                guard.pending shouldBe 1
                guard.toString() shouldBe "ScriptedLeaveGuard(requests=0, pending=1)"
                pages.back().shouldBeInstanceOf<NavigationResult.Blocked>()
                pages.back().isSuccess shouldBe true
                guard.pending shouldBe 0
                val requests = guard.requests.value
                requests.map { request -> request.reason } shouldBe listOf(LeaveReason.Back, LeaveReason.Back)
                val _ = navigation.stop()
            }
        }

        test("hangs until the leave timeout of the router and fails as scripted") {
            hosted { scope ->
                val guard = ScriptedLeaveGuard(default = LeaveDecision.Stay)
                val editor = editor(guard)
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home, editor)
                    timeouts { leave = 100.milliseconds }
                }
                val pages = navigation.awaitWindow(MainWindow).pages
                pages.navigate(editor, EditorRoute).isSuccess shouldBe true
                guard.hang()
                guard.fail(IllegalStateException("leave"))

                pages
                    .back()
                    .shouldBeInstanceOf<NavigationResult.TimedOut>()
                    .stage shouldBe NavigationStage.LeaveGuard
                val failed = pages.back().shouldBeInstanceOf<NavigationResult.Failed>()
                failed.cause.shouldBeInstanceOf<IllegalStateException>()
                pages.back().shouldBeInstanceOf<NavigationResult.Blocked>()
                guard.requests.value shouldHaveSize CHECKS
                guard.answer(LeaveDecision.Leave)
                val _ = navigation.stop()
            }
        }
    }
})
