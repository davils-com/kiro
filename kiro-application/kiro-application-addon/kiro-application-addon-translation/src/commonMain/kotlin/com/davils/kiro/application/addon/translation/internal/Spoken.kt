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
import com.davils.kiro.translation.core.tag.LanguageTag

internal class Spoken(private val configuration: TranslationConfiguration, private val system: SystemLocale) {
    fun formatsOf(choice: LanguageChoice): Formats {
        val languages = configuration.languages
        val wanted = listOfNotNull(choice.language) + system.languages
        val language = languages.negotiate(wanted = wanted, isDraftAllowed = configuration.isDraftAllowed)
        return Formats(
            language = language ?: languages.source,
            region = choice.region ?: system.region,
            isDraftAllowed = configuration.isDraftAllowed,
        )
    }

    fun isOffered(tag: LanguageTag): Boolean {
        val language = configuration.languages.find(tag)
        return language != null && (configuration.isDraftAllowed || !language.isDraft)
    }
}
