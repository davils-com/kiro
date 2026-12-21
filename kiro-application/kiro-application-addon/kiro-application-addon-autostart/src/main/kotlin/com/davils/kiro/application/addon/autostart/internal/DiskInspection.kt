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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.katalog.files.Disk
import com.davils.katalog.files.FilePath
import com.davils.kiro.application.addon.autostart.AutostartFailure
import com.davils.kore.core.failure.attempted

private const val BUNDLE: String = ".app"

private const val DOWNLOADS: String = "Downloads"

private val SharedTemporary: List<String> = listOf("/tmp", "/var/tmp")

internal class DiskInspection(
    private val disk: Disk,
    private val untrusted: suspend (Disk) -> List<FilePath> = ::untrustedOf,
) : LauncherInspection {
    override suspend fun failureOf(launcher: String): AutostartFailure? {
        val parsed = FilePath.parseOrNull(launcher, disk.style)
        val path = parsed?.takeIf { found -> found.isAbsolute && found.normalized() == found }
            ?: return AutostartFailure.InvalidLauncher
        return inspected(path)
    }

    override fun toString(): String = "DiskInspection"

    private suspend fun inspected(path: FilePath): AutostartFailure? {
        val real = attempted { disk.entry(path).realPath() }.getOrNull() ?: return AutostartFailure.MissingLauncher
        return kindFailureOf(real) ?: placeFailureOf(path = path, real = real)
    }

    private suspend fun kindFailureOf(real: FilePath): AutostartFailure? {
        val info = disk.entry(real).infoOrNull() ?: return AutostartFailure.MissingLauncher
        val isBundle = real.name.orEmpty().endsWith(BUNDLE)
        val isBundleDirectory = isBundle && info.isDirectory
        return AutostartFailure.InvalidLauncher.takeUnless { info.isFile || isBundleDirectory }
    }

    private suspend fun placeFailureOf(path: FilePath, real: FilePath): AutostartFailure? {
        val named = untrusted(disk)
        val roots = named + named.mapNotNull { root -> attempted { disk.entry(root).realPath() }.getOrNull() }
        val isBelow = roots.any { root -> path.startsWith(root) || real.startsWith(root) }
        return AutostartFailure.UntrustedLauncher.takeIf { isBelow }
    }

    companion object {
        suspend fun untrustedOf(disk: Disk): List<FilePath> {
            val temporary = attempted { disk.temp.path }.getOrNull()
            val downloads = attempted { disk.home.path.resolve(DOWNLOADS) }.getOrNull()
            val shared = SharedTemporary.mapNotNull { text -> FilePath.parseOrNull(text, disk.style) }
            return listOfNotNull(temporary, downloads) + shared.filter { root -> root.isAbsolute }
        }
    }
}
