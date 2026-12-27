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

import com.davils.kiro.application.addon.translation.LanguageChoice
import com.davils.kiro.application.addon.translation.TranslationConfiguration
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.tag.LanguageTag

internal class Spoken(private val configuration: TranslationConfiguration, private val system: SystemLocale) {
    fun formatsOf(choice: LanguageChoice): Formats {
        val languages = configuration.languages
        val wanted = listOfNotNull(choice.language) + system.languages
        return Formats(
            language = closestTo(wanted) ?: languages.source,
            region = choice.region ?: system.region,
            isDraftAllowed = configuration.isDraftAllowed,
        )
    }

    fun changedTo(languages: List<LanguageTag>, region: String?): Spoken {
        val isSame = system.reported?.let { known -> known == languages } ?: isFirstOf(languages)
        val wishes = system.languages.takeIf { isSame } ?: languages
        val changed = SystemLocale(languages = wishes, region = region, reported = languages)
        return Spoken(configuration = configuration, system = changed)
    }

    fun startedWith(languages: List<LanguageTag>): Spoken {
        if (system.reported != null) return this
        val locale = SystemLocale(languages = languages, region = system.region)
        return Spoken(configuration = configuration, system = locale)
    }

    fun isOffered(tag: LanguageTag): Boolean {
        val language = configuration.languages.find(tag)
        return language != null && (configuration.isDraftAllowed || !language.isDraft)
    }

    private fun isFirstOf(languages: List<LanguageTag>): Boolean {
        val first = languages.take(1)
        val isSameLanguage = first.map(LanguageTag::language) == system.languages.map(LanguageTag::language)
        return isSameLanguage && closestTo(first) == closestTo(system.languages)
    }

    private fun closestTo(wanted: List<LanguageTag>): Language? =
        configuration.languages.negotiate(wanted = wanted, isDraftAllowed = configuration.isDraftAllowed)
}
