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

package com.davils.kiro.application.addon.instance.internal

import com.davils.katalog.files.Disk
import com.davils.katalog.files.FileError
import com.davils.katalog.files.FileException
import com.davils.katalog.files.FilePath
import com.davils.katalog.files.PathStyle
import com.davils.knot.platform.OperatingSystem
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import java.security.MessageDigest

private const val PURPOSE: String = "kiro.instance:"

private const val DIGEST: String = "SHA-256"

private const val ID_LENGTH: Int = 32

private const val NAME_BYTES: Int = 8

private val MACHINE_ID: Regex = Regex("[0-9a-f]{$ID_LENGTH}")

private val PLACES: List<FilePath> = listOf("/etc/machine-id", "/var/lib/dbus/machine-id").map { place ->
    FilePath.parse(place, PathStyle.Posix)
}

internal class Machines(private val disk: Disk, private val places: List<FilePath> = PLACES) {
    suspend fun nameOf(system: OperatingSystem?): String? {
        if (system != OperatingSystem.Linux) return null
        val id = places.firstNotNullOfOrNull { place -> idOf(place) }
        return id?.let(::hashed)
    }

    private suspend fun idOf(place: FilePath): String? {
        val read = attempted { textOf(place) }
        val isAbsent = (read.exceptionOrNull() as? FileException)?.error == FileError.NotFound
        if (isAbsent) return null
        val text = read.getOrThrow()
        return text.trim().takeIf(MACHINE_ID::matches)
    }

    private suspend fun textOf(place: FilePath): String {
        val file = disk.file(place)
        return file.open { read() }.use { channel ->
            val bytes = ByteArray(ID_LENGTH + 2)
            val count = channel.read(at = 0, into = bytes)
            val found = bytes.copyOf(maxOf(a = count, b = 0))
            found.decodeToString()
        }
    }

    private fun hashed(id: String): String {
        val digest = MessageDigest.getInstance(DIGEST).digest("$PURPOSE$id".encodeToByteArray())
        return digest.toHexString(startIndex = 0, endIndex = NAME_BYTES)
    }
}
