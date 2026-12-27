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
import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.addon.AddonEvent
import com.davils.kaddon.core.addon.AddonId
import com.davils.knot.failure.FailureHandler
import com.davils.knot.failure.FailureOrigin
import com.davils.konfetti.core.EventBus
import com.davils.konfetti.core.consume.Consumption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration

internal class AddonStops(private val failures: FailureHandler) {
    private val broken: MutableStateFlow<Set<AddonId>> = MutableStateFlow(emptySet())
    private var attached: Consumption.Attached? = null

    fun follow(host: Host, events: EventBus) {
        val consumption = events[AddonEvent.TOPIC].consume(name = "kiro.${host.identity.name}.stops") {
            handle { envelope ->
                val stopped = envelope.payload as? AddonEvent.Stopped
                val isUnload = host.state.value == HostState.Running && !host.shutdown.isStarted
                val id = stopped?.takeIf { found -> !found.isClean && !isUnload }?.addon
                if (id != null) broken.update { found -> found + id }
            }
        }
        attached = consumption as? Consumption.Attached
    }

    suspend fun verify(limit: Duration) {
        val _ = attached?.run { consumer.drain(limit) }
        val found = broken.value
        found.forEach { id -> failures.submit(failureOf(id), FailureOrigin.Component(kind = ADDON, name = id.value)) }
        check(found.isEmpty()) { "Addons did not stop cleanly: ${found.joinToString()}" }
    }

    private fun failureOf(id: AddonId): Throwable =
        IllegalStateException("The addon $id failed while it stopped, or it ran out of time")

    private companion object {
        const val ADDON: String = "addon"
    }
}
