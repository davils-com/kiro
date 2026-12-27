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

package com.davils.kiro.application.addon.instance.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.instance.ForwardRejection
import com.davils.kiro.application.addon.instance.HandoffFailure
import com.davils.kiro.application.addon.instance.InstanceEvent
import com.davils.kiro.application.addon.instance.InstanceRole
import com.davils.kiro.application.core.activation.ActivationResult
import com.davils.kollect.core.Family
import com.davils.kollect.core.meter.Counter
import com.davils.konfetti.core.publish.Emitter
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder
import kotlinx.coroutines.flow.MutableStateFlow

private const val COUNT: String = "count"

private const val OUTCOME: String = "outcome"

private const val REJECTION: String = "rejection"

internal class InstanceTelemetry(private val context: AddonContext) {
    private val emitter: Emitter<InstanceEvent> = Emitter(context.events, InstanceEvent.TOPIC)
    private val unbound: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val forwards: Family<Counter> = counterOf(
        name = "kiro.instance.forwards",
        text = "The handoffs of later starts that this instance passed on to the application",
        label = OUTCOME,
    )
    private val rejections: Family<Counter> = counterOf(
        name = "kiro.instance.rejections",
        text = "The handoffs and connections that this instance refused",
        label = REJECTION,
    )

    fun health(): HealthStatus = HealthStatus.Degraded.takeIf { _ -> unbound.value } ?: HealthStatus.Up

    fun elected(role: InstanceRole) {
        write(LogLevel.Info) {
            field(name = "role", value = role.name)
            "This instance runs the application".takeIf { _ -> role == InstanceRole.Primary }
                ?: "Another instance runs the application"
        }
        emit { InstanceEvent.Elected(role) }
    }

    fun independent() {
        write(LogLevel.Info) { "The application may run more than once, so no instance is elected" }
    }

    fun ignored(count: Int) {
        if (count == 0) return
        write(LogLevel.Warn) {
            field(name = COUNT, value = count)
            "The start carried arguments the application does not take, so they were left out"
        }
        emit { InstanceEvent.Ignored(count) }
    }

    fun unbound(reason: String) {
        unbound.value = true
        write(LogLevel.Error) {
            field(name = "reason", value = reason)
            "The local server of this instance cannot be opened, so later starts cannot hand over to it"
        }
    }

    fun unforwarded() {
        write(LogLevel.Warn) { "The settings disabled forwarding, so later starts end without handing over" }
    }

    fun forwarded(count: Int, outcome: ActivationResult) {
        forwards.with(outcome.name).increment()
        write(LogLevel.Info) {
            field(name = COUNT, value = count)
            field(name = OUTCOME, value = outcome.name)
            "A later start handed over to this instance"
        }
        emit { InstanceEvent.Forwarded(count, outcome) }
    }

    fun rejected(rejection: ForwardRejection) {
        rejections.with(rejection.name).increment()
        write(LogLevel.Warn) {
            field(name = REJECTION, value = rejection.name)
            "A handoff of a later start was refused"
        }
        emit { InstanceEvent.Rejected(rejection) }
    }

    fun mismatched(protocol: Int) {
        write(LogLevel.Warn) {
            field(name = "protocol", value = protocol)
            "The other side speaks another version of the protocol"
        }
        emit { InstanceEvent.ProtocolMismatch(protocol) }
    }

    fun handedOver(isConcluding: Boolean) {
        write(LogLevel.Info) {
            "This start handed over to the running instance and ends".takeIf { _ -> isConcluding }
                ?: "This start handed over to the leading instance"
        }
    }

    fun waiting() {
        write(LogLevel.Info) { "The running instance shuts down, so this start waits for it to end" }
    }

    fun lost(count: Int) {
        if (count == 0) return
        write(LogLevel.Error) {
            field(name = COUNT, value = count)
            "The application ended or refused before it took handoffs this instance had accepted"
        }
        emit { InstanceEvent.Rejected(ForwardRejection.Refused) }
    }

    fun duplicate() {
        write(LogLevel.Info) { "Another instance runs and forwarding is disabled, so this start ends" }
    }

    fun handoffFailed(failure: HandoffFailure, rejection: ForwardRejection?) {
        write(LogLevel.Error) {
            field(name = "failure", value = failure.name)
            field(name = REJECTION, value = rejection?.name)
            "This start could not hand over to the running instance, so it fails closed"
        }
        emit { InstanceEvent.HandoffFailed(failure) }
    }

    private fun counterOf(name: String, text: String, label: String): Family<Counter> {
        val registration = context.meters.counter(name) {
            description = text
            labelKeys(label)
        }
        return registration.family
    }

    private fun emit(event: () -> InstanceEvent) {
        val _ = emitter.emit(event)
    }

    private inline fun write(level: LogLevel, crossinline event: LogEventBuilder.() -> String) {
        val _ = isolated { context.logger.log(level) { event() } }
    }
}
