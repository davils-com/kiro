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
import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.NativeUse
import com.davils.katalog.files.access
import com.davils.katalog.files.walk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.any
import kotlinx.coroutines.flow.take

internal class SharedDirectory(
    directory: HostPath,
    dispatcher: CoroutineDispatcher,
    private val user: String = System.getProperty("user.name"),
) {
    private val disk: Disk = Disk(dispatcher) { native = NativeUse.Never }
    private val parent: DiskDirectory = disk.directory("$directory")
    private val policy: DiskDirectory = parent.directory(POLICY)

    suspend fun isChangeable(): Boolean {
        val isEnforcing = user != SUPERUSER && policy.isThere()
        return isEnforcing && (parent.access().isWritable || isAnyWritable())
    }

    private suspend fun isAnyWritable(): Boolean {
        val entries = policy.walk { maxDepth = MAX_DEPTH }.take(MAX_ENTRIES)
        return entries.any { found -> found.entry.access().isWritable }
    }

    companion object {
        const val POLICY: String = "policy"

        private const val SUPERUSER: String = "root"

        private const val MAX_DEPTH: Int = 8

        private const val MAX_ENTRIES: Int = 10_000
    }
}
