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

package com.davils.kiro.application.addon.filesystem.internal

import com.davils.katalog.directories.HostPath
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.streams.asSequence

internal class SharedDirectory(directory: HostPath, private val user: String = System.getProperty("user.name")) {
    private val parent: Path = Path(directory.toString())
    private val policy: Path = parent.resolve(POLICY)

    fun isChangeable(): Boolean {
        val isEnforcing = Files.isDirectory(policy) && user != SUPERUSER
        return isEnforcing && (Files.isWritable(parent) || isAnyWritable())
    }

    private fun isAnyWritable(): Boolean = Files.walk(policy, MAX_DEPTH).use { found ->
        val entries = found.asSequence().take(MAX_ENTRIES)
        entries.any(Files::isWritable)
    }

    companion object {
        const val POLICY: String = "policy"

        private const val SUPERUSER: String = "root"

        private const val MAX_DEPTH: Int = 8

        private const val MAX_ENTRIES: Int = 10_000
    }
}
