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

package com.davils.kiro.application.addon.navigation.internal

import com.davils.kollect.core.Family
import com.davils.kollect.core.MeterRegistry
import com.davils.kollect.core.meter.Counter
import com.davils.kollect.core.meter.Gauge
import com.davils.kollect.core.meter.Histogram
import com.davils.kollect.core.meter.Timer
import kotlin.time.Duration

internal class Meters(registry: MeterRegistry) {
    private val requests: Family<Counter> = requestsOf(registry)
    private val guards: Family<Timer> = guardsOf(registry)
    private val windows: Family<Gauge> = windowsOf(registry)
    private val depths: Family<Histogram> = depthsOf(registry)

    fun requested(result: String) {
        requests.with(result).increment()
    }

    fun guarded(destination: String, elapsed: Duration) {
        guards.with(destination).record(elapsed)
    }

    fun opened(count: Int) {
        windows.with().set(count.toDouble())
    }

    fun deep(depth: Int) {
        depths.with().record(depth.toDouble())
    }

    override fun toString(): String = "Meters"

    private companion object {
        const val RESULT: String = "result"
        const val DESTINATION: String = "destination"

        fun requestsOf(registry: MeterRegistry): Family<Counter> {
            val meter = registry.counter("kiro.navigation.requests") {
                description = "The navigations of the page routers, by how they ended."
                labelKeys(RESULT)
            }
            return meter.family
        }

        fun guardsOf(registry: MeterRegistry): Family<Timer> {
            val meter = registry.timer("kiro.navigation.guard.duration") {
                description = "How long the route guards of a destination took."
                labelKeys(DESTINATION)
            }
            return meter.family
        }

        fun windowsOf(registry: MeterRegistry): Family<Gauge> {
            val meter = registry.gauge("kiro.navigation.windows.open") { description = "The open windows." }
            return meter.family
        }

        fun depthsOf(registry: MeterRegistry): Family<Histogram> {
            val meter = registry.histogram("kiro.navigation.stack.depth") {
                description = "The depth of the stack of a window after each navigation."
            }
            return meter.family
        }
    }
}
