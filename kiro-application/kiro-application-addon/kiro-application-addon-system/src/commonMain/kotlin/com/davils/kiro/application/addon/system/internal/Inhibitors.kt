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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.addon.system.InhibitReason
import com.davils.kiro.application.addon.system.InhibitRefusal
import com.davils.kiro.application.addon.system.InhibitResult
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.InhibitionEnding
import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration
import kotlin.time.TimeSource

internal class Inhibitors(
    private val scope: CoroutineScope,
    private val timeSource: TimeSource.WithComparableMarks,
    private val telemetry: SystemTelemetry,
    private val rules: Rules,
) {
    private val guard: Mutex = Mutex()
    private val held: MutableStateFlow<List<HeldInhibition>> = MutableStateFlow(emptyList())
    private var source: PlatformSource = EmptySource
    private var capabilities: Set<SystemCapability> = emptySet()
    private var isClosed: Boolean = false

    val count: Int get() = held.value.size

    suspend fun attach(opened: PlatformSource, supported: Set<SystemCapability>) {
        guard.withLock {
            source = opened
            capabilities = supported
        }
    }

    suspend fun inhibit(holder: AddonId, kind: Inhibition, reason: InhibitReason, timeout: Duration): InhibitResult {
        val effective = rules.settled()
        val longest = effective?.maxInhibition ?: Duration.ZERO
        val policy = InhibitRefusal.Policy.takeIf { effective == null || kind !in effective.inhibitions }
        val limit = InhibitRefusal.Limit.takeIf { !timeout.isPositive() || timeout > longest }
        val unsupported = InhibitRefusal.Unsupported.takeIf { kind.capability !in capabilities }
        val refusal = policy ?: limit ?: unsupported
        val result = refusal?.let { found -> InhibitResult.Refused(found) }
            ?: granted(holder = holder, kind = kind, reason = reason, timeout = timeout)
        if (result is InhibitResult.Refused) {
            telemetry.refused(holder = holder, kind = kind, reason = reason, refusal = result.refusal)
        }
        return result
    }

    fun follow(effective: Effective) {
        held.value.forEach { handle ->
            if (handle.kind !in effective.inhibitions) {
                val _ = handle.end(InhibitionEnding.Revoked)
            }
            handle.shortenTo(scope, effective.maxInhibition)
        }
    }

    suspend fun close() {
        val ending = guard.withLock {
            isClosed = true
            held.value
        }
        ending.forEach { handle -> val _ = handle.end(InhibitionEnding.Stopped) }
    }

    override fun toString(): String = "Inhibitors(held=$count, isClosed=$isClosed)"

    @Suppress("MissingUseCall")
    private suspend fun granted(
        holder: AddonId,
        kind: Inhibition,
        reason: InhibitReason,
        timeout: Duration,
    ): InhibitResult = guard.withLock {
        if (isClosed) return@withLock InhibitResult.Refused(InhibitRefusal.System)
        if (held.value.size >= Limits.MAX_INHIBITIONS) return@withLock InhibitResult.Refused(InhibitRefusal.Limit)
        val opened = attempted { source.inhibit(kind, reason) }.getOrNull()
            ?: return@withLock InhibitResult.Refused(InhibitRefusal.System)
        val handle = HeldInhibition(
            holder = holder,
            kind = kind,
            reason = reason,
            timeout = timeout,
            granted = timeSource.markNow(),
            held = opened,
            onEnd = ::ended,
        )
        held.update { current -> current + handle }
        handle.expireAfter(scope, timeout)
        telemetry.granted(holder = holder, kind = kind, reason = reason, timeout = timeout)
        follow(rules.current)
        InhibitResult.Granted(handle).takeIf { handle.isHeld } ?: InhibitResult.Refused(InhibitRefusal.Policy)
    }

    private fun ended(handle: HeldInhibition, ending: InhibitionEnding) {
        held.update { current -> current - handle }
        telemetry.ended(
            holder = handle.holder,
            kind = handle.kind,
            reason = handle.reason,
            heldFor = handle.heldFor,
            ending = ending,
        )
    }
}
