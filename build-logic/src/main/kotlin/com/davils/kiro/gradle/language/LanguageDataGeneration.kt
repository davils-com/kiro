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

private const val ROOT: String = "und"

internal class LanguageDataGeneration(private val archive: CldrArchive) {
    private val likely: Map<String, String> = archive.supplemental("likelySubtags").at("likelySubtags")
        .mapValues { (_, value) -> textOf(value).orEmpty() }

    private val parents: Map<String, String> = archive.supplemental("parentLocales")
        .at("parentLocales", "parentLocale").mapValues { (_, value) -> textOf(value).orEmpty() }
        .mapValues { (_, parent) -> parent.takeUnless { tag -> tag == "root" } ?: ROOT }

    fun files(): Map<String, String> {
        val locales = archive.locales
        val extraction = LocaleExtraction(archive = archive, regions = locales.associateWith(::regionOf))
        val values = locales.associateWith(extraction::valuesOf)
        val names = locales.associateWith(extraction::namesOf)
        val chain = locales.filter { tag -> tag != ROOT }.associateWith { tag -> parentOf(tag, locales.toSet()) }
        return buildMap {
            locales.forEach { tag ->
                put("locales/$tag.txt", DataText.difference(values.getValue(tag), chain[tag]?.let(values::getValue)))
                put("names/$tag.txt", DataText.difference(names.getValue(tag), chain[tag]?.let(names::getValue)))
            }
            put("parents.txt", DataText.lines(chain))
            put("likely.txt", DataText.lines(likely.mapKeys { (tag, _) -> tag }))
            put("regions.txt", DataText.lines(parents.filterKeys { tag -> '-' in tag }))
            put("aliases.txt", DataText.lines(aliases()))
            put("matches.txt", matches().joinToString("\n", postfix = "\n"))
            put("LICENSE", archive.license)
        }
    }

    private fun regionOf(tag: String): String {
        val region = tag.split('-').drop(1).firstOrNull { part -> part.length == 2 || part.all(Char::isDigit) }
        val closest = likely[tag] ?: likely[tag.substringBefore('-')]
        return region ?: closest?.substringAfterLast('-') ?: "001"
    }

    private fun parentOf(tag: String, known: Set<String>): String {
        val explicit = parents[tag]
        if (explicit != null) return explicit.takeIf { parent -> parent in known } ?: parentOf(explicit, known)
        val parts = tag.split('-')
        if (parts.size == 1) return ROOT
        val isScript = parts.size == 2 && parts.last().length == SCRIPT_LENGTH
        val isLikely = likely[parts.first()]?.split('-')?.getOrNull(1) == parts.last()
        if (isScript && !isLikely) return ROOT
        val shorter = parts.dropLast(1).joinToString("-")
        return shorter.takeIf { parent -> parent in known } ?: parentOf(shorter, known)
    }

    private fun aliases(): Map<String, String> {
        val aliases = archive.supplemental("aliases").at("metadata", "alias", "languageAlias")
        val pairs = aliases.mapValues { (_, alias) -> alias.jsonObject.text("_replacement").orEmpty() }
        return pairs.filter { (tag, replacement) -> '-' !in tag && ' ' !in replacement }
    }

    private fun matches(): List<String> {
        val matches = archive.supplemental("languageMatching").at("languageMatching", "written-new")
        val entries = matches.getValue("languageMatch").jsonArray.map { match -> match.jsonObject }
        val languages = entries.filter { entry ->
            val names = listOf(entry.text("_desired"), entry.text("_supported"))
            names.all { name -> name != null && name.all { letter -> letter in 'a'..'z' } }
        }
        return languages.flatMap(::bothWays).sortedBy { (_, distance) -> distance }.map { (pair, _) -> pair }
    }

    private fun bothWays(entry: JsonObject): List<Pair<String, Int>> {
        val desired = entry.text("_desired").orEmpty()
        val supported = entry.text("_supported").orEmpty()
        val distance = entry.text("_distance").orEmpty().toInt()
        val isClose = distance <= MAX_DISTANCE
        val isOneWay = entry.text("_oneway") == "true"
        return listOfNotNull(
            ("$desired=$supported" to distance).takeIf { isClose },
            ("$supported=$desired" to distance).takeIf { isClose && !isOneWay },
        )
    }

    private companion object {
        private const val SCRIPT_LENGTH: Int = 4

        private const val MAX_DISTANCE: Int = 10
    }
}
