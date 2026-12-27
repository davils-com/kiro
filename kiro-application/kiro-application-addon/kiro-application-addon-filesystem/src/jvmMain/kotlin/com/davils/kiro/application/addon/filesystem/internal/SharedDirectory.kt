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
import com.davils.katalog.files.FileError
import com.davils.katalog.files.FileException
import com.davils.katalog.files.FilePath
import com.davils.katalog.files.NativeUse
import com.davils.katalog.files.access
import com.davils.katalog.files.infoOrNull
import com.davils.katalog.files.realPath
import com.davils.katalog.files.walk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList

internal class SharedDirectory(
    directory: HostPath,
    dispatcher: CoroutineDispatcher,
    private val administrators: Administrators = Administrators.OfThisSystem,
    private val user: String = System.getProperty("user.name"),
) {
    private val disk: Disk = Disk(dispatcher)
    private val plain: Disk = Disk(dispatcher) { native = NativeUse.Never }
    private val parent: DiskDirectory = disk.directory("$directory")
    private val policy: DiskDirectory = parent.directory(POLICY)

    suspend fun state(): PolicyState = try {
        PolicyState.Sound.takeUnless { isEnforcing() } ?: enforcedState()
    } catch (_: FileException) {
        PolicyState.Unchecked
    }

    private suspend fun isEnforcing(): Boolean = try {
        policy.infoOrNull()?.isDirectory == true
    } catch (failure: FileException) {
        if (failure.error != FileError.NotDirectory) throw failure
        false
    }

    private suspend fun enforcedState(): PolicyState {
        val root = disk.directory(policy.realPath())
        val walked = root.walk { maxDepth = MAX_DEPTH }
        val entries = walked.take(MAX_ENTRIES + 1).toList()
        val isDeep = entries.any { found -> found.depth == MAX_DEPTH && found.info.isDirectory }
        val isComplete = entries.size <= MAX_ENTRIES && !isDeep
        val paths = listOf(parent.path, root.path) + entries.map { found -> found.path }
        val changeable = paths.firstOrNull { path -> isChangeable(path) }
        val state = PolicyState.Sound.takeIf { changeable == null } ?: PolicyState.Changeable
        return state.takeIf { isComplete } ?: PolicyState.Unchecked
    }

    private suspend fun isChangeable(path: FilePath): Boolean {
        val info = disk.file(path).infoOrNull() ?: return false
        val isWritable = user != SUPERUSER && plain.file(path).access().isWritable
        return isWritable || !administrators.isOnlyTheirs(info)
    }

    companion object {
        const val POLICY: String = "policy"

        private const val SUPERUSER: String = "root"

        private const val MAX_DEPTH: Int = 8

        private const val MAX_ENTRIES: Int = 10_000
    }
}
