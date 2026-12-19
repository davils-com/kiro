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

private const val LATIN: String = "latn"

private val SYMBOLS: Map<String, String> = mapOf(
    "decimal" to "decimal",
    "group" to "group",
    "cdecimal" to "currencyDecimal",
    "cgroup" to "currencyGroup",
    "percent" to "percentSign",
    "plus" to "plusSign",
    "minus" to "minusSign",
)

private val CURRENCY: Map<String, String> = mapOf(
    "cur" to "standard",
    "cur.alpha" to "standard-alphaNextToNumber",
    "cur.none" to "standard-noCurrency",
    "acc" to "accounting",
    "acc.alpha" to "accounting-alphaNextToNumber",
    "acc.none" to "accounting-noCurrency",
)

internal class NumberExtraction(private val systems: JsonObject) {
    fun valuesOf(numbers: JsonObject): Map<String, String> = buildMap {
        val usual = numbers.text("defaultNumberingSystem") ?: LATIN
        val native = numbers.at("otherNumberingSystems").text("native") ?: LATIN
        put("n.sys", usual)
        put("n.native", native)
        put("n.group", numbers.text("minimumGroupingDigits") ?: "1")
        setOf(LATIN, usual, native).forEach { system -> putAll(systemOf(numbers, system)) }
        val currency = numbers.at("currencyFormats-numberSystem-$usual")
        putAll(counted(prefix = "p.unit", from = "unitPattern-count-", values = currency))
    }

    private fun systemOf(numbers: JsonObject, system: String): Map<String, String> = buildMap {
        val digits = systems.find(system)?.text("_digits") ?: return emptyMap()
        val symbols = numbers.find("symbols-numberSystem-$system") ?: return emptyMap()
        val currency = numbers.at("currencyFormats-numberSystem-$system")
        val decimal = numbers.at("decimalFormats-numberSystem-$system")
        put("digits.$system", digits)
        SYMBOLS.forEach { (name, source) -> put("s.$system.$name", symbols.text(source).orEmpty()) }
        put("p.$system.dec", decimal.text("standard").orEmpty())
        put("p.$system.pct", numbers.at("percentFormats-numberSystem-$system").text("standard").orEmpty())
        CURRENCY.forEach { (name, source) -> put("p.$system.$name", currency.text(source).orEmpty()) }
        putAll(compactOf("c.$system.l", decimal.at("long", "decimalFormat")))
        putAll(compactOf("c.$system.s", decimal.at("short", "decimalFormat")))
    }

    private fun compactOf(prefix: String, patterns: JsonObject): Map<String, String> =
        patterns.entries.associate { (name, pattern) ->
            val (number, count) = name.split("-count-")
            "$prefix.${number.length - 1}.$count" to textOf(pattern).orEmpty()
        }
}

internal fun counted(prefix: String, from: String, values: JsonObject): Map<String, String> {
    val matching = values.filterKeys { name -> name.startsWith(from) && "-case-" !in name && "-alt-" !in name }
    return matching.entries.associate { (name, value) -> "$prefix.${name.removePrefix(from)}" to textOf(value).orEmpty() }
}
