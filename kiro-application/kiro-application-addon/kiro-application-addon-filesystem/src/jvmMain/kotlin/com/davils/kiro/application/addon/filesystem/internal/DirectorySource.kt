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

import com.davils.katalog.directories.DirectoriesBuilder
import com.davils.katalog.directories.HostPath
import com.davils.katalog.directories.StorageArea
import com.davils.katalog.directories.StorageDirectories
import com.davils.katalog.directories.directories
import com.davils.knot.environment.Environment
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

internal class DirectorySource(
    private val shared: HostPath?,
    private val administrators: Administrators = Administrators.OfThisSystem,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val configure: DirectoriesBuilder.() -> Unit,
) : StorageSource {
    override fun storageOf(application: String): Storage {
        var autostart: HostPath? = null
        val directories = directories {
            describe(application)
            autostart = autostartPlace(system = host.system.operatingSystem, environment = environment, home = home)
        }
        val places = (shared ?: sharedOf(application))?.let { root ->
            SharedPlaces(root = root, administrators = administrators, dispatcher = dispatcher)
        }
        return DiskStorage(
            directories = directories,
            autostart = autostart,
            dispatcher = dispatcher,
            shared = places ?: NoSharedStorage,
        )
    }

    private fun sharedOf(application: String): HostPath? {
        val trusted: StorageDirectories = directories {
            describe(application)
            environment = Environment.EMPTY
        }
        val candidates = trusted.systemPaths(StorageArea.Config)
        return candidates.firstOrNull()
    }

    private fun DirectoriesBuilder.describe(application: String) {
        this.application = application
        configure()
    }
}
