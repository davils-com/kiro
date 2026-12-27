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

package com.davils.kiro.translation.compiler.emit

import com.davils.kiro.translation.compiler.language.LocaleText
import com.davils.kiro.translation.compiler.language.Scripts
import com.davils.kiro.translation.compiler.language.TargetLanguage
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.translation.data.LocaleDatabase
import com.davils.kiro.translation.data.SubtagKind
import com.davils.kiro.translation.data.SubtagRegistry

private const val REGION_LENGTH: Int = 2

private const val SCRIPT_LENGTH: Int = 4

internal class LanguageData(
    private val languages: List<TargetLanguage>,
    private val database: LocaleDatabase,
    private val locales: LocaleText,
) {
    private val registry: SubtagRegistry = SubtagRegistry.bundled()

    private val scripts: Scripts = Scripts(database)

    private val codes: Set<String> = languages.map { language -> language.tag.language }.toSet()

    fun namesOf(language: TargetLanguage): String {
        val names = database.namesOf(language.locale)
        val named = languages.mapNotNull { other ->
            val isOwn = other.tag == language.tag || other.tag.language !in database.locales
            val chosen = other.displayName?.takeIf { isOwn } ?: nameOf(other.tag, names)
            chosen?.let { name -> "name.$other=$name\n" }
        }
        val script = scripts.unusualOf(language.tag)?.let { found -> "script=$found\n" }
        return script.orEmpty() + named.joinToString("")
    }

    fun regionsOf(language: TargetLanguage): List<RegionText> {
        val parts = language.locale.split('-')
        val own = parts.take(1 + parts.drop(1).count { part -> part.length == SCRIPT_LENGTH }).joinToString("-")
        val regional = database.locales.filter { locale -> isRegional(locale = locale, language = own) }
        val known = mutableMapOf<String, RegionText>()
        regional.sorted().forEach { locale -> regionOf(locale = locale, base = language.locale, known = known) }
        return known.values.toList()
    }

    private fun regionOf(locale: String, base: String, known: MutableMap<String, RegionText>): RegionText {
        val found = known[locale]
        if (found != null) return found
        val parent = database.parentOf(locale)
        val isBelow = generateSequence(parent, database::parentOf).any { tag -> tag == base }
        val above = parent?.takeIf { tag -> isBelow && tag != base }?.let { tag -> regionOf(tag, base, known) }
        val text = database.formatsOf(locale).takeIf { isBelow } ?: differenceOf(locale = locale, base = base)
        val region = RegionText(region = locale.substringAfterLast('-'), parent = above?.region, text = text)
        known[locale] = region
        return region
    }

    private fun differenceOf(locale: String, base: String): String {
        val values = locales.valuesOf(locale)
        val inherited = locales.valuesOf(base)
        val changed = values.filter { (key, value) -> inherited[key] != value }
        val removed = (inherited.keys - values.keys).associateWith { "" }
        val lines = (changed + removed).toSortedMap()
        return lines.entries.joinToString("") { (key, value) -> "$key=$value\n" }
    }

    fun matching(): Map<String, String> {
        val matches = database.matches.filter { (desired, supported) -> supported in codes && desired !in codes }
        val foreign = matches.filter { (desired, supported) -> isWrittenDifferently(desired, supported) }
        val known = codes + foreign.map { (desired, _) -> desired }
        val likely = database.likely.filterKeys { tag -> isLikely(tag, known) }
        val scripts = likely.mapValues { (_, full) -> full.substringAfter('-') }
        val regional = languages.filter { language -> language.tag.region != null }
        val divided = regional.map { language -> language.tag.language }.toSet()
        val regions = database.regions.filterKeys { tag -> tag.substringBefore('-') in divided }
        return mapOf(
            "likely" to rendered(scripts.toList()),
            "aliases" to rendered(database.aliases.filterValues(codes::contains).toList()),
            "matches" to rendered(matches),
            "parents" to rendered(regions.toList()),
        )
    }

    private fun isWrittenDifferently(desired: String, supported: String): Boolean {
        val usual = scripts.scriptOf(LanguageTag.of(supported))
        val likely = database.likely.filterKeys { tag -> isLikely(tag, setOf(desired)) }
        return likely.values.any { full -> scripts.scriptOf(LanguageTag.of(full)) != usual }
    }

    private fun isLikely(tag: String, known: Set<String>): Boolean {
        val parts = tag.split('-')
        val isRegional = parts.size == 2 && parts.last().length <= REGION_LENGTH + 1
        return parts.first() in known && (parts.size == 1 || isRegional)
    }

    private fun isRegional(locale: String, language: String): Boolean {
        val region = locale.removePrefix("$language-")
        return locale != region && '-' !in region && region.length <= REGION_LENGTH + 1
    }

    private fun rendered(pairs: List<Pair<String, String>>): String =
        pairs.joinToString(" ") { (key, value) -> "$key=$value" }

    private fun nameOf(tag: LanguageTag, names: Map<String, String>): String? {
        val whole = names["language.${tag.toString().lowercase()}"]
        val base = names["language.${tag.language}"] ?: registered(tag)
        val parts = listOfNotNull(
            tag.script?.let { script -> names["script.${script.lowercase()}"] ?: script },
            tag.region?.let { region -> names["region.${region.lowercase()}"] ?: region },
        ) +
            tag.variants.map { variant -> names["variant.$variant"] ?: variant }
        val separator = names["separator"] ?: "{0}, {1}"
        val inner = parts.reduceOrNull { first, second -> filled(pattern = separator, first = first, second = second) }
        val pattern = names["pattern"] ?: "{0} ({1})"
        val composed = filled(pattern = pattern, first = base.orEmpty(), second = inner.orEmpty())
        return whole ?: composed.takeIf { base != null && inner != null } ?: base
    }

    private fun filled(pattern: String, first: String, second: String): String {
        val start = pattern.replace(oldValue = "{0}", newValue = first)
        return start.replace(oldValue = "{1}", newValue = second)
    }

    private fun registered(tag: LanguageTag): String? =
        registry.find(SubtagKind.Language, tag.language)?.description.takeIf { tag.language !in database.locales }
}
