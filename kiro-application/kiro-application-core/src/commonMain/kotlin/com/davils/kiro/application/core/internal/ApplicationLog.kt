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

import com.davils.kaddon.core.Host
import com.davils.kaddon.core.addon.AddonId
import com.davils.kollect.core.MeterRegistry
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder
import kotlin.time.Duration

private const val NAME: String = "kiro.application"

internal class ApplicationLog(root: Logger) {
    private val logger: Logger = root.child(NAME)

    fun assembled(host: Host, isBound: Boolean) {
        write(LogLevel.Info) {
            field(name = "application", value = host.identity.name)
            field(name = "version", value = host.identity.version.toString())
            field(name = "addons", value = host.handles.value.size - OWN_ADDONS)
            field(name = "process", value = isBound)
            "The application was assembled"
        }
    }

    fun dropped(records: Int) {
        write(LogLevel.Warn) {
            field(name = "records", value = records)
            "Records were dropped before the logging opened"
        }
    }

    fun startGivenUp() {
        write(LogLevel.Info) { "The start was given up because the application shuts down" }
    }

    fun reportsCutOff(meters: MeterRegistry) {
        val registration = meters.counter("kiro.application.reports.cut_off") {
            description = "The shutdowns that ended before every report of a failure was written."
        }
        registration.family.meter.increment()
        write(LogLevel.Warn) { "Reports of failures were cut off because the time of the shutdown was spent" }
    }

    fun sinkTimedOut(id: AddonId, limit: Duration) {
        write(LogLevel.Warn) {
            field(name = ADDON, value = id.value)
            field(name = "limit", value = limit.toString())
            "The sink of an addon ran out of time"
        }
    }

    fun sinkFailed(id: AddonId, cause: Throwable) {
        write(LogLevel.Warn) {
            field(name = ADDON, value = id.value)
            field(name = CAUSE, value = cause::class.simpleName.orEmpty())
            "The sink of an addon failed"
        }
    }

    fun handlingFailed(cause: Throwable) {
        write(LogLevel.Error) {
            field(name = CAUSE, value = cause::class.simpleName.orEmpty())
            "Writing the report of a failure failed"
        }
    }

    fun processFailed(cause: Throwable) {
        write(LogLevel.Warn) {
            field(name = CAUSE, value = cause::class.simpleName.orEmpty())
            "The tie to the process failed while the application let go of it"
        }
    }

    private inline fun write(level: LogLevel, crossinline event: LogEventBuilder.() -> String) {
        val _ = isolated { logger.log(level) { event() } }
    }

    private companion object {
        const val ADDON: String = "addon"
        const val CAUSE: String = "cause"
        const val OWN_ADDONS: Int = 1
    }
}
