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

@file:OptIn(ExperimentalCoroutinesApi::class)

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.engine.WebCapabilities
import com.davils.kiro.platform.web.fixture.FakeDriver
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext

private val able = WebCapabilities(isAvailable = true)

class DrivenEngineTest : FunSpec({
    test("an engine that fails to start says so") {
        val asked = CompletableDeferred<Unit>()
        val dispatcher = UnconfinedTestDispatcher()
        val broken = DrivenEngine(capabilities = able, dispatcher = dispatcher) { error("no display") }
        val missing = DrivenEngine(capabilities = WebCapabilities(), dispatcher = dispatcher) {
            asked.complete(Unit)
            Outcome.Failure(WebFailure(WebFailureReason.Closed))
        }

        broken.open().failureOrNull() shouldBe WebFailure(WebFailureReason.EngineMissing, "no display")
        missing.open().failureOrNull() shouldBe WebFailure(WebFailureReason.EngineMissing)
        asked.isCompleted shouldBe false
    }

    test("a page nobody waits for any more is closed") {
        runTest {
            val driver = FakeDriver { script -> Outcome.Success(script) }
            val hosts = mutableListOf<DriverHost>()
            val ready = CompletableDeferred<Unit>()
            val engine = DrivenEngine(able, StandardTestDispatcher(testScheduler)) { host ->
                hosts += host
                withContext(NonCancellable) { ready.await() }
                Outcome.Success(driver)
            }
            val opening = launch { val _ = engine.open() }
            runCurrent()
            opening.cancel()
            ready.complete(Unit)
            opening.join()

            driver.calls shouldContainExactly listOf("close")
            hosts.single().scope.isActive shouldBe false
        }
    }

    test("an engine that is stopped while it starts leaves no work behind") {
        runTest {
            val hosts = mutableListOf<DriverHost>()
            val engine = DrivenEngine(able, StandardTestDispatcher(testScheduler)) { host ->
                hosts += host
                CompletableDeferred<Outcome<WebDriver, WebFailure>>().await()
            }
            val opening = launch { val _ = engine.open() }
            runCurrent()

            opening.cancelAndJoin()

            hosts.single().scope.isActive shouldBe false
        }
    }
})
