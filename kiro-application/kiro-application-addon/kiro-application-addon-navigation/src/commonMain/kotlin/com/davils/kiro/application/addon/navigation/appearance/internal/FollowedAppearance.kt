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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.appearance.internal

import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.appearance.AppearanceEnforcement
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.core.addon.KeptExtension
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine

internal class FollowedAppearance(sources: Extensions<AppearanceState>) : AppearanceState {
    private val source: KeptExtension<AppearanceState> = KeptExtension(extensions = sources, own = VolatileAppearance())
    private val current: MutableStateFlow<Appearance> = MutableStateFlow(source.current.value.value)
    private val enforced: MutableStateFlow<AppearanceEnforcement> = MutableStateFlow(source.current.enforcement.value)
    private val read: MutableStateFlow<Boolean> = MutableStateFlow(source.current.settled.value)

    override val value: StateFlow<Appearance> = current.asStateFlow()

    override val settled: StateFlow<Boolean> = read.asStateFlow()

    override val enforcement: StateFlow<AppearanceEnforcement> = enforced.asStateFlow()

    override suspend fun change(transform: (Appearance) -> Appearance): Boolean = source.current.change(transform)

    suspend fun follow() {
        source.values.collectLatest { state ->
            val changes = combine(
                flow = state.value,
                flow2 = state.enforcement,
                flow3 = state.settled,
                transform = ::Triple,
            )
            changes.collect { [appearance, enforcement, isRead] ->
                current.value = appearance
                enforced.value = enforcement
                read.value = isRead
            }
        }
    }

    override fun toString(): String = "AppearanceState(${current.value})"
}
