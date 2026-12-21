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

package com.davils.kiro.application.addon.job.fixture

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.addon.system.Connectivity
import com.davils.kiro.application.addon.system.InhibitReason
import com.davils.kiro.application.addon.system.InhibitRefusal
import com.davils.kiro.application.addon.system.InhibitResult
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.InhibitionHandle
import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.application.addon.system.SystemEvent
import com.davils.kiro.application.addon.system.SystemSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration

internal class FakeSystem(private val refusal: InhibitRefusal? = null) : SystemSession {
    private val flow: MutableSharedFlow<SystemEvent> = MutableSharedFlow(extraBufferCapacity = 16)
    private val held: MutableStateFlow<List<Hold>> = MutableStateFlow(emptyList())

    override val events: Flow<SystemEvent> get() = flow

    override val connectivity: StateFlow<Connectivity> = MutableStateFlow(Connectivity.Unknown)

    override val capabilities: Set<SystemCapability> = setOf(SystemCapability.InhibitSleep)

    val holds: List<Hold> get() = held.value

    suspend fun emit(event: SystemEvent) {
        withTimeout(WAIT) { flow.subscriptionCount.first { count -> count > 0 } }
        flow.emit(event)
    }

    @Suppress("MissingUseCall", "NamedArguments")
    override suspend fun inhibit(
        holder: AddonId,
        kind: Inhibition,
        reason: InhibitReason,
        timeout: Duration,
    ): InhibitResult {
        val refused = refusal ?: return InhibitResult.Granted(held(Hold(holder, kind, reason, timeout)))
        return InhibitResult.Refused(refused)
    }

    private fun held(hold: Hold): Hold {
        add(hold)
        return hold
    }

    private fun add(hold: Hold) {
        held.update { current -> current + hold }
    }

    fun addon(): Addon<*, *, FakeSystem> = createAddon(id = "com.davils.kiro.system") { start { this@FakeSystem } }

    class Hold(
        val holder: AddonId,
        override val kind: Inhibition,
        override val reason: InhibitReason,
        val timeout: Duration,
    ) : InhibitionHandle {
        override var isHeld: Boolean = true
            private set

        override fun close() {
            isHeld = false
        }
    }
}
