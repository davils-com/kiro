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

package com.davils.kiro.application.testing.configuration

import com.davils.kiro.application.testing.configuration.internal.FrozenFiles
import com.davils.kiro.application.testing.configuration.internal.Samples
import com.davils.konfig.catalog.ConfigCatalog
import com.davils.konfig.catalog.catalog
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.testing.ContractViolation
import com.davils.konfig.testing.migration.frozenVersions
import java.nio.file.Path
import kotlin.io.path.Path

/**
 * Checks in a test that no text a released application wrote is ever lost to a later one.
 *
 * ```kotlin
 * class ConfigurationsTest : FunSpec({
 *     test("every text of an earlier version is still read") {
 *         val declarations = declarationsOf { studio() }
 *         ConfigurationContract(declarations.map { found -> found.definition }).verify()
 *     }
 * })
 * ```
 *
 * It compares the definitions with a directory that belongs in the repository:
 *
 * | File | Holds |
 * |---|---|
 * | `versions.lock` | every version with a hash of its schema |
 * | `appearance/v1/appearance.schema.json` | the schema of a version |
 * | `appearance/v1/samples/laptop.yaml` | a text as an application of this version wrote it |
 *
 * These rules hold:
 *
 * - A version in the lock never changes. A model that changes needs a new version, and a migration from the last one.
 * - Every version from the first to the current one has a sample, and each of them reads as the current model, keeps
 *   what this version does not know and survives the way back.
 * - The lock holds the current version of every definition. A new one is frozen by running the test once with the
 *   environment variable [FREEZING] set to `true`, which writes the lock and the schema and never changes what is
 *   frozen.
 *
 * To change a version that is frozen and was never released, delete its line and its directory first.
 *
 * @param definitions the definitions, each id once.
 * @param directory the directory, relative to the one the test runs in.
 * @param retired the ids of configurations that no longer exist, which are never used again.
 * @constructor Reads nothing yet.
 * @since 1.0.0
 */
public class ConfigurationContract(
    definitions: List<ConfigDefinition<*>>,
    private val directory: Path = Path("configurations"),
    private val retired: Set<String> = emptySet(),
) {
    private val definitions: List<ConfigDefinition<*>> = definitions.toList()

    /**
     * Checks every rule.
     *
     * @param isFreezing whether versions that are not frozen yet are frozen first; what [FREEZING] says by default.
     * @throws ContractViolation naming every rule that is broken.
     * @throws com.davils.kore.core.validation.report.ValidationException if a definition or a retired id is there
     *   twice.
     * @since 1.0.0
     */
    public suspend fun verify(isFreezing: Boolean = System.getenv(FREEZING) == "true") {
        check(definitions.isNotEmpty()) { "There is no configuration to check" }
        val catalog = catalogOf()
        val files = FrozenFiles(directory)
        if (isFreezing) files.freeze(catalog)
        val frozen = catalog.frozenVersions(previous = files.previous(), isLockRequired = true)
        val changed = frozen.lines().takeUnless { frozen.isPassed }
        val problems = changed.orEmpty() +
            definitions.flatMap { definition -> Samples(directory = directory, definition = definition).problems() }
        if (problems.isNotEmpty()) throw ContractViolation(problems.joinToString(separator = "\n"))
    }

    /**
     * Shows the directory and the number of definitions.
     *
     * @return the contract as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ConfigurationContract($directory, definitions=${definitions.size})"

    private fun catalogOf(): ConfigCatalog = catalog(APPLICATION) {
        definitions.forEach { definition -> entry(definition) }
        retired.forEach { id -> retire(id) }
    }

    /**
     * Holds the name of the switch.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The environment variable that freezes the current versions when it is `true`.
         *
         * @since 1.0.0
         */
        public const val FREEZING: String = "KIRO_FREEZE_CONFIGURATIONS"

        private const val APPLICATION: String = "application"
    }
}
