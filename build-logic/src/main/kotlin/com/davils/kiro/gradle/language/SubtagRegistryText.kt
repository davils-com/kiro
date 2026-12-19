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

import java.time.LocalDate

private const val SEPARATOR: String = "%%"

private const val FILE_DATE: String = "File-Date"

private const val SMALLEST_REGISTRY: Int = 9_000

private val types: Set<String> =
    setOf("language", "extlang", "script", "region", "variant", "grandfathered", "redundant")

internal class SubtagRegistryText(val text: String) {
    private val blocks: List<String> = text.split("\n$SEPARATOR\n")

    val date: LocalDate = LocalDate.parse(fieldsOf(blocks.first()).getValue(FILE_DATE).single())

    val records: Map<String, String> = blocks.drop(1).associate { block -> identityOf(block) to block.trim() }

    val isComplete: Boolean get() = records.size >= SMALLEST_REGISTRY

    fun isDeprecated(identity: String): Boolean = "\nDeprecated: " in records[identity].orEmpty()

    private fun identityOf(block: String): String {
        val fields = fieldsOf(block)
        val type = fields["Type"]?.single()
        require(type in types) { "The registry has a record of an unknown type: ${block.take(SHOWN)}" }
        val name = fields["Subtag"] ?: fields["Tag"]
        require(name != null) { "The registry has a record without a tag: ${block.take(SHOWN)}" }
        require("Description" in fields && "Added" in fields) { "The record of ${name.single()} is incomplete" }
        return "$type ${name.single()}"
    }

    private fun fieldsOf(block: String): Map<String, List<String>> {
        val lines = block.trim().replace(oldValue = "\n  ", newValue = " ").lines()
        return lines.groupBy({ line -> line.substringBefore(": ") }, { line -> line.substringAfter(": ") })
    }

    private companion object {
        private const val SHOWN: Int = 80
    }
}
