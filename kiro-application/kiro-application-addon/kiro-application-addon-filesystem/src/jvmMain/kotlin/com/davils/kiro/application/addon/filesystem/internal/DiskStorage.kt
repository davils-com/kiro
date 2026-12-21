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
    private val shared: HostPath?,
    private val autostart: HostPath? = null,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    override val polled: List<Scheme> = emptyList(),
) : Storage {
    override val backend: String
        get() {
            val capabilities = Disk(dispatcher).capabilities
            return capabilities.backend.name
        }

    override val areas: List<Scheme>
        get() {
            val placed = StorageArea.entries.filter { area -> directories.pathOrNull(area) != null }
            val schemes = placed.map { area -> Scheme.of(area.identifier) }
            return schemes + listOfNotNull(AUTOSTART.takeIf { autostart != null })
        }

    private val places: Map<Scheme, HostPath> = shared?.let(::placesBelow).orEmpty()

    override suspend fun isPolicyChangeable(): Boolean =
        shared?.let { directory -> SharedDirectory(directory, dispatcher).isChangeable() } == true

    override suspend fun surveyed(): Storage {
        val disk = Disk(dispatcher)
        val missing = places.filterNot { [_, root] -> disk.directory("$root").isThere() }
        return DiskStorage(
            directories = directories,
            shared = shared,
            autostart = autostart,
            dispatcher = dispatcher,
            polled = missing.keys.toList(),
        )
    }

    override fun mount(builder: FileSystemBuilder) {
        val log = builder.logging
        builder.storage(directories) {
            context = dispatcher
            isOwnerOnly = true
            logging = log
        }
        places.forEach { [scheme, root] -> builder.mountShared(scheme = scheme, root = root, log = log) }
        autostart?.let { root -> builder.mountAutostart(root = root, log = log) }
    }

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

    private fun placesBelow(directory: HostPath): Map<Scheme, HostPath> =
        mapOf(SYSTEM to directory, POLICY to directory.resolve(SharedDirectory.POLICY))

    private fun FileSystemBuilder.mountShared(scheme: Scheme, root: HostPath, log: FileSystemLogging) {
        mount(scheme) {
            isReadOnly = true
            isWatched = scheme !in polled
            local {
                this.root = root
                context = dispatcher
                logging = log
            }
        }
    }

    private companion object {
        val SYSTEM: Scheme = Scheme.of("system")

        val POLICY: Scheme = Scheme.of(SharedDirectory.POLICY)

        val AUTOSTART: Scheme = Scheme.of("autostart")
    }
}
