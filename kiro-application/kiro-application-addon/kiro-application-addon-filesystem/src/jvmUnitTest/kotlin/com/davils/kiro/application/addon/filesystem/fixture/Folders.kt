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

package com.davils.kiro.application.addon.filesystem.fixture

import com.davils.katalog.directories.HostPath
import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.Entry
import com.davils.katalog.files.create
import com.davils.katalog.files.deleteRecursively
import com.davils.katalog.files.info
import com.davils.katalog.files.realPath
import com.davils.katalog.files.walk
import com.davils.katalog.files.write
import com.davils.kiro.application.addon.filesystem.internal.Administrators
import io.kotest.core.TestConfiguration
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.toList
import kotlin.uuid.Uuid

internal const val TEXT: String = "port: 1"

private const val POLICY: String = "policy"

internal val disk: Disk = diskOn()

internal suspend fun TestConfiguration.folder(): DiskDirectory {
    val folder = disk.temp.directory("kiro-${Uuid.random()}")
    folder.create { ownerOnly() }
    afterSpec { val _ = folder.deleteRecursively() }
    return folder
}

internal suspend fun Entry.host(): HostPath = HostPath.parse("${realPath()}")

internal suspend fun enforcing(parent: DiskDirectory): DiskDirectory {
    val shared = parent.directory(APPLICATION)
    val policy = shared.directory(POLICY)
    policy.file("server.yaml").write(TEXT) { createParents() }
    return shared
}

internal suspend fun administratorsOf(entry: Entry): Administrators {
    val info = entry.info()
    return Administrators(owners = setOfNotNull(info.owner), groups = emptySet())
}

internal suspend fun DiskDirectory.protect() {
    entriesBelow().forEach { entry -> entry.forbidWriting() }
}

internal suspend fun DiskDirectory.unprotect() {
    entriesBelow().forEach { entry -> entry.allowWriting() }
}

private fun diskOn(dispatcher: CoroutineDispatcher = Dispatchers.IO): Disk = Disk(dispatcher)

private suspend fun DiskDirectory.entriesBelow(): List<Entry> {
    val found = walk().toList()
    return found.map { visited -> visited.entry }
}
