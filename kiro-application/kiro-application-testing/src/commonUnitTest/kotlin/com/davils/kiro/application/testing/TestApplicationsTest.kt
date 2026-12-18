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

import com.davils.kaddon.core.HostState
import com.davils.kaddon.testing.TestHosts
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class TestApplicationsTest : FunSpec({
    context("a test application") {
        test("has the identity of the test hosts and starts and stops like any other") {
            val scope = CoroutineScope(SupervisorJob())
            val application = testApplication(scope)
            application.host.identity.name shouldBe TestHosts.NAME
            application.host.identity.instance shouldBe TestHosts.INSTANCE
            application.start().failureOrNull() shouldBe null
            application.stop().isClean shouldBe true
            application.host.state.value shouldBe HostState.Stopped
            scope.cancel()
        }

        test("refuses another identity") {
            val scope = CoroutineScope(SupervisorJob())
            shouldThrow<ValidationException> { testApplication(scope) { identity {} } }
            scope.cancel()
        }
    }
})
