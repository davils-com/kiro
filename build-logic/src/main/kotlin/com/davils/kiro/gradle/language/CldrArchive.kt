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

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import java.io.File
import java.util.zip.ZipFile

private const val NUMBERS: String = "cldr-numbers-full/main/"

private const val VALUE: String = "_value"

internal class CldrArchive(file: File) : AutoCloseable {
    private val zip: ZipFile = ZipFile(file)

    val locales: List<String> = zip.entries().asSequence().map { entry -> entry.name }
        .filter { name -> name.startsWith(NUMBERS) && name.endsWith("/numbers.json") }
        .map { name -> name.removePrefix(NUMBERS).substringBefore('/') }
        .sorted()
        .toList()

    val license: String get() = textOf("LICENSE")

    fun main(packageName: String, locale: String, file: String): JsonObject {
        val root = jsonOf("cldr-$packageName-full/main/$locale/$file.json")
        return root.at("main", locale)
    }

    fun names(locale: String, file: String): JsonObject {
        val path = "cldr-localenames-full/main/$locale/$file.json"
        if (zip.getEntry(path) == null) return JsonObject(emptyMap())
        return jsonOf(path).at("main", locale, "localeDisplayNames").find(file) ?: JsonObject(emptyMap())
    }

    fun supplemental(file: String): JsonObject = jsonOf("cldr-core/supplemental/$file.json").at("supplemental")

    override fun close() {
        zip.close()
    }

    private fun jsonOf(path: String): JsonObject = Json.parseToJsonElement(textOf(path)).jsonObject

    private fun textOf(path: String): String {
        val entry = requireNotNull(zip.getEntry(path)) { "The archive of CLDR has no $path" }
        return zip.getInputStream(entry).use { stream -> stream.readBytes().decodeToString() }
    }
}

internal fun JsonObject.at(vararg path: String): JsonObject = requireNotNull(find(*path)) {
    "CLDR has no ${path.joinToString("/")}"
}

internal fun JsonObject.find(vararg path: String): JsonObject? =
    path.fold<String, JsonObject?>(this) { found, name -> found?.get(name) as? JsonObject }

internal fun JsonObject.text(name: String): String? = this[name]?.let(::textOf)

internal fun textOf(element: JsonElement): String? = when (element) {
    is JsonPrimitive -> element.contentOrNull
    is JsonObject -> (element[VALUE] as? JsonPrimitive)?.contentOrNull
    else -> null
}
