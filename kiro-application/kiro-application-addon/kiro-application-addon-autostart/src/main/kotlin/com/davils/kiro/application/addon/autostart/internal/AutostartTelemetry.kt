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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kiro.application.addon.autostart.AutostartEvent
import com.davils.kiro.application.addon.autostart.AutostartRefusal
import com.davils.kiro.application.addon.autostart.AutostartState
import com.davils.konfetti.core.publish.Emitter
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder

internal class AutostartTelemetry(private val context: AddonContext) {
    private val emitter: Emitter<AutostartEvent> = Emitter(context.events, AutostartEvent.TOPIC)

    fun opened(state: AutostartState) {
        write(levelOf(state)) {
            field(name = "state", value = "$state")
            "The autostart entry was read"
        }
    }

    fun changed(state: AutostartState) {
        write(levelOf(state)) {
            field(name = "state", value = "$state")
            "The autostart changed its state"
        }
        emit { AutostartEvent.StateChanged(state) }
    }

    fun repaired() {
        write(LogLevel.Info) { "The autostart entry differed from the wish and was repaired" }
        emit { AutostartEvent.Repaired() }
    }

    fun tampered() {
        write(LogLevel.Warn) { "The autostart entry pointed elsewhere and was replaced or removed" }
        emit { AutostartEvent.Tampered() }
    }

    fun enabled() {
        write(LogLevel.Info) { "The autostart was enabled" }
        emit { AutostartEvent.Enabled() }
    }

    fun disabled() {
        write(LogLevel.Info) { "The autostart was disabled" }
        emit { AutostartEvent.Disabled() }
    }

    fun refused(refusal: AutostartRefusal) {
        write(LogLevel.Warn) {
            field(name = "refusal", value = refusal.name)
            "A change of the autostart was refused"
        }
        emit { AutostartEvent.Refused(refusal) }
    }

    fun withdrawn() {
        write(LogLevel.Warn) { "The settings of the autostart were withdrawn, so the last of them still apply" }
    }

    fun wishLeft() {
        write(LogLevel.Error) { "A refused change of the autostart could not be taken out of the settings again" }
    }

    override fun toString(): String = "AutostartTelemetry"

    private fun levelOf(state: AutostartState): LogLevel =
        LogLevel.Error.takeIf { state is AutostartState.Broken } ?: LogLevel.Info

    private fun emit(event: () -> AutostartEvent) {
        val _ = emitter.emit(event)
    }

    private inline fun write(level: LogLevel, crossinline event: LogEventBuilder.() -> String) {
        val _ = isolated { context.logger.log(level) { event() } }
    }
}
