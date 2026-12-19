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

package com.davils.kiro.translation.compiler.launch

import com.davils.kiro.translation.compiler.Compilation
import com.davils.kiro.translation.compiler.diagnostic.Diagnostic
import com.davils.kiro.translation.compiler.diagnostic.DiagnosticCode
import com.davils.kiro.translation.compiler.diagnostic.Place
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

private const val SCHEMA: String = "https://json.schemastore.org/sarif-2.1.0.json"

private const val VERSION: String = "2.1.0"

private const val TOOL: String = "kiro-translation"

private const val INFORMATION: String = "https://github.com/davils-com/kiro"

internal object ReportFiles {
    fun json(compilation: Compilation): JsonObject = buildJsonObject {
        put(key = "accepted", value = compilation.isAccepted)
        put(key = "diagnostics", element = JsonArray(compilation.diagnostics.map(::diagnostic)))
        val sizes = compilation.sizes.toSortedMap().mapValues { (_, size) -> JsonPrimitive(size) }
        put(key = "bytes", element = JsonObject(sizes))
    }

    fun sarif(compilation: Compilation, version: String): JsonObject = buildJsonObject {
        put(key = $$"$schema", value = SCHEMA)
        put(key = "version", value = VERSION)
        putJsonArray("runs") { add(run(compilation = compilation, version = version)) }
    }

    private fun run(compilation: Compilation, version: String): JsonObject = buildJsonObject {
        putJsonObject("tool") {
            putJsonObject("driver") {
                put(key = "name", value = TOOL)
                put(key = "version", value = version)
                put(key = "informationUri", value = INFORMATION)
                val codes = compilation.diagnostics.map(Diagnostic::code).distinct()
                put(key = "rules", element = JsonArray(codes.map(::rule)))
            }
        }
        put(key = "results", element = JsonArray(compilation.diagnostics.map(::result)))
    }

    private fun rule(code: DiagnosticCode): JsonObject = buildJsonObject {
        put(key = "id", value = code.id)
        putJsonObject("shortDescription") { put(key = "text", value = code.description) }
    }

    private fun result(diagnostic: Diagnostic): JsonObject = buildJsonObject {
        put(key = "ruleId", value = diagnostic.code.id)
        put(key = "level", value = diagnostic.severity.name.lowercase())
        putJsonObject("message") { put(key = "text", value = diagnostic.message) }
        put(key = "locations", element = JsonArray(listOfNotNull(diagnostic.place?.let(::location))))
    }

    private fun location(place: Place): JsonObject = buildJsonObject {
        putJsonObject("physicalLocation") {
            putJsonObject("artifactLocation") { put(key = "uri", value = place.file) }
            putJsonObject("region") {
                put(key = "startLine", value = place.line)
                put(key = "startColumn", value = place.column)
            }
        }
    }

    private fun diagnostic(diagnostic: Diagnostic): JsonObject = buildJsonObject {
        put(key = "code", value = diagnostic.code.id)
        put(key = "severity", value = diagnostic.severity.name.lowercase())
        put(key = "message", value = diagnostic.message)
        put(key = "file", value = diagnostic.place?.file)
        put(key = "line", value = diagnostic.place?.line)
        put(key = "column", value = diagnostic.place?.column)
    }
}
