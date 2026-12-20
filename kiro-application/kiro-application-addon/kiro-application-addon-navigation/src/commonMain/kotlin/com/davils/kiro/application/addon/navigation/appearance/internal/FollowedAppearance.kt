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

package com.davils.kiro.application.addon.navigation.appearance.internal

import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.appearance.AppearanceEnforcement
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine

internal class FollowedAppearance(private val sources: Extensions<AppearanceState>) : AppearanceState {
    private val own: AppearanceState = VolatileAppearance()

    private val source: AppearanceState
        get() {
            val extension = sources.values.value.firstOrNull()
            return extension?.value ?: own
        }

    private val current: MutableStateFlow<Appearance> = MutableStateFlow(source.value.value)
    private val enforced: MutableStateFlow<AppearanceEnforcement> = MutableStateFlow(source.enforcement.value)

    override val value: StateFlow<Appearance> = current.asStateFlow()

    override val enforcement: StateFlow<AppearanceEnforcement> = enforced.asStateFlow()

    override suspend fun change(transform: (Appearance) -> Appearance): Boolean = source.change(transform)

    suspend fun follow() {
        sources.values.collectLatest { found ->
            val state = found.firstOrNull()?.value ?: own
            combine(state.value, state.enforcement, ::Pair).collect { [appearance, enforcement] ->
                current.value = appearance
                enforced.value = enforcement
            }
        }
    }

    override fun toString(): String = "AppearanceState(${current.value})"
}
