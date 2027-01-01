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

import com.davils.konfig.catalog.CatalogPaths
import com.davils.konfig.catalog.CatalogPrevious
import com.davils.konfig.catalog.ConfigCatalog
import java.nio.file.Path
import kotlin.io.path.createParentDirectories
import kotlin.io.path.exists
import kotlin.io.path.invariantSeparatorsPathString
import kotlin.io.path.readText
import kotlin.io.path.relativeTo
import kotlin.io.path.walk
import kotlin.io.path.writeText

private const val SCHEMA: String = ".schema.json"

internal class FrozenFiles(private val directory: Path) {
    private val lock: Path = directory.resolve(CatalogPaths.LOCK)

    fun previous(): CatalogPrevious {
        if (!directory.exists()) return CatalogPrevious(lock = null, schemas = emptyMap())
        val schemas = directory.walk().associateBy { file -> file.relativeTo(directory).invariantSeparatorsPathString }
        return CatalogPrevious(
            lock = lock.takeIf(Path::exists)?.readText(),
            schemas = schemas.filterKeys(::isSchema).mapValues { [_, file] -> file.readText() },
        )
    }

    fun freeze(catalog: ConfigCatalog) {
        val plan = catalog.plan(previous())
        val files = plan.export.files.filter { file -> file.path == CatalogPaths.LOCK || isSchema(file.path) }
        if (!plan.isAccepted) return
        files.forEach { file ->
            val target = directory.resolve(file.path)
            val _ = target.createParentDirectories()
            target.writeText(file.text)
        }
    }

    private fun isSchema(path: String): Boolean = path.endsWith(SCHEMA)

    override fun toString(): String = "FrozenFiles($directory)"
}
