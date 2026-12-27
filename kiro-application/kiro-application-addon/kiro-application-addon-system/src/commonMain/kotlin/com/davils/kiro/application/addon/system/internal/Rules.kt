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

import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.application.addon.system.SystemConfiguration
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeoutOrNull

internal class Rules(
    private val configuration: SystemConfiguration,
    private val overlays: Extensions<SystemOverlay>,
    private val telemetry: SystemTelemetry,
) {
    private val known: MutableStateFlow<Policy?> = MutableStateFlow(null)

    val current: Effective get() = Effective.of(configuration, latest() ?: Policy.None)

    suspend fun settled(): Effective? {
        val overlay = overlay() ?: return current
        val settled = withTimeoutOrNull(Limits.SETTLE_TIMEOUT) { overlay.policy.filterNotNull().first() }
        val policy = settled?.let(::kept) ?: known.value
        return policy?.let { found -> Effective.of(configuration, found) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun changes(): Flow<Effective> {
        val policies = overlays.values.flatMapLatest { found -> policyOf(found.firstOrNull()?.value) }
        val settled = policies.filterNotNull().distinctUntilChanged()
        return settled.map { policy -> Effective.of(configuration, kept(policy)) }
    }

    override fun toString(): String = "Rules($current)"

    private fun policyOf(overlay: SystemOverlay?): Flow<Policy?> {
        if (overlay == null && known.value != null) telemetry.settingsWithdrawn()
        return overlay?.policy ?: flowOf(null)
    }

    private fun latest(): Policy? {
        val policy = overlay()?.run { policy.value }
        return policy?.let(::kept) ?: known.value
    }

    private fun kept(policy: Policy): Policy {
        known.value = policy
        return policy
    }

    private fun overlay(): SystemOverlay? {
        val found = overlays.values.value
        return found.firstOrNull()?.value
    }
}
