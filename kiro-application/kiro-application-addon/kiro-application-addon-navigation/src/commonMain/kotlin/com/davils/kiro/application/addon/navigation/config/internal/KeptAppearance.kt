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

package com.davils.kiro.application.addon.navigation.config.internal

import com.davils.kaml.document.pointer.JsonPointer
import com.davils.kiro.application.addon.config.follow
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.appearance.AppearanceEnforcement
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.config.AppearanceSettings
import com.davils.konfig.store.Config
import com.davils.konfig.store.ConfigResult
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private fun enforcementOf(config: Config<AppearanceSettings>): AppearanceEnforcement {
    val isEnforced = { key: String -> config.isEnforced(JsonPointer.of(key)) }
    return AppearanceEnforcement(
        isModeEnforced = isEnforced("mode"),
        isTextScaleEnforced = isEnforced("textScale"),
        isInterfaceScaleEnforced = isEnforced("interfaceScale"),
        isContrastEnforced = isEnforced("contrast"),
        isMotionEnforced = isEnforced("motion"),
        isLightThemeEnforced = isEnforced("lightTheme"),
        isDarkThemeEnforced = isEnforced("darkTheme"),
    )
}

internal class KeptAppearance(defaults: Appearance) : AppearanceState {
    private val current: MutableStateFlow<Appearance> = MutableStateFlow(defaults)
    private val enforced: MutableStateFlow<AppearanceEnforcement> = MutableStateFlow(AppearanceEnforcement())
    private val kept: MutableStateFlow<Config<AppearanceSettings>?> = MutableStateFlow(null)
    private val read: MutableStateFlow<Boolean> = MutableStateFlow(false)

    override val value: StateFlow<Appearance> = current.asStateFlow()

    override val settled: StateFlow<Boolean> = read.asStateFlow()

    override val enforcement: StateFlow<AppearanceEnforcement> = enforced.asStateFlow()

    fun keep(config: Config<AppearanceSettings>, scope: CoroutineScope) {
        kept.value = config
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            config.follow { settings ->
                current.value = settings.appearance()
                enforced.value = enforcementOf(config)
                read.value = true
            }
        }
    }

    override suspend fun change(transform: (Appearance) -> Appearance): Boolean {
        val config = kept.value ?: return false
        val result = config.update { settings -> AppearanceSettings.of(transform(settings.appearance())) }
        return result is ConfigResult.Applied || result == ConfigResult.Unchanged
    }

    override fun toString(): String = "AppearanceState(${current.value})"
}
