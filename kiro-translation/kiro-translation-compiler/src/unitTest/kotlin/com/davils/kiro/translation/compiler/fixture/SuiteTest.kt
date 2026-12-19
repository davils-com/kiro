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

package com.davils.kiro.translation.compiler.fixture

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private const val ROOT: String = "/com/davils/kiro/translation/messageformat/test/tests/"

internal class SuiteTest(private val file: String, test: JsonObject, defaults: JsonObject) {
    val source: String = test.getValue("src").jsonPrimitive.content

    val errors: List<String> = errorsOf(test) ?: errorsOf(defaults).orEmpty()

    override fun toString(): String = "$file: $source"

    private fun errorsOf(source: JsonObject): List<String>? {
        val listed = source["expErrors"] as? JsonArray ?: return null
        val types = listed.map { error -> error.jsonObject.getValue("type") }
        return types.map { type -> type.jsonPrimitive.content }
    }

    companion object {
        fun load(file: String): List<SuiteTest> {
            val stream = requireNotNull(SuiteTest::class.java.getResourceAsStream("$ROOT$file.json")) { file }
            val text = stream.use { found -> found.readAllBytes().decodeToString() }
            val suite = Json.parseToJsonElement(text).jsonObject
            val defaults = suite["defaultTestProperties"]?.jsonObject ?: JsonObject(emptyMap())
            return suite.getValue("tests").jsonArray.map { test -> SuiteTest(file, test.jsonObject, defaults) }
        }
    }
}
