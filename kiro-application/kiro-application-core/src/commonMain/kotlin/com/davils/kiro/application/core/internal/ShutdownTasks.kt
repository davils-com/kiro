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

package com.davils.kiro.application.core.internal

import com.davils.knot.shutdown.ShutdownRegistration
import com.davils.knot.shutdown.ShutdownRegistrationBuilder
import com.davils.knot.shutdown.task.ShutdownContext
import com.davils.kore.core.validation.violation.ViolationPath
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class ShutdownTasks(
    name: String,
    wiring: Wiring,
    private val refusals: Refusals,
    private val log: ApplicationLog,
) {
    private val shutdown = wiring.shutdown
    private val failures = wiring.failures
    private val signals = wiring.signals
    private val stopNames: Names = Names("kiro.$name")

    val flushing: Flushing = Flushing(shutdown = shutdown, own = stopNames.last)

    fun register(logging: LoggingSlot, stops: AddonStops) {
        val _ = refusals.contained(ViolationPath.named(Plan.SHUTDOWN)) {
            val registration: ShutdownRegistration = shutdown.register {
                registerDrain()
                release { task(stopNames.addons) { action { stops.verify(remaining / 2) } } }
                registerEnd(logging)
            }
            registration.getOrThrow()
        }
    }

    private fun ShutdownRegistrationBuilder.registerDrain() {
        drain {
            task(stopNames.reportsDrain) {
                timeout = LIMIT
                action { failures.drain() }
            }
            if (signals.isOwningEvents) {
                task(stopNames.eventsDrain) {
                    timeout = LIMIT + MARGIN
                    action { Delivery(signals.events).settle(remaining - MARGIN) }
                }
            }
        }
    }

    private fun ShutdownRegistrationBuilder.registerEnd(logging: LoggingSlot) {
        val grace = shutdown.configuration.gracePeriod
        flush {
            task(stopNames.reportsClose) {
                timeout = grace
                action { closeReports() }
            }
            if (signals.isOwningEvents) {
                task(stopNames.eventsClose) {
                    timeout = grace
                    after(stopNames.reportsClose)
                    action { signals.events.drain(shareOf(LIMIT)) }
                }
            }
            task(stopNames.logging) {
                timeout = grace
                after(stopNames.eventsClose.takeIf { signals.isOwningEvents } ?: stopNames.reportsClose)
                action { logging.close(budget = remaining - MARGIN) }
            }
        }
    }

    private suspend fun ShutdownContext.closeReports() {
        flushing.awaitOthers(remaining / 2)
        val drained = withTimeoutOrNull(shareOf(LIMIT + MARGIN)) { failures.drain() }
        failures.close()
        if (drained == null) log.reportsCutOff(signals.meters)
        checkNotNull(drained) { "Reports of failures were cut off" }
    }

    private fun ShutdownContext.shareOf(limit: Duration): Duration = minOf(a = limit, b = remaining / 2)

    private class Names(prefix: String) {
        val addons: String = "$prefix.addons"
        val reportsDrain: String = "$prefix.failures-drain"
        val reportsClose: String = "$prefix.failures-close"
        val eventsDrain: String = "$prefix.events-drain"
        val eventsClose: String = "$prefix.events-close"
        val logging: String = "$prefix.logging"
        val last: Set<String> = setOf(reportsClose, eventsClose, logging)
    }

    private companion object {
        val LIMIT: Duration = 5.seconds
        val MARGIN: Duration = 1.seconds
    }
}
