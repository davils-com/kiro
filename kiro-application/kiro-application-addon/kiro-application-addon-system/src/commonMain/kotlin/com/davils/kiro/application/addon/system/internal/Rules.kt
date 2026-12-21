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
) {
    val current: Effective get() = Effective.of(configuration, overlay()?.run { policy.value } ?: Policy.None)

    suspend fun settled(): Effective? {
        val overlay = overlay() ?: return current
        val policy = withTimeoutOrNull(Limits.SETTLE_TIMEOUT) { overlay.policy.filterNotNull().first() }
        return policy?.let { found -> Effective.of(configuration, found) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun changes(): Flow<Effective> {
        val policies = overlays.values.flatMapLatest { found ->
            found.firstOrNull()?.run { value.policy } ?: flowOf(null)
        }
        val settled = policies.filterNotNull().distinctUntilChanged()
        return settled.map { policy -> Effective.of(configuration, policy) }
    }

    override fun toString(): String = "Rules($current)"

    private fun overlay(): SystemOverlay? {
        val found = overlays.values.value
        return found.firstOrNull()?.value
    }
}
