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

package com.davils.kiro.application.testing.configuration.internal

import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.testing.migration.migrationContract
import java.nio.file.Path
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.nameWithoutExtension
import kotlin.io.path.readText

internal class Samples<T>(private val directory: Path, private val definition: ConfigDefinition<T>) {
    suspend fun problems(): List<String> {
        val versions = 1..definition.version
        val texts = versions.associateWith(::textsOf)
        val missing = texts.filterValues { found -> found.isEmpty() }.keys
        if (missing.isNotEmpty()) return missing.map { version -> "There is no sample in ${placeOf(version)}" }
        val contract = definition.migrationContract {
            texts.forEach { [version, files] ->
                files.forEach { file ->
                    text(version = version, name = "v$version-${file.nameWithoutExtension}", yaml = file.readText())
                }
            }
        }
        val report = contract.verify()
        return report.failures.map { failure -> "${definition.id}: $failure" }
    }

    override fun toString(): String = "Samples(${definition.id})"

    private fun placeOf(version: Int): Path = directory.resolve("${definition.id}/v$version/samples")

    private fun textsOf(version: Int): List<Path> {
        val place = placeOf(version)
        if (!place.isDirectory()) return emptyList()
        val files = place.listDirectoryEntries("*.yaml")
        return files.sorted()
    }
}
