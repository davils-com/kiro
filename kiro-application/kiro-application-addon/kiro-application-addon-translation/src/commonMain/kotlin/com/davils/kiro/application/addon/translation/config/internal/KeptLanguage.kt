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

package com.davils.kiro.application.addon.translation.config.internal

import com.davils.kaml.document.pointer.JsonPointer
import com.davils.kiro.application.addon.config.follow
import com.davils.kiro.application.addon.translation.LanguageChoice
import com.davils.kiro.application.addon.translation.LanguageStore
import com.davils.kiro.application.addon.translation.config.LanguageSettings
import com.davils.konfig.store.Config
import com.davils.konfig.store.ConfigResult
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private val LANGUAGE: JsonPointer = JsonPointer.of("language")

internal class KeptLanguage : LanguageStore {
    private val current: MutableStateFlow<LanguageChoice> = MutableStateFlow(LanguageChoice())
    private val enforced: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val kept: MutableStateFlow<Config<LanguageSettings>?> = MutableStateFlow(null)

    override val value: StateFlow<LanguageChoice> = current.asStateFlow()

    override val enforcement: StateFlow<Boolean> = enforced.asStateFlow()

    fun keep(config: Config<LanguageSettings>, scope: CoroutineScope) {
        kept.value = config
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            config.follow { settings ->
                current.value = settings.choice()
                enforced.value = config.isEnforced(LANGUAGE)
            }
        }
    }

    override suspend fun keep(choice: LanguageChoice): Boolean {
        val config = kept.value ?: return false
        val result = config.update { _ -> LanguageSettings.of(choice) }
        return result is ConfigResult.Applied || result == ConfigResult.Unchanged
    }

    override fun toString(): String = "KeptLanguage(${current.value})"
}
