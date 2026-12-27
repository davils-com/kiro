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

package com.davils.kiro.application.addon.translation.internal

import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.system.SystemEvent
import com.davils.kiro.application.addon.system.SystemSession
import com.davils.kiro.application.addon.translation.LanguageChoice
import com.davils.kiro.application.addon.translation.LanguageStore
import com.davils.kiro.application.addon.translation.TranslationConfiguration
import com.davils.kiro.application.addon.translation.Translator
import com.davils.kiro.application.core.addon.FollowedAddon
import com.davils.kiro.application.core.addon.KeptExtension
import com.davils.kiro.application.core.translation.ApplicationTranslation
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.Languages
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class TranslatorImpl(
    private val configuration: TranslationConfiguration,
    system: SystemLocale,
    stores: Extensions<LanguageStore>,
) : Translator, ApplicationTranslation {
    private val speaking: Mutex = Mutex()
    private val spoken: MutableStateFlow<Spoken> =
        MutableStateFlow(Spoken(configuration = configuration, system = system))
    private val store: KeptExtension<LanguageStore> = KeptExtension(extensions = stores, own = ForgottenLanguage())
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
            store.values.flatMapLatest { store -> store.value }.collect { choice ->
                speak(log) { chosen.value = choice }
            }
        }
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            store.values.flatMapLatest { store -> store.enforcement }.collect(enforced::emit)
        }
    }

    fun followSystem(scope: CoroutineScope, system: FollowedAddon<SystemSession>, log: TranslationLog) {
        val _ = system.follow(scope)
        val _ = scope.launch { system.values.collectLatest { session -> session?.let { found -> heard(found, log) } } }
    }

    override suspend fun choose(choice: LanguageChoice): Boolean = store.current.keep(choice)

    override fun toString(): String = "Translator(${current.value.language})"

    private suspend fun heard(session: SystemSession, log: TranslationLog): Unit = coroutineScope {
        val _ = launch(start = CoroutineStart.UNDISPATCHED) {
            session.events.filterIsInstance<SystemEvent.LocaleChanged>().collect { event ->
                speak(log) { spoken.value = spoken.value.changedTo(languages = event.locales, region = event.region) }
            }
        }
        val known = session.locales.first { languages -> languages.isNotEmpty() }
        speak(log) { spoken.value = spoken.value.startedWith(known) }
    }

    private suspend fun speak(log: TranslationLog, change: () -> Unit) {
        speaking.withLock {
            change()
            val choice = chosen.value
            val before = current.value
            val language = spoken.value
            val next = language.formatsOf(choice)
            val missing = choice.language?.takeUnless(language::isOffered)
            if (missing != null) log.notOffered(missing)
            current.value = next
            if (next != before) log.spoken(next)
        }
    }
}
