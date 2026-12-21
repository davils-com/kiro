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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.linux

import com.davils.katalog.files.Disk
import com.davils.katalog.files.FileError
import com.davils.katalog.files.FileException
import com.davils.katalog.files.FilePath
import com.davils.katalog.files.PathStyle
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted

private const val ID: String = "FLATPAK_ID"

private const val INFO: String = "/.flatpak-info"

private const val SECTION: String = "[Application]"

private const val NAME: String = "name="

private const val MAX_ID: Int = 255

private const val MAX_INFO: Int = 65_536

private val Valid: Regex = Regex("[A-Za-z_][A-Za-z0-9_-]*(\\.[A-Za-z_][A-Za-z0-9_-]*)+")

/**
 * Finds out whether the process runs in a sandbox of Flatpak, from `FLATPAK_ID` or from `/.flatpak-info`, which is
 * read through Katalog and at most 64 KiB of it.
 *
 * @since 1.0.0
 */
@DavilsInternal
public object Flatpak {
    /**
     * Finds the sandbox.
     *
     * @param environment the variables of the environment.
     * @param disk reads `/.flatpak-info`.
     * @param info the path of the file, `/.flatpak-info` unless a test names another.
     * @return the sandbox, or `null` if the process runs in none. A file that is there but cannot be read or is too
     * large counts as a sandbox without an id.
     * @since 1.0.0
     */
    public suspend fun detect(
        environment: (String) -> String?,
        disk: Disk,
        info: FilePath = FilePath.parse(INFO, PathStyle.Posix),
    ): FlatpakSandbox? {
        val named = environment(ID)?.takeIf(::isValid)
        if (named != null) return FlatpakSandbox(named)
        val read = attempted { textOf(disk, info) }
        val isAbsent = (read.exceptionOrNull() as? FileException)?.error == FileError.NotFound
        return FlatpakSandbox(idOf(read.getOrNull())).takeUnless { isAbsent }
    }

    /**
     * Tells whether a text is a valid id of an application, as Flatpak requires it.
     *
     * @param id the text.
     * @return whether it is valid.
     * @since 1.0.0
     */
    public fun isValid(id: String): Boolean = id.length <= MAX_ID && Valid.matches(id)

    private suspend fun textOf(disk: Disk, info: FilePath): String? {
        val file = disk.file(info)
        return file.open { read() }.use { channel ->
            val bytes = ByteArray(MAX_INFO + 1)
            val count = channel.read(at = 0, into = bytes)
            val read = bytes.copyOf(maxOf(a = count, b = 0))
            read.decodeToString().takeIf { count <= MAX_INFO }
        }
    }

    private fun idOf(text: String?): String? {
        val lines = text?.lines().orEmpty()
        val trimmed = lines.map(String::trim)
        val after = trimmed.dropWhile { line -> line != SECTION }.drop(1)
        val section = after.takeWhile { line -> !line.startsWith("[") }
        val name = section.firstOrNull { line -> line.startsWith(NAME) }?.removePrefix(NAME)
        return name?.run { trim().takeIf(::isValid) }
    }
}
