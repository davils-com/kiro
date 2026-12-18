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

import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.bench
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.guard.NavigationRequest
import com.davils.kiro.application.addon.navigation.stack.internal.NavigationPipeline
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

private val AUDITED: Denial = Denial("audit.refused")

class PipelineTest : FunSpec({
    coroutineTestScope = true

    context("the pipeline") {
        test("sees every request and may refuse it") {
            val seen = MutableStateFlow<List<NavigationRequest>>(emptyList())
            val pipeline = NavigationPipeline { request, proceed ->
                seen.update { found -> found + request }
                when (request.kind) {
                    NavigationKind.Back -> NavigationResult.Denied(AUDITED)

                    NavigationKind.Navigate, NavigationKind.Forward, NavigationKind.Link, NavigationKind.Restore,
                    NavigationKind.Redirect, NavigationKind.Condition,
                    -> proceed()
                }
            }
            bench(pipeline = pipeline) {
                router.setStack(HomeRoute, ServerRoute(id = 1)).isSuccess shouldBe true
                router.back() shouldBe NavigationResult.Denied(AUDITED)
                depth shouldBe 2
                seen.value.map { request -> request.kind } shouldBe listOf(NavigationKind.Navigate, NavigationKind.Back)
                journal.settled.value.last() shouldBe NavigationResult.Denied(AUDITED)
            }
        }

        test("fails closed when it throws before the change") {
            val pipeline = NavigationPipeline { _, _ -> error("broken") }
            bench(pipeline = pipeline) {
                router.navigate(HomeRoute).shouldBeInstanceOf<NavigationResult.Failed>().stage shouldBe
                    NavigationStage.Pipeline
                stack.entries shouldBe emptyList()
            }
        }

        test("reports the change that happened even when it throws after it") {
            val pipeline = NavigationPipeline { _, proceed ->
                val _ = proceed()
                error("broken")
            }
            bench(pipeline = pipeline) {
                router.navigate(HomeRoute).shouldBeInstanceOf<NavigationResult.Navigated>()
                depth shouldBe 1
            }
        }

        test("changes the stack once however often it proceeds") {
            val pipeline = NavigationPipeline { _, proceed ->
                val _ = proceed()
                proceed()
            }
            bench(pipeline = pipeline) {
                router.navigate(ServerPage, ServerRoute(id = 1)).shouldBeInstanceOf<NavigationResult.Navigated>()
                depth shouldBe 1
            }
        }

        test("cancels a request that it never proceeds with") {
            val pipeline = NavigationPipeline { _, _ -> NavigationResult.Cancelled }
            bench(pipeline = pipeline) {
                router.navigate(HomeRoute) shouldBe NavigationResult.Cancelled
            }
        }
    }
})
