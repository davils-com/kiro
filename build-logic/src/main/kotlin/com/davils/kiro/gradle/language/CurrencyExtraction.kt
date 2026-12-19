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

private const val DEFAULT_DIGITS: String = "2"

internal class CurrencyExtraction(private val archive: CldrArchive) {
    private val data: JsonObject = archive.supplemental("currencyData").at("currencyData")

    private val codes: Set<String> = data.at("region").values.flatMap { region ->
        val used = region.jsonArray.flatMap { entry -> entry.jsonObject.entries }
        val current = used.filter { (_, use) -> "_to" !in use.jsonObject && use.jsonObject.text("_tender") != "false" }
        current.map { (code, _) -> code }
    }.toSortedSet()

    private val digits: Map<String, String> = codes.associateWith { code ->
        data.at("fractions").find(code)?.text("_digits") ?: DEFAULT_DIGITS
    }

    fun valuesOf(tag: String): Map<String, String> = buildMap {
        val names = archive.main("numbers", tag, "currencies").at("numbers", "currencies")
        codes.forEach { code ->
            val count = digits.getValue(code)
            if (count != DEFAULT_DIGITS) put("cur.$code.digits", count)
            names.find(code)?.let { found -> putAll(currencyOf(code, found)) }
        }
    }

    private fun currencyOf(code: String, values: JsonObject): Map<String, String> = buildMap {
        val symbol = values.text("symbol").orEmpty()
        if (symbol != code) put("cur.$code.sym", symbol)
        put("cur.$code.nar", values.text("symbol-alt-narrow").orEmpty())
        put("cur.$code.name", values.text("displayName").orEmpty())
        putAll(counted(prefix = "cur.$code.name", from = "displayName-count-", values = values))
    }
}
