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

package com.davils.kiro.application.core

import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.StartFailure
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.core.fixture.Steps
import com.davils.kiro.application.core.fixture.virtualStudio
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val LEDGER: String = "ledger"

private const val STARTED: String = "$LEDGER starts"

private const val STOPPED: String = "$LEDGER stops"

private const val DEVICE: String = "device"

private val Connecting: Duration = 25.seconds

private val Saving: Duration = 2.seconds

private val Moment: Duration = 300.milliseconds

private fun ApplicationBuilder.patient() {
    shutdown { gracePeriod = 20.seconds }
}

private suspend fun stoppedWhileStarting(scope: TestScope, application: Application) {
    val starting = scope.async { application.start() }
    scope.advanceTimeBy(Moment)
    val _ = application.stop()
    application.host.state.value shouldBe HostState.Failed
    starting.await().failureOrNull() shouldBe StartFailure.ShuttingDown
    application.host.state.value shouldBe HostState.Failed
}

class StopWhileStartingTest : FunSpec({
    test("a stop gives up a start that takes longer than the shutdown and stops what had started") {
        runTest {
            val steps = Steps()
            val application = virtualStudio {
                patient()
                kaddon {
                    timeouts { start = 5.minutes }
                    install(steps.addon(LEDGER, stopping = { delay(Saving) }))
                    install(steps.addon(DEVICE, starting = { delay(Connecting) }))
                }
            }
            stoppedWhileStarting(scope = this, application = application)
            steps.all shouldBe listOf(STARTED, STOPPED)
        }
    }

    test("a stop gives up what an addon does once every other one started") {
        runTest {
            val steps = Steps()
            val waiting = createAddon<Unit>(id = "com.acme.waiting") {
                start {}
                started { delay(Connecting) }
            }
            val application = virtualStudio {
                patient()
                kaddon {
                    timeouts { started = 5.minutes }
                    install(steps.addon(LEDGER, stopping = { delay(Saving) }))
                    install(waiting)
                }
            }
            stoppedWhileStarting(scope = this, application = application)
            steps.all shouldContain STOPPED
        }
    }

    test("a start keeps its own limit and its own failures while nothing stops the application") {
        runTest {
            val steps = Steps()
            val application = virtualStudio {
                kaddon {
                    install(steps.addon(LEDGER, starting = { delay(Saving) }))
                    install(steps.addon(DEVICE, starting = { delay(Connecting * 2) }))
                }
            }
            val failure = application.start().failureOrNull()
            (failure is StartFailure.TimedOut) shouldBe true
            steps.all shouldBe listOf(STARTED, STOPPED)
            steps.all shouldNotContain "$DEVICE starts"
            val _ = application.stop()
        }
    }
})
