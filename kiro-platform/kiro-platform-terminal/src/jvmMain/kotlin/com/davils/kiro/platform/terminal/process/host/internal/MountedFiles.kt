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

package com.davils.kiro.platform.terminal.process.host.internal

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileAttributes
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.readText
import com.davils.katalog.directories.HostPath
import com.davils.katalog.local.SymbolicLinkPolicy
import com.davils.katalog.local.local
import com.davils.kiro.platform.terminal.process.host.HostFiles
import com.davils.kiro.platform.terminal.process.host.TerminalSystem
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val SCHEME: String = "terminal-host"

private const val DRIVE: Int = 3

private const val MOST_LINKS: Int = 16

private const val EXECUTE: Int = 0b001_001_001

internal class MountedFiles(
    private val files: FileSystem,
    private val system: TerminalSystem,
    private val root: String = "/",
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : HostFiles {
    private val lock = Mutex()
    private val mounted: MutableMap<String, Boolean> = mutableMapOf()

    override suspend fun text(path: String): String? {
        val place = placeOf(path) ?: return null
        return files.readText(place).getOrNull()
    }

    override suspend fun isProgram(path: String): Boolean {
        val place = placeOf(path) ?: return false
        val found = files.stat(place).getOrNull()
        return found?.isFile == true && (system == TerminalSystem.Windows || isStartable(found))
    }

    override suspend fun isFile(path: String): Boolean {
        val place = placeOf(path) ?: return false
        val found = files.stat(place).getOrNull()
        return found?.isFile == true
    }

    override suspend fun isFolder(path: String): Boolean {
        val place = placeOf(path) ?: return false
        val found = files.stat(place).getOrNull()
        return found?.isDirectory == true
    }

    override suspend fun realOf(path: String): String {
        if (system == TerminalSystem.Windows) return path.lowercase()
        var found = path
        var turn = 0
        do {
            val next = linkOf(found)
            found = next ?: found
            turn++
        } while (next != null && turn < MOST_LINKS)
        return found
    }

    override suspend fun close() {
        withContext(NonCancellable) {
            lock.withLock {
                mounted.filterValues { isMounted -> isMounted }.keys.forEach { name -> files.unmount(Scheme.of(name)) }
                mounted.clear()
            }
        }
    }

    private fun isStartable(found: FileAttributes): Boolean {
        val bits = found.permissions?.bits ?: 0
        return bits and EXECUTE != 0
    }

    private suspend fun linkOf(path: String): String? {
        val parts = path.split('/').filter(String::isNotEmpty)
        val starts = parts.indices.map { index -> parts.take(index + 1).joinToString(prefix = "/", separator = "/") }
        val link = starts.firstNotNullOfOrNull { start ->
            val target = placeOf(start)?.let { place -> files.readLink(place).getOrNull() }
            target?.let { found -> start to found }
        } ?: return null
        val [start, target] = link
        val base = start.substringBeforeLast('/')
        return HostPaths.normal(target.takeIf { it.startsWith('/') } ?: "$base/$target") + path.removePrefix(start)
    }

    private suspend fun placeOf(path: String): Path? {
        val isDrive = system == TerminalSystem.Windows
        val start = path.take(DRIVE).takeIf { isDrive } ?: root
        val name = "$SCHEME-${start.first().lowercase()}".takeIf { isDrive } ?: SCHEME
        val below = path.takeIf { !isDrive } ?: path.drop(DRIVE)
        if (!isMounted(name, start)) return null
        return Path.root(Scheme.of(name)).resolveOrNull(below.replace(oldChar = '\\', newChar = '/').trim('/'))
    }

    private suspend fun isMounted(name: String, start: String): Boolean = lock.withLock {
        mounted.getOrPut(name) { mount(name, start) }
    }

    private suspend fun mount(name: String, start: String): Boolean {
        val place = isolated { HostPath.parse(start) }
        val found = place.getOrNull() ?: return false
        val result = files.mount(Scheme.of(name)) {
            isWatched = false
            isReadOnly = true
            local {
                root = found
                symbolicLinks = SymbolicLinkPolicy.FollowInsideRoot
                context = dispatcher
            }
        }
        return result is FileResult.Success
    }
}
