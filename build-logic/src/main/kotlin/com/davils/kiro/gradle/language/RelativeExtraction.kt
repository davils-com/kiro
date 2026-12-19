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

private val UNITS: List<String> = listOf("second", "minute", "hour", "day", "week", "month", "quarter", "year")

private val WIDTHS: Map<String, String> = mapOf("l" to "", "s" to "-short", "n" to "-narrow")

private const val COUNT: String = "relativeTimePattern-count-"

private const val WORD: String = "relative-type-"

internal object RelativeExtraction {
    fun valuesOf(fields: JsonObject): Map<String, String> = buildMap {
        UNITS.forEach { unit ->
            WIDTHS.forEach { (width, suffix) ->
                val field = fields.at(unit + suffix)
                val prefix = "r.$unit.$width"
                field.keys.filter { name -> name.startsWith(WORD) }.forEach { name ->
                    put("$prefix.${name.removePrefix(WORD)}", field.text(name).orEmpty())
                }
                putAll(counted("$prefix.f", COUNT, field.at("relativeTime-type-future")))
                putAll(counted("$prefix.p", COUNT, field.at("relativeTime-type-past")))
            }
        }
    }
}
