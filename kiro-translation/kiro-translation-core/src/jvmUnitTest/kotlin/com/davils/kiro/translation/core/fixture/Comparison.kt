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

package com.davils.kiro.translation.core.fixture

import com.davils.kiro.translation.core.format.Formats
import com.ibm.icu.util.ULocale

internal object Comparison {
    private const val ROOT: String = "und"

    private val locales: List<String> by lazy {
        val available = ULocale.getAvailableLocales()
        val known = available.map(ULocale::toLanguageTag).toSet()
        Cldr.database.locales.filter { tag -> tag != ROOT && tag in known }
    }

    val count: Int get() = locales.size

    fun differing(compare: (formats: Formats, locale: ULocale) -> List<Pair<String, String>>): Set<String> {
        val different = locales.filter { tag ->
            val pairs = compare(Cldr.formatsOf(tag), ULocale.forLanguageTag(tag))
            pairs.any { (mine, theirs) -> mine != theirs }
        }
        return different.toSet()
    }
}
