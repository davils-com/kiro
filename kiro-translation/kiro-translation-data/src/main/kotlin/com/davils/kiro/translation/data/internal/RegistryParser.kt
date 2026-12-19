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

package com.davils.kiro.translation.data.internal

import com.davils.kiro.translation.data.Subtag
import com.davils.kiro.translation.data.SubtagKind
import com.davils.kiro.translation.data.SubtagRegistry

private const val SEPARATOR: String = "%%"

private const val DATE: String = "File-Date"

private const val DEPRECATED: String = "Deprecated"

internal object RegistryParser {
    fun parse(text: String): SubtagRegistry {
        val records = text.split("$SEPARATOR\n").map(::fieldsOf)
        val date = requireNotNull(records.first()[DATE]) { "The registry of IANA has no date" }
        return SubtagRegistry(date = date.single(), records = records.drop(1).map(::subtagOf))
    }

    private fun fieldsOf(record: String): Map<String, List<String>> {
        val unfolded = record.replace(oldValue = "\n  ", newValue = " ")
        val lines = unfolded.lines().filter(String::isNotBlank)
        val fields = lines.map { line -> line.substringBefore(": ") to line.substringAfter(": ").trim() }
        return fields.groupBy(keySelector = { (name, _) -> name }, valueTransform = { (_, value) -> value })
    }

    private fun subtagOf(fields: Map<String, List<String>>): Subtag {
        val kind = SubtagKind.entries.single { kind -> kind.id == fields.getValue("Type").single() }
        val value = fields["Subtag"] ?: fields.getValue("Tag")
        return Subtag(
            kind = kind,
            value = value.single(),
            description = fields.getValue("Description").first(),
            isDeprecated = DEPRECATED in fields,
            preferred = fields["Preferred-Value"]?.single(),
            prefixes = fields["Prefix"].orEmpty(),
            suppressedScript = fields["Suppress-Script"]?.single(),
        )
    }
}
