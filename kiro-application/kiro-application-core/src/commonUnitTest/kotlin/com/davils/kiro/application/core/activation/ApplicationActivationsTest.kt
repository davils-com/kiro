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

package com.davils.kiro.application.core.activation

import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.ViolationCodes
import com.davils.kiro.application.core.fixture.named
import com.davils.kiro.application.core.fixture.studio
import com.davils.kiro.application.core.kiro
import com.davils.kiro.application.core.kontext.fixture.withScope
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds

private const val FIRST: String = "com.acme.first"
private const val SECOND: String = "com.acme.second"
private const val ARGUMENT: String = "--profile=ops"
private const val ONE: String = "a://1"
private const val TWO: String = "a://2"

private val wait = 5.seconds

private fun Application.activations(): Activations =
    host.addons.find(AddonId("com.davils.kiro.application"), Activations::class).shouldNotBeNull()

private fun activationOf(link: String): Activation = Activation(ActivationSource.Forwarded, links = listOf(link))

private fun handlerAddon(id: String, handler: ActivationHandler) = createAddon(id = id) {
    extend(ApplicationActivations, handler)
    start { handler }
}

class ApplicationActivationsTest : FunSpec({
    context("the activations of an application") {
        test("go to every handler in the order they came") {
            withScope { scope ->
                val first = mutableListOf<Activation>()
                val second = mutableListOf<Activation>()
                val application = studio(scope) {
                    kaddon {
                        install(handlerAddon(FIRST) { activation -> first += activation })
                        install(handlerAddon(SECOND) { activation -> second += activation })
                    }
                }
                application.start().failureOrNull() shouldBe null

                application.activations().activate(activationOf(ONE)) shouldBe ActivationResult.Delivered
                application.activations().activate(activationOf(TWO)) shouldBe ActivationResult.Delivered

                first shouldContainExactly listOf(activationOf(ONE), activationOf(TWO))
                second shouldContainExactly first
                val _ = application.stop()
            }
        }

        test("still reach the other handlers when one throws") {
            withScope { scope ->
                val reached = mutableListOf<Activation>()
                val application = studio(scope) {
                    kaddon {
                        install(handlerAddon(FIRST) { error("broken") })
                        install(handlerAddon(SECOND) { activation -> reached += activation })
                    }
                }
                application.start().failureOrNull() shouldBe null

                application.activations().activate(activationOf(ONE)) shouldBe ActivationResult.Delivered

                reached shouldContainExactly listOf(activationOf(ONE))
                val _ = application.stop()
            }
        }

        test("still reach the other handlers when one never returns") {
            withScope { scope ->
                val reached = mutableListOf<Activation>()
                val application = studio(scope) {
                    kaddon {
                        install(handlerAddon(FIRST) { awaitCancellation() })
                        install(handlerAddon(SECOND) { activation -> reached += activation })
                    }
                }
                application.start().failureOrNull() shouldBe null

                val delivered = withTimeout(Limits.HANDLER_TIMEOUT + wait) {
                    application.activations().activate(activationOf(ONE))
                }

                delivered shouldBe ActivationResult.Delivered
                reached shouldContainExactly listOf(activationOf(ONE))
                val _ = application.stop()
            }
        }

        test("are refused when no handler takes them") {
            withScope { scope ->
                val application = studio(scope) {
                    kaddon { install(handlerAddon(FIRST) { error("full") }) }
                }
                application.start().failureOrNull() shouldBe null

                application.activations().activate(activationOf(ONE)) shouldBe ActivationResult.Refused
                val _ = application.stop()
            }
        }

        test("go on when a handler neither returns nor ends when it is cancelled") {
            withScope { scope ->
                val gate = CompletableDeferred<Unit>()
                val reached = mutableListOf<Activation>()
                val application = studio(scope) {
                    kaddon {
                        install(handlerAddon(FIRST) { withContext(NonCancellable) { gate.await() } })
                        install(handlerAddon(SECOND) { activation -> reached += activation })
                    }
                }
                application.start().failureOrNull() shouldBe null

                withTimeout(Limits.HANDLER_TIMEOUT + wait) {
                    listOf(ONE, TWO).forEach { link ->
                        application.activations().activate(activationOf(link)) shouldBe ActivationResult.Delivered
                    }
                }

                reached shouldContainExactly listOf(ONE, TWO).map(::activationOf)
                gate.complete(Unit) shouldBe true
                val _ = application.stop()
            }
        }

        test("that a handler hands over itself follow the one it handles") {
            withScope { scope ->
                val reached = Channel<String>(Channel.UNLIMITED)
                val hub = CompletableDeferred<Activations>()
                val application = studio(scope) {
                    kaddon {
                        val forwarding = handlerAddon(FIRST) { activation ->
                            val link = activation.links.single()
                            if (link == ONE) hub.await().activate(activationOf(TWO)) shouldBe ActivationResult.Held
                            reached.send(link)
                        }
                        install(forwarding)
                    }
                }
                application.start().failureOrNull() shouldBe null
                hub.complete(application.activations()) shouldBe true

                withTimeout(wait) {
                    application.activations().activate(activationOf(ONE)) shouldBe ActivationResult.Delivered
                    List(2) { reached.receive() } shouldBe listOf(ONE, TWO)
                }
                val _ = application.stop()
            }
        }

        test("are held until a handler comes and refused beyond the limit") {
            withScope { scope ->
                val reached = Channel<Activation>(Channel.UNLIMITED)
                val application = studio(scope)
                application.start().failureOrNull() shouldBe null
                val activations = application.activations()

                val held = List(Limits.MAX_PENDING) { index -> activations.activate(activationOf("a://$index")) }
                activations.activate(activationOf("a://late")) shouldBe ActivationResult.Refused
                val handler = handlerAddon(FIRST) { activation -> reached.send(activation) }
                application.host.load(handler).failureOrNull() shouldBe null

                held.toSet() shouldBe setOf(ActivationResult.Held)
                withTimeout(wait) { List(Limits.MAX_PENDING) { reached.receive() } } shouldBe
                    List(Limits.MAX_PENDING) { index -> activationOf("a://$index") }
                val _ = application.stop()
            }
        }

        test("are refused once the application stopped") {
            withScope { scope ->
                val application = studio(scope)
                application.start().failureOrNull() shouldBe null
                val activations = application.activations()
                val _ = application.stop()

                activations.activate(activationOf(ONE)) shouldBe ActivationResult.Refused
            }
        }
    }

    context("the launch") {
        test("keeps the arguments of the process") {
            withScope { scope ->
                val application = kiro(scope = scope, arguments = listOf(ARGUMENT)) { named() }
                application.start().failureOrNull() shouldBe null

                application.arguments shouldBe listOf(ARGUMENT)
                application.activations().launch shouldBe Activation(ActivationSource.Launch, listOf(ARGUMENT))
                val _ = application.stop()
            }
        }

        test("refuses more or longer arguments than allowed without showing them") {
            withScope { scope ->
                val arguments = List(Limits.MAX_ARGUMENTS + 1) { ARGUMENT }

                val refusal = shouldThrow<ValidationException> {
                    kiro(scope = scope, arguments = arguments) { named() }
                }

                val codes = refusal.report.violations.associate { found -> found.path.toString() to found.code }
                codes["arguments"] shouldBe ViolationCodes.UNBOUNDED_ARGUMENTS
                refusal.message shouldNotContain ARGUMENT
            }
        }
    }
})
