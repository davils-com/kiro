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

package com.davils.kiro.application.core.kontext

import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.core.kontext.fixture.Gateway
import com.davils.kiro.application.core.kontext.fixture.Gateways
import com.davils.kiro.application.core.kontext.fixture.LEDGER
import com.davils.kiro.application.core.kontext.fixture.Ledgers
import com.davils.kiro.application.core.kontext.fixture.withScope
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import com.davils.kaddon.core.ViolationCodes as HostCodes

class KontextBindingTest : FunSpec({
    context("a binding to the value of an addon") {
        test("declares what its declaration offers of the instance") {
            withScope { scope ->
                val host = testHost(scope) {
                    install(Ledgers)
                    install(Kontext) { bind(Ledgers) { ledger -> val _ = declare(Gateway(ledger.name)) } }
                }
                host.start().failureOrNull() shouldBe null
                val opened = checkNotNull(host.addons.find(Kontext))
                opened.await<Gateway>().host shouldBe LEDGER
                val _ = host.stop()
            }
        }

        test("refuses a host that does not install the bound addon") {
            withScope { scope ->
                val refusal = shouldThrow<ValidationException> {
                    testHost(scope) { install(Kontext) { bind(Gateways) } }
                }
                refusal.report.errors.map { violation -> violation.code } shouldBe listOf(HostCodes.MISSING_ADDON)
            }
        }
    }
})
