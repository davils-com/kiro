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

import com.davils.katalog.core.FileSystemBuilder
import com.davils.katalog.core.log.FileSystemLogging
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.directories.HostPath
import com.davils.katalog.directories.StorageArea
import com.davils.katalog.directories.StorageDirectories
import com.davils.katalog.files.Disk
import com.davils.katalog.local.local
import com.davils.katalog.local.storage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

internal class DiskStorage(
    private val directories: StorageDirectories,
    private val autostart: HostPath? = null,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    override val shared: SharedStorage = NoSharedStorage,
) : Storage {
    private val placed: List<StorageArea>
        get() = StorageArea.entries.filter { area -> directories.pathOrNull(area) != null }

    override val backend: String
        get() {
            val capabilities = Disk(dispatcher).capabilities
            return capabilities.backend.name
        }

    override val areas: List<Scheme> get() = placed.filterNot { area -> area == StorageArea.Runtime }.map(::schemeOf)

    override val optional: List<Scheme>
        get() {
            val runtime = placed.filter { area -> area == StorageArea.Runtime }
            return runtime.map(::schemeOf) + listOfNotNull(AUTOSTART.takeIf { autostart != null })
        }

    override fun mount(builder: FileSystemBuilder) {
        val log = builder.logging
        builder.storage(directories) {
            context = dispatcher
            isOwnerOnly = true
            logging = log
        }
        autostart?.let { root -> builder.mountAutostart(root = root, log = log) }
    }

    private fun schemeOf(area: StorageArea): Scheme = Scheme.of(area.identifier)

    private fun FileSystemBuilder.mountAutostart(root: HostPath, log: FileSystemLogging) {
        mount(AUTOSTART) {
            isWatched = false
            local {
                this.root = root
                context = dispatcher
                logging = log
                isOwnerOnly = true
                isRootCreated = true
            }
        }
    }

    private companion object {
        val AUTOSTART: Scheme = Scheme.of("autostart")
    }
}
