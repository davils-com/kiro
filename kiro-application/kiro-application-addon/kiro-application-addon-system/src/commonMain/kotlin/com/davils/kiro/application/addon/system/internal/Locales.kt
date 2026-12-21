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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.translation.core.tag.LanguageTag

private val Region: Regex = Regex("[A-Z]{2}|[0-9]{3}")

internal class Locales(val languages: List<LanguageTag>, val region: String?) {
    override fun equals(other: Any?): Boolean =
        other is Locales && other.languages == languages && other.region == region

    override fun hashCode(): Int = listOf(languages, region).hashCode()

    override fun toString(): String = "Locales(languages=${languages.size})"

    companion object {
        fun of(reading: LocaleReading): Locales {
            val named = reading.languages.take(Limits.MAX_LOCALES)
            val bounded = named.filter { language -> language.length <= Limits.MAX_NAME_LENGTH }
            val tags = bounded.mapNotNull(LanguageTag::ofOrNull).distinct()
            val region = reading.region?.run { uppercase().takeIf(Region::matches) }
            return Locales(languages = tags, region = region ?: tags.firstNotNullOfOrNull(LanguageTag::region))
        }
    }
}
