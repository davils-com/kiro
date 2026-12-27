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

package com.davils.kiro.application.addon.system

import com.davils.kaddon.core.StartFailure
import com.davils.kiro.application.addon.system.fixture.FakePlatform
import com.davils.kiro.application.addon.system.fixture.Plant
import com.davils.kiro.application.addon.system.fixture.scoped
import com.davils.kiro.application.addon.system.fixture.system
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.withContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val TOO_LONG: Duration = 31.seconds

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalStdlibApi::class)
class OpeningTest : FunSpec({
    coroutineTestScope = true

    test("keeps a platform that opened as its time ran out, and closes it at the end") {
        val dispatcher = StandardTestDispatcher(testCoroutineScheduler)
        scoped(dispatcher) { scope ->
            val platform = FakePlatform()
            platform.onOpen = { withContext(NonCancellable) { delay(Limits.OPEN_TIMEOUT + 1.seconds) } }
            val application = Plant(platform, dispatcher).started(scope)
            application.system.capabilities shouldContain SystemCapability.SuspendEvents
            application.stop().isClean shouldBe true
            platform.isClosed shouldBe true
        }
    }

    test("closes a platform that opened only after the start was given up") {
        val dispatcher = StandardTestDispatcher(testCoroutineScheduler)
        scoped(dispatcher) { scope ->
            val platform = FakePlatform()
            platform.onOpen = { withContext(NonCancellable) { delay(TOO_LONG) } }
            val application = Plant(platform, dispatcher).application(scope)
            val failure = application.start().failureOrNull()
            failure.shouldBeInstanceOf<StartFailure.TimedOut>()
            val _ = application.stop()
            platform.isClosed shouldBe true
        }
    }
})
