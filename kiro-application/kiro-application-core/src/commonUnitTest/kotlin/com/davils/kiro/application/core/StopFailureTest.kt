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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.core.fixture.Ended
import com.davils.kiro.application.core.fixture.RecordingLogging
import com.davils.kiro.application.core.fixture.Steps
import com.davils.kiro.application.core.fixture.TimedSink
import com.davils.kiro.application.core.fixture.loggingAddon
import com.davils.kiro.application.core.fixture.virtualStudio
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.shutdown.exit.ExitCode
import com.davils.konfetti.core.TopicKey
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

private const val LEDGER: String = "ledger"

private const val DEVICE: String = "device"

private const val CRASHES: String = "crashes"

private const val BROKEN: String = "the ledger was not written"

private const val CUT_OFF: String = "Reports of failures were cut off because the time of the shutdown was spent"

private val Writing: Duration = 300.milliseconds

private val Ends: TopicKey<Ended> = TopicKey("acme.ends")

class StopFailureTest : FunSpec({
    test("a stop that fails or runs out of time is reported with its addon and makes the shutdown unclean") {
        listOf<suspend () -> Unit>({ error(BROKEN) }, { awaitCancellation() }).forEach { stopping ->
            runTest {
                val steps = Steps()
                val sink = TimedSink()
                val application = virtualStudio {
                    failure { sinks { sink(CRASHES, sink) } }
                    kaddon {
                        install(steps.addon(LEDGER))
                        install(steps.addon(DEVICE, stopping = { stopping() }))
                    }
                }
                application.start().failureOrNull() shouldBe null
                val report = application.stop()
                report.isClean shouldBe false
                report.exitCode shouldNotBe ExitCode.SUCCESS
                steps.all shouldContain "$LEDGER stops"
                val origins = sink.reports.map { found -> found.failure.origin }
                origins shouldBe listOf(FailureOrigin.Component(kind = "addon", name = "com.acme.$DEVICE"))
            }
        }
    }

    test("an addon that was unloaded before does not make the shutdown unclean") {
        runTest {
            val steps = Steps()
            val application = virtualStudio { kaddon { install(steps.addon(DEVICE, stopping = { error(BROKEN) })) } }
            application.start().failureOrNull() shouldBe null
            application.host.unload(AddonId("com.acme.$DEVICE")).failureOrNull() shouldBe null
            runCurrent()
            application.stop().isClean shouldBe true
        }
    }

    test("a failure while the addons stop is written completely, also a fatal one") {
        listOf(false, true).forEach { isFatal ->
            runTest {
                val steps = Steps()
                val sink = TimedSink(Writing)
                val application = virtualStudio {
                    failure {
                        if (isFatal) classify { fatal<IllegalStateException>() }
                        sinks { sink(CRASHES, sink) }
                    }
                    kaddon {
                        install(steps.addon(LEDGER, stopping = { scope.launch { error(BROKEN) }.join() }))
                    }
                }
                application.start().failureOrNull() shouldBe null
                application.stop().isClean shouldBe true
                sink.reports.size shouldBe 1
            }
        }
    }

    test("a report that is cut off by the end is told and makes the shutdown unclean") {
        runTest {
            val steps = Steps()
            val logging = RecordingLogging()
            val application = virtualStudio {
                failure { sinks { sink(CRASHES, TimedSink(Duration.INFINITE)) { timeout = 5.minutes } } }
                kaddon {
                    install(loggingAddon(logging))
                    install(steps.addon(LEDGER, stopping = { scope.launch { error(BROKEN) }.join() }))
                }
            }
            application.start().failureOrNull() shouldBe null
            application.stop().isClean shouldBe false
            logging.messages shouldContain CUT_OFF
        }
    }

    test("an event of an addon that stops reaches its subscribers") {
        runTest {
            val steps = Steps()
            val seen = MutableStateFlow(0)
            val application = virtualStudio {
                kaddon {
                    install(steps.addon(LEDGER, stopping = { events[Ends].publish(Ended) }))
                }
            }
            val _ = application.host.events.declare(Ends)
            val ended = application.host.events[Ends].events()
            val _ = application.host.scope.launch { ended.collect { seen.value += 1 } }
            application.start().failureOrNull() shouldBe null
            application.stop().isClean shouldBe true
            seen.value shouldBe 1
            steps.all shouldNotContain CUT_OFF
        }
    }
})
