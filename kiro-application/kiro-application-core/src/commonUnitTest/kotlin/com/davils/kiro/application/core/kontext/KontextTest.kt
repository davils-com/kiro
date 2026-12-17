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

import com.davils.kiro.application.core.StartFailure
import com.davils.kiro.application.core.fixture.testApplication
import com.davils.kiro.application.core.fixture.withScope
import com.davils.kiro.application.core.kontext.fixture.GATEWAY
import com.davils.kiro.application.core.kontext.fixture.Gateway
import com.davils.kiro.application.core.kontext.fixture.Gateways
import com.davils.kiro.application.core.kontext.fixture.Payments
import com.davils.kiro.application.core.kontext.fixture.gateways
import com.davils.kiro.application.core.kontext.fixture.payments
import com.davils.kontext.core.container
import com.davils.kontext.core.container.ContainerState
import com.davils.kontext.core.module
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.violation.ViolationCode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf

private fun refusalsOf(configure: KontextBuilder.() -> Unit): List<Pair<String, ViolationCode>> {
    val builder = KontextBuilder()
    builder.configure()
    return builder.validate().errors.map { violation -> violation.path.toString() to violation.code }
}

class KontextTest : FunSpec({
    context("an application with a container") {
        test("holds the instances of its bound plugins and picks the live variant of a module by default") {
            withScope { scope ->
                val described = testApplication(scope) {
                    install(Gateways)
                    install(Kontext) {
                        modules(payments)
                        bind(Gateways)
                    }
                }
                described.start()
                val opened = checkNotNull(described.plugin(Kontext))
                opened.await<Gateway>().host shouldBe GATEWAY
                opened.await<Payments>().charge(amount = 3) shouldBe "$GATEWAY:3"
                opened.state.value shouldBe ContainerState.Running
                described.stop()
                opened.state.value shouldBe ContainerState.Closed
            }
        }

        test("switches a downstream service to its mock with the profile of the container") {
            withScope { scope ->
                val described = testApplication(scope) {
                    install(Kontext) {
                        profile = Profiles.MOCK
                        modules(payments)
                    }
                }
                described.start()
                val opened = checkNotNull(described.plugin(Kontext))
                opened.await<Payments>().charge(amount = 5) shouldBe "mock:5"
                described.stop()
            }
        }

        test("fails its start and closes the container when a binding cannot be declared") {
            withScope { scope ->
                val described = testApplication(scope) {
                    install(Gateways)
                    install(Kontext) {
                        modules(gateways)
                        bind(Gateways)
                    }
                }
                val outcome = described.start()
                val failure = outcome.failureOrNull().shouldBeInstanceOf<StartFailure.PluginFailed>()
                failure.plugin shouldBe "kontext"
                described.plugin(Kontext) shouldBe null
                described.stop()
            }
        }
    }

    context("the close of a container") {
        test("fails when an instance of the container fails to close") {
            val broken = module("test.broken") {
                single(eager = true, close = { _: Gateway -> error("broken") }) { Gateway(GATEWAY) }
            }
            val opened = container(Profiles.LIVE) { modules(broken) }
            val refusal = shouldThrow<IllegalStateException> { closed(opened) }
            refusal.message shouldBe "1 instances of the container failed to close"
        }
    }

    context("the description") {
        test("refuses a plugin bound twice") {
            refusalsOf {
                bind(Gateways)
                bind(Gateways)
            } shouldBe listOf("bindings" to ViolationCodes.DUPLICATE_BINDING)
            val builder = KontextBuilder()
            builder.modules(payments)
            builder.bind(Gateways)
            val configuration = builder.build()
            configuration.profile shouldBe Profiles.LIVE
            configuration.modules.size shouldBe 1
            configuration.toString() shouldContain "profile=live, modules=1, bindings=[Binding(gateways)]"
            shouldThrow<IllegalStateException> { builder.profile = Profiles.MOCK }
        }
    }
})
