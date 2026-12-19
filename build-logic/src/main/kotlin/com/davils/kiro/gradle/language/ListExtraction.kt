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

private val KINDS: Map<String, String> = mapOf("and" to "standard", "or" to "or", "unit" to "unit")

private val WIDTHS: Map<String, String> = mapOf("l" to "", "s" to "-short", "n" to "-narrow")

internal object ListExtraction {
    fun valuesOf(patterns: JsonObject): Map<String, String> = buildMap {
        KINDS.forEach { (kind, name) ->
            WIDTHS.forEach { (width, suffix) ->
                val pattern = patterns.at("listPattern-type-$name$suffix")
                listOf("start", "middle", "end", "2").forEach { place ->
                    put("l.$kind.$width.$place", pattern.text(place).orEmpty())
                }
            }
        }
    }
}
