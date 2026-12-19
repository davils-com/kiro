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

package com.davils.kiro.translation.data

import com.davils.kiro.translation.data.internal.RegistryParser
import com.davils.kiro.translation.data.internal.Resources

private const val PRIVATE: String = ".."

/**
 * The registry of language subtags of IANA, as it lies in the repository of Kiro.
 *
 * Immutable and thread-safe. It never touches the network.
 *
 * @property date the day the registry was published, such as `2026-11-30`.
 * @param records every record.
 * @since 1.0.0
 */
public class SubtagRegistry internal constructor(public val date: String, records: List<Subtag>) {
    /**
     * Every record, except the ranges for private use.
     *
     * @since 1.0.0
     */
    public val subtags: List<Subtag> = records.filterNot { record -> PRIVATE in record.value }

    private val ranges: List<Pair<SubtagKind, ClosedRange<String>>> = records
        .filter { record -> PRIVATE in record.value }
        .map { record -> record.kind to rangeOf(record.value) }

    private val known: Map<Pair<SubtagKind, String>, Subtag> =
        subtags.associateBy { record -> record.kind to record.value.lowercase() }

    /**
     * Returns the record of a subtag.
     *
     * @param kind its kind.
     * @param value the subtag, in any case.
     * @return the record, or `null` if it is not registered.
     * @since 1.0.0
     */
    public fun find(kind: SubtagKind, value: String): Subtag? = known[kind to value.lowercase()]

    /**
     * Returns whether a subtag lies in a range for private use, such as `qaa..qtz`.
     *
     * @param kind its kind.
     * @param value the subtag, in any case.
     * @return `true` if it does.
     * @since 1.0.0
     */
    public fun isPrivateUse(kind: SubtagKind, value: String): Boolean {
        val subtag = value.lowercase()
        return ranges.any { (found, range) -> found == kind && subtag.length == range.start.length && subtag in range }
    }

    override fun toString(): String = "SubtagRegistry(date=$date, subtags=${subtags.size})"

    private fun rangeOf(value: String): ClosedRange<String> {
        val (start, end) = value.lowercase().split(PRIVATE)
        return start..end
    }

    /**
     * Reads the registry.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val PATH: String = "iana/language-subtag-registry"

        /**
         * Reads the registry this release of Kiro was built with.
         *
         * @return the registry.
         * @since 1.0.0
         */
        public fun bundled(): SubtagRegistry = RegistryParser.parse(Resources.text(PATH))
    }
}
