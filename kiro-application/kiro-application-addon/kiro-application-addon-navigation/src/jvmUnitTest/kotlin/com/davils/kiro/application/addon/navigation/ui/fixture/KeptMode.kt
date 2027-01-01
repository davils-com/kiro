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

package com.davils.kiro.application.addon.navigation.ui.fixture

import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.appearance.AppearanceEnforcement
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

internal class KeptMode(isRead: Boolean = true) : AppearanceState {
    private val current: MutableStateFlow<Appearance> = MutableStateFlow(Appearance())

    private val read: MutableStateFlow<Boolean> = MutableStateFlow(isRead)

    override val value: StateFlow<Appearance> get() = current

    override val settled: StateFlow<Boolean> get() = read

    override val enforcement: StateFlow<AppearanceEnforcement> = MutableStateFlow(AppearanceEnforcement())

    override suspend fun change(transform: (Appearance) -> Appearance): Boolean {
        current.update(transform)
        return true
    }

    fun read(mode: ColorMode) {
        current.update { shown -> shown.copy(mode = mode) }
        read.value = true
    }
}
