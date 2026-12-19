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

package com.davils.kiro.application.addon.translation.config

import com.davils.kiro.application.addon.translation.LanguageChoice
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.core.policy.OnUnknown
import kotlinx.serialization.Serializable

private const val SYSTEM: String = "system"

private const val COUNTRY_LENGTH: Int = 2

private const val AREA_LENGTH: Int = 3

/**
 * The configuration `language` of konfig, version 1: the [LanguageSettings] in `language.yaml`.
 *
 * @since 1.0.0
 */
public val languageConfiguration: ConfigDefinition<LanguageSettings> = configuration("language") {
    policies { onUnknown = OnUnknown.Fail }
    validation { settings ->
        if (!settings.isLanguageValid) fail(settings::language, "must be system or a language tag such as de-AT")
        if (!settings.isRegionValid) fail(settings::region, "must be system or a region such as DE")
    }
}

/**
 * The language of an application as a text holds it.
 *
 * @property language `system` or the tag of a language, such as `de-AT`.
 * @property region `system` or the region whose formats are used, such as `DE`.
 * @since 1.0.0
 */
@Serializable
public class LanguageSettings(public val language: String = SYSTEM, public val region: String = SYSTEM) {
    internal val isLanguageValid: Boolean get() = language == SYSTEM || LanguageTag.ofOrNull(language) != null

    internal val isRegionValid: Boolean
        get() {
            val isCountry = region.length == COUNTRY_LENGTH && region.all { letter -> letter in 'A'..'Z' }
            val isArea = region.length == AREA_LENGTH && region.all { digit -> digit in '0'..'9' }
            return region == SYSTEM || isCountry || isArea
        }

    override fun equals(other: Any?): Boolean =
        other is LanguageSettings && language == other.language && region == other.region

    override fun hashCode(): Int = (language to region).hashCode()

    override fun toString(): String = "LanguageSettings(language=$language, region=$region)"

    internal fun choice(): LanguageChoice = LanguageChoice(
        language = LanguageTag.ofOrNull(language).takeUnless { language == SYSTEM },
        region = region.takeUnless { text -> text == SYSTEM },
    )

    internal companion object {
        fun of(choice: LanguageChoice): LanguageSettings =
            LanguageSettings(language = choice.language?.toString() ?: SYSTEM, region = choice.region ?: SYSTEM)
    }
}
