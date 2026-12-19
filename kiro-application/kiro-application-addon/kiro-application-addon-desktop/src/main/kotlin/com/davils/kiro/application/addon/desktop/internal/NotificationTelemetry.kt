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

package com.davils.kiro.application.addon.desktop.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kiro.application.addon.desktop.notification.NotificationEvent
import com.davils.kiro.application.addon.desktop.notification.NotificationRefusal
import com.davils.kiro.application.addon.desktop.notification.NotificationRoute
import com.davils.kiro.ui.window.notification.NotificationObstacle
import com.davils.kollect.core.Family
import com.davils.kollect.core.meter.Counter
import com.davils.konfetti.core.publish.Emitter
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder

internal class NotificationTelemetry(private val context: AddonContext) {
    private val emitter: Emitter<NotificationEvent> = Emitter(context.events, NotificationEvent.TOPIC)
    private val results: Family<Counter> = resultsOf(context)

    fun opened() {
        write(LogLevel.Info) { "The notifications go to the system" }
    }

    fun blocked(obstacle: NotificationObstacle, route: NotificationRoute) {
        write(LogLevel.Warn) {
            field(name = "obstacle", value = obstacle.name)
            field(name = "route", value = route.name)
            "The notifications of the system cannot be used"
        }
    }

    fun sent(route: NotificationRoute) {
        results.with(route.name).increment()
        emit { NotificationEvent.Sent(route) }
        write(LogLevel.Debug) {
            field(name = "route", value = route.name)
            "A notification was sent"
        }
    }

    fun refused(refusal: NotificationRefusal) {
        results.with(refusal.name).increment()
        emit { NotificationEvent.Refused(refusal) }
        write(LogLevel.Info) {
            field(name = "refusal", value = refusal.name)
            "A notification was not sent"
        }
    }

    fun clicked(action: String?) {
        emit { NotificationEvent.Clicked(action) }
    }

    private fun emit(event: () -> NotificationEvent) {
        val _ = emitter.emit(event)
    }

    private inline fun write(level: LogLevel, crossinline event: LogEventBuilder.() -> String) {
        val _ = isolated { context.logger.log(level) { event() } }
    }

    private companion object {
        fun resultsOf(context: AddonContext): Family<Counter> {
            val meter = context.meters.counter("kiro.desktop.notifications") {
                description = "The notifications of the application, by the way they took or why they were refused."
                labelKeys("result")
            }
            return meter.family
        }
    }
}
