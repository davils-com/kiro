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

package com.davils.kiro.application.addon.navigation.guard

import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.bench
import com.davils.kiro.application.addon.navigation.guard.internal.PendingConfirmation
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.async
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class ConfirmationTest : FunSpec({
    coroutineTestScope = true

    test("the second click of a double click does not answer the next question") {
        val time = TestTimeSource()
        val confirmation = PendingConfirmation(source = time, rest = 300.milliseconds)
        bench {
            router.setStack(listOf(HomeRoute))
            val request = LeaveRequest(entry = top, reason = LeaveReason.Exit)
            val first = scope.async { confirmation.ask(request) }
            val second = scope.async { confirmation.ask(request) }
            testCoroutineScheduler.runCurrent()
            confirmation.confirm()
            testCoroutineScheduler.runCurrent()
            confirmation.confirm()
            testCoroutineScheduler.runCurrent()
            first.await() shouldBe LeaveDecision.Leave
            second.isCompleted shouldBe false
            time += 1.seconds
            confirmation.confirm()
            second.await() shouldBe LeaveDecision.Leave
        }
    }
})
