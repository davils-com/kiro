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

package com.davils.kiro.application.gradle.fixture

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private const val ROOT: String = "/com/davils/kiro/translation/messageformat/test/tests/"

private val FOREIGN: List<String> = listOf(":test:", "u:", "{#", "{/", "{ #", "{ /", "et {", "=$", "-.}", "\u1E0C")

private val VARIABLE: Regex = Regex("""\$([A-Za-z]+)""")

private val LOCAL: Regex = Regex("""\.local\s+\$([A-Za-z]+)""")

private val REFUSED_BY_KIRO: List<String> = listOf("\u206A", "\r", "foo=13")

internal class SuiteCase(val source: String, val expected: String, val arguments: List<String>) {
    companion object {
        fun load(file: String): List<SuiteCase> {
            val stream = requireNotNull(SuiteCase::class.java.getResourceAsStream("$ROOT$file.json")) { file }
            val text = stream.use { found -> found.readAllBytes().decodeToString() }
            val suite = Json.parseToJsonElement(text).jsonObject
            val defaults = suite["defaultTestProperties"]?.jsonObject ?: JsonObject(emptyMap())
            return suite.getValue("tests").jsonArray.mapNotNull { test -> caseOf(test.jsonObject, defaults) }
        }

        private fun caseOf(test: JsonObject, defaults: JsonObject): SuiteCase? {
            val errors = (test["expErrors"] ?: defaults["expErrors"]) as? JsonArray
            val source = test.getValue("src").jsonPrimitive.content
            val arguments = test["params"]?.jsonArray.orEmpty().map { parameter -> parameter.jsonObject }
            val isRefused = !errors.isNullOrEmpty()
            val isKnown =
                !isRefused && source.isNotEmpty() && (FOREIGN + REFUSED_BY_KIRO).none { text -> text in source }
            val isWhole = ":integer" in source || ":offset" in source
            val isFractional = isWhole && arguments.any { argument -> "." in argument.getValue("value").toString() }
            val expected = test["exp"]?.run { jsonPrimitive.content }
            if (expected == null || !isKnown || isFractional) return null
            val names = namesOf(pattern = VARIABLE, source = source)
            val locals = namesOf(pattern = LOCAL, source = source)
            val given = arguments.filter { argument ->
                argument.getValue("name").jsonPrimitive.content in names - locals
            }
            val codes = given.map { argument -> codeOf(argument, isWhole, source) }
            return SuiteCase(source, expected, codes).takeIf { (names - locals).size == given.size }
        }

        private fun namesOf(pattern: Regex, source: String): Set<String> {
            val matches = pattern.findAll(source)
            return matches.map { match -> match.groupValues[1] }.toSet()
        }

        private fun codeOf(argument: JsonObject, isWhole: Boolean, source: String): String {
            val value = argument.getValue("value").jsonPrimitive
            val isNumber = !value.isString && (":" in source || isWhole)
            val number = "${value.content}L".takeIf { isWhole } ?: "Decimal.of(\"${value.content}\")"
            return number.takeIf { isNumber } ?: "\"${value.content}\""
        }
    }
}
