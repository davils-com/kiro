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

package com.davils.kiro.application.addon.shortcut.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kiro.application.addon.shortcut.ShortcutEvent
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.internal.KeymapObserver
import com.davils.kiro.application.addon.shortcut.keymap.FindingSeverity
import com.davils.kiro.application.addon.shortcut.keymap.KeymapFinding
import com.davils.knot.failure.FailureOrigin
import com.davils.kollect.core.meter.Gauge
import com.davils.konfetti.core.publish.Emitter
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder

internal class Telemetry(private val context: AddonContext) : KeymapObserver {
    private val emitter: Emitter<ShortcutEvent> = Emitter(context.events, ShortcutEvent.TOPIC)
    private val conflicts: Gauge = conflictsOf(context)
    private var known: Set<KeymapFinding> = emptySet()

    fun found(findings: List<KeymapFinding>) {
        val fresh = findings.filterNot { finding -> finding in known }
        val gone = known - findings.toSet()
        known = findings.toSet()
        conflicts.set(findings.count { finding -> finding.rival != null && isProblem(finding) }.toDouble())
        fresh.forEach { finding -> tell(finding) }
        val isSettled = gone.any(::isProblem) && findings.none(::isProblem)
        if (isSettled) write(LogLevel.Info) { "The shortcuts have no conflict any more" }
    }

    override fun started(action: ShortcutAction) {
        emit { ShortcutEvent.Started(action.id) }
        write(LogLevel.Debug) {
            field(name = ACTION, value = action.id)
            "A shortcut started an action"
        }
    }

    override fun denied(action: ShortcutAction) {
        emit { ShortcutEvent.Denied(action.id) }
        write(LogLevel.Info) {
            field(name = ACTION, value = action.id)
            "A shortcut was denied, because the principal lacks a role"
        }
    }

    override fun failed(action: ShortcutAction, cause: Throwable) {
        failed(call = action.id, cause = cause)
    }

    override fun failed(call: String, cause: Throwable) {
        context.failures.submit(cause, FailureOrigin.Component(kind = ORIGIN, name = call))
        write(LogLevel.Warn) {
            field(name = "call", value = call)
            field(name = "cause", value = cause::class.simpleName.orEmpty())
            "Code of the application failed and was contained"
        }
    }

    override fun misplaced(action: ShortcutAction) {
        write(LogLevel.Warn) {
            field(name = ACTION, value = action.id)
            field(name = CONTEXT, value = action.context?.id.orEmpty())
            "A shortcut is handled outside of its context and never starts"
        }
    }

    override fun toString(): String = "Telemetry(${context.id.value})"

    private fun tell(finding: KeymapFinding) {
        emit { ShortcutEvent.Found(finding) }
        write(levelOf(finding.kind.severity)) {
            field(name = "kind", value = finding.kind.name)
            finding.action?.let { action -> field(name = ACTION, value = action) }
            finding.rival?.let { rival -> field(name = "rival", value = rival) }
            finding.context?.let { found -> field(name = CONTEXT, value = found) }
            finding.binding?.let { binding -> field(name = "binding", value = binding.text) }
            field(name = "source", value = finding.source.name)
            messageOf(finding)
        }
    }

    private fun emit(event: () -> ShortcutEvent) {
        val _ = emitter.emit(event)
    }

    private inline fun write(level: LogLevel, crossinline event: LogEventBuilder.() -> String) {
        val _ = isolated { context.logger.log(level) { event() } }
    }

    private companion object {
        const val ORIGIN: String = "shortcut"

        const val ACTION: String = "action"

        const val CONTEXT: String = "context"

        fun conflictsOf(context: AddonContext): Gauge {
            val meter = context.meters.gauge("kiro.shortcuts.conflicts") {
                description = "The bindings that do not work, because another action has their keys."
            }
            return meter.family.with()
        }

        fun isProblem(finding: KeymapFinding): Boolean = finding.kind.severity != FindingSeverity.Info

        fun levelOf(severity: FindingSeverity): LogLevel = when (severity) {
            FindingSeverity.Info -> LogLevel.Debug
            FindingSeverity.Warning, FindingSeverity.Error -> LogLevel.Warn
        }

        fun messageOf(finding: KeymapFinding): String {
            val isConflict = finding.rival != null && isProblem(finding)
            return "Two shortcuts are in conflict".takeIf { isConflict } ?: "A shortcut needs attention"
        }
    }
}
