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

package com.davils.kiro.translation.core.locale.internal

import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LanguageMatching
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.core.annotation.DavilsInternal

internal class Negotiation(private val offered: List<Language>, private val matching: LanguageMatching) {
    fun languageFor(wanted: LanguageTag): Language? {
        val language = matching.aliases[wanted.language] ?: wanted.language
        val script = wanted.script ?: scriptOf(language = language, region = wanted.region)
        val direct = closestOf(wanted = wanted, language = language, script = script, variants = wanted.variants)
        if (direct != null) return direct
        val understood = matching.matches[language].orEmpty()
        return understood.firstNotNullOfOrNull { other ->
            val written = script ?: scriptOf(language = other, region = null)
            closestOf(wanted = wanted, language = other, script = written, variants = emptyList())
        }
    }

    private fun closestOf(wanted: LanguageTag, language: String, script: String?, variants: List<String>): Language? {
        val candidates = offered.filter { candidate ->
            candidate.tag.language == language && scriptOf(candidate.tag) == script
        }
        val regions = regionsOf(language = language, region = wanted.region)
        return candidates.minByOrNull { candidate -> distanceOf(candidate.tag, variants, regions) }
    }

    private fun distanceOf(tag: LanguageTag, variants: List<String>, regions: List<String?>): Int {
        val region = regions.indexOf(tag.region).takeIf { index -> index >= 0 } ?: regions.size
        val missing = variants.count { variant -> variant !in tag.variants }
        val foreign = tag.variants.count { variant -> variant !in variants }
        return foreign * FOREIGN_VARIANT + missing * MISSING_VARIANT + region
    }

    private fun regionsOf(language: String, region: String?): List<String?> {
        val start = region?.let { found -> "$language-$found" }
        val chain = generateSequence(start) { tag -> matching.parents[tag] }
        val wider = chain.map { tag -> tag.substringAfterLast('-') }
        val likely = matching.likely[language]?.substringAfter('-')
        return wider.toList() + listOf(null, likely)
    }

    private fun scriptOf(tag: LanguageTag): String? = tag.script ?: scriptOf(
        language = tag.language,
        region = tag.region,
    )

    private fun scriptOf(language: String, region: String?): String? {
        val likely = region?.let { found -> matching.likely["$language-$found"] } ?: matching.likely[language]
        return likely?.substringBefore('-')
    }

    private companion object {
        private const val FOREIGN_VARIANT: Int = 10_000

        private const val MISSING_VARIANT: Int = 100
    }
}
