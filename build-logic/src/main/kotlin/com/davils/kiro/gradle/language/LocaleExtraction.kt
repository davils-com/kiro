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

package com.davils.kiro.gradle.language

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

private const val ITEMS: String = "\u001F"

private const val MINUTES: Int = 60

internal class LocaleExtraction(private val archive: CldrArchive, private val regions: Map<String, String>) {
    private val currencies: CurrencyExtraction = CurrencyExtraction(archive)

    private val systems: JsonObject = archive.supplemental("numberingSystems").at("numberingSystems")

    private val cardinals: JsonObject = archive.supplemental("plurals").at("plurals-type-cardinal")

    private val ordinals: JsonObject = archive.supplemental("ordinals").at("plurals-type-ordinal")

    private val weeks: JsonObject = archive.supplemental("weekData").at("weekData", "firstDay")

    private val periods: JsonObject = archive.supplemental("dayPeriods").at("dayPeriodRuleSet")

    fun valuesOf(tag: String): Map<String, String> = buildMap {
        val language = tag.substringBefore('-')
        putAll(NumberExtraction(systems).valuesOf(archive.main("numbers", tag, "numbers").at("numbers")))
        putAll(currencies.valuesOf(tag))
        putAll(UnitExtraction.valuesOf(archive.main("units", tag, "units").at("units")))
        putAll(DateExtraction.valuesOf(archive.main("dates", tag, "ca-gregorian").at("dates", "calendars", "gregorian")))
        putAll(RelativeExtraction.valuesOf(archive.main("dates", tag, "dateFields").at("dates", "fields")))
        putAll(ListExtraction.valuesOf(archive.main("misc", tag, "listPatterns").at("listPatterns")))
        putAll(rulesOf("pl.c", cardinals.find(tag) ?: cardinals.find(language)))
        putAll(rulesOf("pl.o", ordinals.find(tag) ?: ordinals.find(language)))
        val zones = archive.main("dates", tag, "timeZoneNames").at("dates", "timeZoneNames")
        put("z.gmt", zones.text("gmtFormat").orEmpty())
        put("z.hour", zones.text("hourFormat").orEmpty())
        val layout = archive.main("misc", tag, "layout").at("layout", "orientation")
        if (layout.text("characterOrder") == "right-to-left") put("dir", "rtl")
        put("w.first", weeks.text(regions.getValue(tag)) ?: weeks.text("001").orEmpty())
        put("d.per.rules", periodsOf(periods.find(tag) ?: periods.find(language)))
    }.filterValues(String::isNotEmpty)

    fun namesOf(tag: String): Map<String, String> = buildMap {
        val patterns = archive.main("localenames", tag, "localeDisplayNames")
        putAll(named("language", archive.names(tag, "languages")))
        putAll(named("script", archive.names(tag, "scripts")))
        putAll(named("region", archive.names(tag, "territories")))
        putAll(named("variant", archive.names(tag, "variants")))
        val display = patterns.at("localeDisplayNames", "localeDisplayPattern")
        put("pattern", display.text("localePattern").orEmpty())
        put("separator", display.text("localeSeparator").orEmpty())
    }.filterValues(String::isNotEmpty)

    private fun named(kind: String, names: JsonObject): Map<String, String> {
        val plain = names.filterKeys { name -> "-alt-" !in name && "-menu" !in name }
        return plain.entries.associate { (name, value) -> "$kind.${name.lowercase()}" to textOf(value).orEmpty() }
    }

    private fun rulesOf(prefix: String, rules: JsonObject?): Map<String, String> {
        val conditions = rules.orEmpty().mapValues { (_, rule) -> textOf(rule).orEmpty().substringBefore('@').trim() }
        val named = conditions.mapKeys { (name, _) -> "$prefix.${name.removePrefix("pluralRule-count-")}" }
        return named.filterKeys { name -> !name.endsWith(".other") }
    }

    private fun periodsOf(rules: JsonObject?): String {
        val all = rules.orEmpty().mapValues { (_, rule) -> rule.jsonObject }
        val exact = all.filterValues { rule -> "_at" in rule }.map { (name, rule) ->
            val start = minutesOf(rule.text("_at"))
            "$name:$start:${start + 1}"
        }
        val ranges = all.filterValues { rule -> "_from" in rule }.map { (name, rule) ->
            "$name:${minutesOf(rule.text("_from"))}:${minutesOf(rule.text("_before"))}"
        }
        return (exact + ranges).joinToString(" ")
    }

    private fun minutesOf(time: String?): Int {
        val (hour, minute) = time.orEmpty().split(':').map(String::toInt)
        return hour * MINUTES + minute
    }

    internal companion object {
        fun joined(values: JsonObject, names: List<String>): String =
            names.joinToString(ITEMS) { name -> values.text(name).orEmpty() }
    }
}
