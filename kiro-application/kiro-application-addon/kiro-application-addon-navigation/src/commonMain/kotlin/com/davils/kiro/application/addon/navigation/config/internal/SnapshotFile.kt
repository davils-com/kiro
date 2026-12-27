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

package com.davils.kiro.application.addon.navigation.config.internal

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileFailure
import com.davils.katalog.core.file.failureOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readBytes
import com.davils.katalog.core.writeText
import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.state.SnapshotStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.io.bytestring.decodeToString

private val SNAPSHOT: Path = Path.parse("state://windows.snapshot")
private const val MAX_READ: Long = Limits.MAX_SNAPSHOT_BYTES + 1L

internal class SnapshotFile : SnapshotStore {
    private val opened: MutableStateFlow<FileSystem?> = MutableStateFlow(null)

    fun open(files: FileSystem) {
        opened.value = files
    }

    override suspend fun load(): String? {
        val files = opened.filterNotNull().first()
        val bytes = files.readBytes(SNAPSHOT, length = MAX_READ)
        val isMissing = bytes.failureOrNull()?.failure == FileFailure.NotFound
        if (isMissing) return null
        val content = bytes.getOrThrow()
        return content.decodeToString()
    }

    override suspend fun save(text: String) {
        val files = opened.filterNotNull().first()
        val _ = files.writeText(SNAPSHOT, text).getOrThrow()
    }

    override fun toString(): String = "SnapshotFile(isOpen=${opened.value != null})"
}
