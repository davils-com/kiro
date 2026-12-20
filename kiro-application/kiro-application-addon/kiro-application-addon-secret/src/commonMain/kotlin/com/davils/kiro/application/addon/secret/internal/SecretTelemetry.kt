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
package com.davils.kiro.application.addon.secret.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kiro.application.addon.secret.Protection
import com.davils.kiro.application.addon.secret.SecretEvent
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.VaultState
import com.davils.kollect.core.Family
import com.davils.kollect.core.meter.Counter
import com.davils.konfetti.core.publish.Emitter
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder

internal class SecretTelemetry(private val context: AddonContext) {
    private val emitter: Emitter<SecretEvent> = Emitter(context.events, SecretEvent.TOPIC)
    private val accesses: Family<Counter> = accessesOf(context)

    fun accessed(action: String, outcome: String) {
        accesses.with(action, outcome).increment()
    }

    fun emit(event: () -> SecretEvent) {
        val _ = emitter.emit(event)
    }

    fun opened(protection: Protection, secrets: Int) {
        val isWeak = protection < Protection.Keychain
        write(LogLevel.Warn.takeIf { isWeak } ?: LogLevel.Info) {
            field(name = PROTECTION, value = protection.name)
            field(name = "secrets", value = secrets)
            "The vault opened behind a weaker protection than a keychain".takeIf { isWeak } ?: "The vault opened"
        }
        emit { SecretEvent.StateChanged(VaultState.Open) }
    }

    fun locked() {
        write(LogLevel.Info) { "The vault is locked" }
        emit { SecretEvent.StateChanged(VaultState.Locked) }
    }

    fun unusable(failure: SecretFailure) {
        write(LogLevel.Error) {
            field(name = FAILURE, value = failure.name)
            "The vault cannot be opened"
        }
        emit { SecretEvent.StateChanged(VaultState.Unusable(failure)) }
    }

    fun unremembered(failure: SecretFailure) {
        write(LogLevel.Warn) {
            field(name = FAILURE, value = failure.name)
            "The keychain did not take the revision of the vault and is told again the next time"
        }
    }

    fun obstructed() {
        write(LogLevel.Warn) {
            "The keychain is called without --enable-native-access, which a coming version of the JDK refuses"
        }
    }

    fun asking() {
        write(LogLevel.Info) { "The vault waits for a passphrase, which counts against the time of the start" }
    }

    fun auditChanged(isFailing: Boolean) {
        val level = LogLevel.Error.takeIf { isFailing } ?: LogLevel.Info
        write(level) {
            "The audit trail cannot be written".takeIf { isFailing } ?: "The audit trail is written again"
        }
    }

    override fun toString(): String = "SecretTelemetry(${context.id.value})"

    private inline fun write(level: LogLevel, crossinline event: LogEventBuilder.() -> String) {
        val _ = isolated { context.logger.log(level) { event() } }
    }

    private companion object {
        const val PROTECTION: String = "protection"

        const val FAILURE: String = "failure"

        fun accessesOf(context: AddonContext): Family<Counter> {
            val meter = context.meters.counter("kiro.secrets.accesses") {
                description = "What was done with the vault, by how it ended."
                labelKeys("action", "outcome")
            }
            return meter.family
        }
    }
}
