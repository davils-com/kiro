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

@file:OptIn(DavilsInternal::class, ExperimentalCoroutinesApi::class)

package com.davils.kiro.application.core

import com.davils.kiro.application.core.fixture.NAME
import com.davils.kiro.application.core.fixture.RecordingLogging
import com.davils.kiro.application.core.fixture.Steps
import com.davils.kiro.application.core.fixture.loggingAddon
import com.davils.kiro.application.core.fixture.virtualStudio
import com.davils.kiro.application.core.stage.ApplicationStage
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.error
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val LEDGER: String = "ledger"

private const val DEVICE: String = "device"

private const val SENT: String = "The last measurements were sent"

private val Sending: Duration = 300.milliseconds

class ShutdownBudgetTest : FunSpec({
    test("a stop that hangs takes its own share only, so everything else stops, releases, flushes and closes") {
        listOf(null, 20.seconds).forEach { budget ->
            runTest {
                val steps = Steps()
                val logging = RecordingLogging()
                val application = virtualStudio {
                    shutdown {
                        budget?.let { given -> gracePeriod = given }
                        release { task("lock") { action { steps.record("lock released") } } }
                        flush { task("metrics") { action { steps.record("metrics flushed") } } }
                    }
                    kaddon {
                        install(loggingAddon(logging))
                        install(steps.addon(LEDGER))
                        install(steps.addon(DEVICE, stopping = { awaitCancellation() }))
                    }
                }
                application.start().failureOrNull() shouldBe null
                application.stop().isClean shouldBe false
                steps.all shouldContainAll listOf("$LEDGER stops", "lock released", "metrics flushed")
                logging.messagesAtClose.value.shouldNotBeNull()
                val told = logging.logger.records.filter { record -> record.level >= LogLevel.Warn }
                told.any { record -> "$record".contains("com.acme.$DEVICE") } shouldBe true
            }
        }
    }

    test("the logging closes after every flushing task, whenever it was registered") {
        runTest {
            val steps = Steps()
            val logging = RecordingLogging()
            val application = virtualStudio {
                kaddon {
                    install(loggingAddon(logging))
                    install(
                        steps.addon(LEDGER, starting = {
                            val _ = shutdown.register {
                                flush {
                                    task("ledger.send") {
                                        action {
                                            delay(Sending)
                                            logger.error { SENT }
                                        }
                                    }
                                }
                            }
                        }),
                    )
                }
            }
            application.start().failureOrNull() shouldBe null
            val _ = application.shutdown.register {
                flush {
                    task("late.send") {
                        action {
                            delay(Sending * 2)
                            application.logger.error { "$SENT, too" }
                        }
                    }
                }
            }
            application.stop().isClean shouldBe true
            logging.messagesAtClose.value.shouldNotBeNull() shouldContainAll listOf(SENT, "$SENT, too")
        }
    }

    test("a stop does not wait for the tasks that come after the logging") {
        listOf(ApplicationStage.FILES, ApplicationStage.INSTANCE).forEach { last ->
            runTest {
                val steps = Steps()
                val logging = RecordingLogging()
                val application = virtualStudio {
                    kaddon {
                        install(loggingAddon(logging))
                        install(
                            steps.addon(LEDGER, starting = {
                                val _ = shutdown.register {
                                    flush {
                                        task(last) {
                                            after("kiro.$NAME.logging")
                                            action { steps.record(last) }
                                        }
                                    }
                                }
                            }),
                        )
                    }
                }
                application.start().failureOrNull() shouldBe null
                val before = testScheduler.currentTime.milliseconds
                application.stop().isClean shouldBe true
                val spent = testScheduler.currentTime.milliseconds - before
                spent shouldBeLessThan Sending
                steps.all shouldContain last
            }
        }
    }

    test("a record after the end still reaches the logging, which counts what it can no longer write") {
        runTest {
            val logging = RecordingLogging()
            val application = virtualStudio { kaddon { install(loggingAddon(logging)) } }
            application.stop().isClean shouldBe true
            application.logger.error { SENT }
            logging.messages.last() shouldBe SENT
        }
    }
})
