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

private val MONTHS: List<String> = (1..12).map(Int::toString)

private val DAYS: List<String> = listOf("sun", "mon", "tue", "wed", "thu", "fri", "sat")

private val WIDTHS: Map<String, String> = mapOf("w" to "wide", "a" to "abbreviated", "n" to "narrow", "s" to "short")

private val FORMS: Map<String, String> = mapOf("f" to "format", "s" to "stand-alone")

private val LENGTHS: List<String> = listOf("full", "long", "medium", "short")

private val SKELETONS: List<String> = listOf(
    "yMMMEd", "yMEd", "MMMMd", "MMMd", "Md", "MMMMEd", "MMMEd", "MEd", "Ed", "yMMMM", "yMMM", "yM",
    "h", "H", "hm", "Hm", "hms", "Hms", "Bh", "Bhm", "Bhms",
)

private val KNOWN_LETTERS: String = "yMLdEcGHhKkmsaB"

internal object DateExtraction {
    fun valuesOf(calendar: JsonObject): Map<String, String> = buildMap {
        FORMS.forEach { (form, name) ->
            WIDTHS.forEach { (width, found) ->
                calendar.find("months", name, found)?.let { values -> put("d.mon.$form.$width", joined(values, MONTHS)) }
                calendar.find("days", name, found)?.let { values -> put("d.day.$form.$width", joined(values, DAYS)) }
            }
        }
        val periods = calendar.at("dayPeriods", "format", "abbreviated")
        periods.keys.filter { name -> "-alt-" !in name }.forEach { name ->
            put("d.per.$name", periods.text(name).orEmpty())
        }
        put("d.era", calendar.at("eras", "eraAbbr").text("1").orEmpty())
        LENGTHS.forEach { length -> put("d.fmt.$length", patternOf(calendar.at("dateFormats"), length)) }
        listOf("medium", "short").forEach { length ->
            put("t.fmt.$length", patternOf(calendar.at("timeFormats"), length))
        }
        val combined = calendar.at("dateTimeFormats")
        LENGTHS.drop(1).forEach { length -> put("dt.$length", combined.text(length).orEmpty()) }
        SKELETONS.forEach { name -> put("d.av.$name", patternOf(combined.at("availableFormats"), name)) }
    }

    private fun joined(values: JsonObject, names: List<String>): String = LocaleExtraction.joined(values, names)

    private fun patternOf(patterns: JsonObject, name: String): String {
        val pattern = requireNotNull(patterns.text(name)) { "CLDR has no pattern $name" }
        val quoted = pattern.split('\'')
        val corrected = quoted.mapIndexed { index, part -> part.takeIf { index % 2 == 1 } ?: part.replace('Y', 'y') }
        val letters = corrected.filterIndexed { index, _ -> index % 2 == 0 }.joinToString("").filter { letter ->
            letter in 'a'..'z' || letter in 'A'..'Z'
        }
        val unknown = letters.filter { letter -> letter !in KNOWN_LETTERS }
        check(unknown.isEmpty()) { "The pattern $pattern has fields Kiro does not write: $unknown" }
        return corrected.joinToString("'")
    }
}
