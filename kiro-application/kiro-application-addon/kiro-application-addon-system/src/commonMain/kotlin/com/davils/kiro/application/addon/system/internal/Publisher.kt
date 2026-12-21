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

import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.application.addon.system.SystemEvent
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

internal class Publisher(private val rules: Rules, private val telemetry: SystemTelemetry) {
    private val flow: MutableSharedFlow<SystemEvent> =
        MutableSharedFlow(extraBufferCapacity = Limits.EVENT_BUFFER, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    val events: SharedFlow<SystemEvent> = flow.asSharedFlow()

    fun publish(event: SystemEvent) {
        if (!rules.current.isOn(event.kind)) return
        val _ = flow.tryEmit(event)
        telemetry.published(event)
    }

    override fun toString(): String = "Publisher(collectors=${flow.subscriptionCount.value})"
}
