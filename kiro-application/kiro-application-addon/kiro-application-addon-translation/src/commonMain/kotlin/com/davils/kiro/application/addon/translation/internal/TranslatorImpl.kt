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

package com.davils.kiro.application.addon.translation.internal

import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.system.SystemEvent
import com.davils.kiro.application.addon.system.SystemSession
import com.davils.kiro.application.addon.translation.LanguageChoice
import com.davils.kiro.application.addon.translation.LanguageStore
import com.davils.kiro.application.addon.translation.TranslationConfiguration
import com.davils.kiro.application.addon.translation.Translator
import com.davils.kiro.application.core.translation.ApplicationTranslation
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.Languages
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class TranslatorImpl(
    private val configuration: TranslationConfiguration,
    system: SystemLocale,
    private val stores: Extensions<LanguageStore>,
) : Translator, ApplicationTranslation {
    private val speaking: Mutex = Mutex()
    private val spoken: MutableStateFlow<Spoken> =
        MutableStateFlow(Spoken(configuration = configuration, system = system))
    private val forgotten: ForgottenLanguage = ForgottenLanguage()
    private val chosen: MutableStateFlow<LanguageChoice> = MutableStateFlow(LanguageChoice())
    private val enforced: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val current: MutableStateFlow<Formats> = MutableStateFlow(spoken.value.formatsOf(LanguageChoice()))

    override val languages: Languages get() = configuration.languages

    override val choices: List<Language>
        get() = languages.all.filter { language -> spoken.value.isOffered(language.tag) }

    override val formats: StateFlow<Formats> = current.asStateFlow()

    override val choice: StateFlow<LanguageChoice> = chosen.asStateFlow()

    override val enforcement: StateFlow<Boolean> = enforced.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    fun follow(scope: CoroutineScope, log: TranslationLog) {
        log.spoken(current.value)
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            stores.values.flatMapLatest { _ -> store().value }.collect { choice -> speak(choice, log) }
        }
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            stores.values.flatMapLatest { _ -> store().enforcement }.collect(enforced::emit)
        }
    }

    fun followSystem(scope: CoroutineScope, session: SystemSession?, log: TranslationLog) {
        val events = session?.events ?: return
        val _ = scope.launch {
            events.filterIsInstance<SystemEvent.LocaleChanged>().collect { event ->
                val system = SystemLocale(languages = event.locales, region = event.region)
                spoken.value = Spoken(configuration = configuration, system = system)
                speak(chosen.value, log)
            }
        }
    }

    override suspend fun choose(choice: LanguageChoice): Boolean = store().keep(choice)

    override fun toString(): String = "Translator(${current.value.language})"

    private fun store(): LanguageStore {
        val extension = stores.values.value.firstOrNull()
        return extension?.value ?: forgotten
    }

    private suspend fun speak(choice: LanguageChoice, log: TranslationLog) {
        speaking.withLock {
            val before = current.value
            val language = spoken.value
            val next = language.formatsOf(choice)
            val missing = choice.language?.takeUnless(language::isOffered)
            if (missing != null) log.notOffered(missing)
            chosen.value = choice
            current.value = next
            if (next != before) log.spoken(next)
        }
    }
}
