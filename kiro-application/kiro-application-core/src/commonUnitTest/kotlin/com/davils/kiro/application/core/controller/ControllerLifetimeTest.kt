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
package com.davils.kiro.application.core.controller

import com.davils.kiro.application.core.fixture.Errand
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val BROKEN: String = "broken"

private const val BEGUN: String = "begun"

private const val ENDED: String = "ended"

private const val WORKED: String = "worked"

@OptIn(DavilsInternal::class)
private fun TestScope.lifetimeOf(controller: Controller, failures: MutableList<Throwable> = mutableListOf()) =
    ControllerLifetime(controller = controller, scope = backgroundScope, onFailure = failures::add)

@OptIn(DavilsInternal::class)
class ControllerLifetimeTest : FunSpec({
    context("the start") {
        test("runs up to its first pause at once and holds nobody up") {
            runTest {
                val steps = mutableListOf<String>()
                val gate = CompletableDeferred<Unit>()
                val errand = Errand(
                    begin = {
                        steps += BEGUN
                        gate.await()
                        steps += "done"
                    },
                )
                val lifetime = lifetimeOf(errand)
                lifetime.start()
                steps shouldBe listOf(BEGUN)
                "$lifetime" shouldBe "ControllerLifetime(Starting)"
                gate.complete(Unit) shouldBe true
                testScheduler.runCurrent()
                steps shouldBe listOf(BEGUN, "done")
                errand.lifecycle.value shouldBe ControllerLifecycle.Started
            }
        }

        test("happens once in the life of a controller") {
            runTest {
                val errand = Errand()
                val first = lifetimeOf(errand)
                first.start()
                val second = lifetimeOf(errand)
                shouldThrow<IllegalStateException> { second.start() }.message shouldContain "lives once"
                second.stop()
                errand.lifecycle.value shouldBe ControllerLifecycle.Started
                first.stop()
                shouldThrow<IllegalStateException> { first.start() }.message shouldContain "lives once"
                errand.lifecycle.value shouldBe ControllerLifecycle.Stopped
            }
        }

        test("reports its failure and leaves the other work running") {
            runTest {
                val failure = IllegalStateException(BROKEN)
                val failures = mutableListOf<Throwable>()
                val steps = mutableListOf<String>()
                val errand = Errand(
                    begin = {
                        work {
                            delay(1.seconds)
                            steps += WORKED
                        }
                        throw failure
                    },
                    end = { steps += ENDED },
                )
                val lifetime = lifetimeOf(errand, failures)
                lifetime.start()
                errand.lifecycle.value shouldBe ControllerLifecycle.Failed
                failures shouldBe listOf(failure)
                delay(2.seconds)
                steps shouldBe listOf(WORKED)
                lifetime.stop()
                steps shouldBe listOf(WORKED, ENDED)
            }
        }

        test("never happens for no controller, which stands behind many pages") {
            runTest {
                val lifetime = lifetimeOf(NoController)
                lifetime.start()
                lifetime.stop()
                NoController.lifecycle.value shouldBe ControllerLifecycle.Created
            }
        }
    }

    context("launched work") {
        test("reports its failure, a foreign cancellation among them, and ends nothing else") {
            runTest {
                val failures = mutableListOf<Throwable>()
                val errand = Errand()
                val lifetime = lifetimeOf(errand, failures)
                lifetime.start()
                val steady = errand.work { awaitCancellation() }
                errand.work { error(BROKEN) }.join()
                errand.work { throw CancellationException(BROKEN) }.join()
                failures.map { failure -> failure.cause?.message ?: failure.message } shouldBe listOf(BROKEN, BROKEN)
                steady.isActive shouldBe true
                lifetime.stop()
                steady.isCancelled shouldBe true
            }
        }

        test("does nothing once the controller stopped") {
            runTest {
                val steps = mutableListOf<String>()
                val errand = Errand()
                val lifetime = lifetimeOf(errand)
                lifetime.start()
                lifetime.stop()
                errand.work { steps += "late" }.join()
                steps shouldBe emptyList()
            }
        }
    }

    context("the stop") {
        test("runs to its end while launched work goes on, and only once") {
            runTest {
                val steps = mutableListOf<String>()
                val errand = Errand(
                    end = {
                        delay(1.seconds)
                        steps += "saved"
                    },
                )
                val lifetime = lifetimeOf(errand)
                lifetime.start()
                val steady = errand.work {
                    delay(500.milliseconds)
                    steps += WORKED
                    awaitCancellation()
                }
                lifetime.stop()
                lifetime.stop()
                steps shouldBe listOf(WORKED, "saved")
                steady.isCancelled shouldBe true
                errand.lifecycle.value shouldBe ControllerLifecycle.Stopped
            }
        }

        test("cancels a start that still waits, which is no failure") {
            runTest {
                val failures = mutableListOf<Throwable>()
                val steps = mutableListOf<String>()
                val errand = Errand(
                    begin = {
                        try {
                            awaitCancellation()
                        } finally {
                            steps += "left"
                        }
                    },
                    end = { steps += ENDED },
                )
                val lifetime = lifetimeOf(errand, failures)
                lifetime.start()
                lifetime.stop()
                steps shouldBe listOf("left", ENDED)
                failures shouldBe emptyList()
            }
        }

        test("does not wait for a start that caused it") {
            runTest {
                val stops = mutableListOf<suspend () -> Unit>()
                val steps = mutableListOf<String>()
                val errand = Errand(
                    begin = { stops.forEach { stop -> stop() } },
                    end = { steps += ENDED },
                )
                val lifetime = lifetimeOf(errand)
                stops += { lifetime.stop() }
                lifetime.start()
                testScheduler.runCurrent()
                steps shouldBe listOf(ENDED)
                errand.lifecycle.value shouldBe ControllerLifecycle.Stopped
            }
        }

        test("hands its failure to the caller and cancels the work all the same") {
            runTest {
                val errand = Errand(end = { error(BROKEN) })
                val lifetime = lifetimeOf(errand)
                lifetime.start()
                val steady = errand.work { awaitCancellation() }
                shouldThrow<IllegalStateException> { lifetime.stop() }.message shouldBe BROKEN
                steady.isCancelled shouldBe true
                errand.lifecycle.value shouldBe ControllerLifecycle.Stopped
            }
        }

        test("ends the work when its time is over") {
            runTest {
                val errand = Errand(end = { awaitCancellation() })
                val lifetime = lifetimeOf(errand)
                lifetime.start()
                val steady = errand.work { awaitCancellation() }
                withTimeoutOrNull(1.seconds) { lifetime.stop() } shouldBe null
                steady.isCancelled shouldBe true
            }
        }
    }
})
