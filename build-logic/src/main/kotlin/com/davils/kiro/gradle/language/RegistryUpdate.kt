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

internal class RegistryUpdate(private val current: SubtagRegistryText, private val offered: SubtagRegistryText) {
    val added: List<String> = (offered.records.keys - current.records.keys).toList()

    val removed: List<String> = (current.records.keys - offered.records.keys).toList()

    val deprecated: List<String> = changedIdentities().filter { identity ->
        offered.isDeprecated(identity) && !current.isDeprecated(identity)
    }

    val changed: List<String> = changedIdentities() - deprecated.toSet()

    val isNewer: Boolean get() = offered.date > current.date

    fun verify() {
        require(offered.isComplete) { "The registry that was loaded is incomplete: ${offered.records.size} records" }
        require(offered.date >= current.date) {
            "The registry that was loaded is older than the one of Kiro: ${offered.date} instead of ${current.date}"
        }
        require(removed.isEmpty()) { "IANA never removes a subtag, but these are gone: ${removed.joinToString()}" }
        val isRewritten = offered.date == current.date && offered.text != current.text
        require(!isRewritten) { "The registry changed without a new date: ${offered.date}" }
    }

    fun summary(): String {
        if (!isNewer) return "The registry of IANA is current: ${current.date}"
        val kinds = listOf("new" to added, "changed" to changed, "deprecated" to deprecated)
        val lines = kinds.map { (kind, found) -> "  $kind (${found.size}): ${found.joinToString()}" }
        return (listOf("The registry of IANA went from ${current.date} to ${offered.date}") + lines).joinToString("\n")
    }

    private fun changedIdentities(): List<String> {
        val kept = offered.records.keys.intersect(current.records.keys)
        return kept.filter { identity -> offered.records[identity] != current.records[identity] }
    }
}
