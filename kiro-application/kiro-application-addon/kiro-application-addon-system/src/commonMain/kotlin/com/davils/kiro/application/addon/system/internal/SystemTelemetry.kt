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

package com.davils.kiro.application.addon.system.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.system.InhibitReason
import com.davils.kiro.application.addon.system.InhibitRefusal
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.InhibitionEnding
import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.application.addon.system.SystemAudit
import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.application.addon.system.SystemEvent
import com.davils.kiro.application.addon.system.SystemEventKind
import com.davils.konfetti.core.publish.Emitter
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration
import kotlin.time.TimeMark

private const val KIND: String = "kind"

private const val HOLDER: String = "holder"

private const val INHIBITION: String = "inhibition"

private const val REASON: String = "reason"

private const val DROPPED: String = "dropped"

private const val REFUSED: String = "refused"

internal class SystemTelemetry(private val context: AddonContext, private val memory: Duration = Limits.GAP_MEMORY) {
    private val events: Emitter<SystemEvent> = Emitter(context.events, SystemEvent.TOPIC)
    private val audits: Emitter<SystemAudit> = Emitter(context.events, SystemAudit.TOPIC)
    private val gaps: MutableStateFlow<Map<String, TimeMark>> = MutableStateFlow(emptyMap())
    private val broken: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val lost: MutableStateFlow<Boolean> = MutableStateFlow(false)

    fun health(): HealthStatus {
        val isGap = gaps.value.values.any { since -> since.elapsedNow() < memory }
        val isDegraded = broken.value || lost.value || isGap
        return HealthStatus.Degraded.takeIf { isDegraded } ?: HealthStatus.Up
    }

    fun opened(capabilities: Set<SystemCapability>) {
        write(LogLevel.Info) {
            capabilities(capabilities)
            "The system tells and does what its platform supports"
        }
    }

    fun changed(capabilities: Set<SystemCapability>) {
        write(LogLevel.Warn) {
            capabilities(capabilities)
            "What the system tells and does changed"
        }
    }

    fun unavailable(capability: SystemCapability, cause: Throwable?) {
        write(LogLevel.Warn) {
            field(name = "capability", value = capability.name)
            field(name = "cause", value = cause?.run { this::class.simpleName } ?: REFUSED)
            "A source of the system could not be opened, so its events are missing"
        }
    }

    fun settingsWithdrawn() {
        write(LogLevel.Warn) { "The settings of the system are gone, so the last ones stay in force" }
    }

    fun openFailed() {
        broken.value = true
        write(LogLevel.Error) { "The sources of the system could not be opened, so only the detector runs" }
    }

    fun reachable(isReachable: Boolean) {
        lost.value = !isReachable
        val level = LogLevel.Info.takeIf { isReachable } ?: LogLevel.Error
        write(level) {
            "The bus of the system is back".takeIf { isReachable }
                ?: "The bus of the system is gone, so its events are missing until it is back"
        }
    }

    fun published(event: SystemEvent) {
        val _ = events.emit { event }
        write(LogLevel.Info) {
            field(name = KIND, value = event::class.simpleName.orEmpty())
            field(name = "source", value = event.source.name)
            "The system changed"
        }
    }

    fun unreported(kind: SystemEventKind) {
        remember(kind.name)
        write(LogLevel.Warn) {
            field(name = KIND, value = kind.name)
            "The detector noticed a change the system claims to tell but did not"
        }
    }

    fun reported(kind: SystemEventKind) {
        gaps.update { found -> found - kind.name }
    }

    fun unknownZone() {
        write(LogLevel.Warn) { "The system named a time zone that is not known, so it was left out" }
    }

    fun dropped(count: Int) {
        remember(DROPPED)
        write(LogLevel.Warn) {
            field(name = "count", value = count)
            "The system sent more than the addon could take, so signals were left out"
        }
    }

    fun granted(holder: AddonId, kind: Inhibition, reason: InhibitReason, timeout: Duration) {
        write(LogLevel.Info) {
            inhibition(holder, kind, reason)
            field(name = "timeout", value = timeout.toString())
            "An inhibitor was granted"
        }
        val _ = audits.emit {
            SystemAudit.InhibitionGranted(holder = holder, inhibition = kind, reason = reason, timeout = timeout)
        }
    }

    fun ended(holder: AddonId, kind: Inhibition, reason: InhibitReason, heldFor: Duration, ending: InhibitionEnding) {
        write(LogLevel.Info) {
            inhibition(holder, kind, reason)
            field(name = "heldFor", value = heldFor.toString())
            field(name = "ending", value = ending.name)
            "An inhibitor ended"
        }
        val _ = audits.emit {
            SystemAudit.InhibitionEnded(
                holder = holder,
                inhibition = kind,
                reason = reason,
                heldFor = heldFor,
                ending = ending,
            )
        }
    }

    fun refused(holder: AddonId, kind: Inhibition, reason: InhibitReason, refusal: InhibitRefusal) {
        write(LogLevel.Warn) {
            inhibition(holder, kind, reason)
            field(name = "refusal", value = refusal.name)
            "An inhibitor was refused"
        }
        val _ = audits.emit {
            SystemAudit.InhibitionRefused(holder = holder, inhibition = kind, reason = reason, refusal = refusal)
        }
    }

    fun suspendTasks(total: Int, overran: Int, failed: Int, leftOut: Int) {
        val level = LogLevel.Warn.takeIf { overran + failed + leftOut > 0 } ?: LogLevel.Info
        write(level) {
            field(name = "total", value = total)
            field(name = "overran", value = overran)
            field(name = "failed", value = failed)
            field(name = "leftOut", value = leftOut)
            "The tasks before a sleep ended and the sleep was let go"
        }
        if (overran > 0) {
            val _ = audits.emit { SystemAudit.SuspendTasksOverran(overran, total) }
        }
    }

    fun shutdownStarted() {
        write(LogLevel.Info) { "The system shuts down, so the application shuts down as well" }
    }

    override fun toString(): String = "SystemTelemetry(health=${health()})"

    private fun remember(gap: String) {
        gaps.update { found -> found + (gap to context.timeSource.markNow()) }
    }

    private fun LogEventBuilder.capabilities(capabilities: Set<SystemCapability>) {
        val missing = SystemCapability.entries - capabilities
        field(name = "supported", value = capabilities.size)
        field(name = "missing", value = missing.joinToString(separator = ","))
    }

    private fun LogEventBuilder.inhibition(holder: AddonId, kind: Inhibition, reason: InhibitReason) {
        field(name = HOLDER, value = holder.value)
        field(name = INHIBITION, value = kind.name)
        field(name = REASON, value = reason.code)
    }

    private inline fun write(level: LogLevel, crossinline event: LogEventBuilder.() -> String) {
        val _ = isolated { context.logger.log(level) { event() } }
    }
}
