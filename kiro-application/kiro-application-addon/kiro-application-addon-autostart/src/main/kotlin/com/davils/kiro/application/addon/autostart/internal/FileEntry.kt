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

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileFailure
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readBytes
import com.davils.katalog.core.writeText
import com.davils.kiro.application.addon.autostart.AutostartFailure
import com.davils.kiro.application.addon.autostart.Limits
import kotlinx.io.bytestring.decodeToString

internal class FileEntry(
    private val files: FileSystem,
    name: String,
    override val launcher: String,
    private val content: String?,
    private val isTurnedOff: (String) -> Boolean = { _ -> false },
) : Entry {
    private val path: Path = Path.parse("${Placement.AUTOSTART}://$name")
    private val temporary: Path = Path.parse("${Placement.AUTOSTART}://.$name.kiro")

    override suspend fun read(): Reading {
        if (isLink(path)) return Reading.Foreign
        return when (val read = files.readBytes(path, length = MAX_READ)) {
            is FileResult.Success -> readingOf(read.value.size, read.value.decodeToString())
            is FileResult.Failure -> Reading.Absent.takeIf { read.failure == FileFailure.NotFound } ?: STORAGE
        }
    }

    override suspend fun write(): Reading {
        val text = content ?: return Reading.Failed(AutostartFailure.InvalidLauncher)
        return placed(text)
    }

    override suspend fun remove(): Reading {
        val deleted = files.delete(path)
        val isGone = deleted is FileResult.Success || deleted.failureOrNull()?.failure == FileFailure.NotFound
        return Reading.Absent.takeIf { isGone } ?: STORAGE
    }

    override fun toString(): String = "FileEntry"

    private suspend fun placed(text: String): Reading {
        unlinked(temporary)
        val written = files.writeText(path = temporary, text = text)
        val moved = (written as? FileResult.Success)?.let { _ ->
            unlinked(path)
            files.move(source = temporary, target = path, isOverwriting = true)
        }
        if (moved is FileResult.Success) return Reading.Ours
        val _ = files.delete(temporary)
        return STORAGE
    }

    private fun readingOf(size: Int, text: String): Reading {
        if (size > Limits.MAX_ENTRY_BYTES) return Reading.Foreign
        val turnedOff = Reading.DisabledByUser.takeIf { isTurnedOff(text) } ?: Reading.Foreign
        return Reading.Ours.takeIf { text == content } ?: turnedOff
    }

    private suspend fun isLink(path: Path): Boolean = files.readLink(path) is FileResult.Success

    private suspend fun unlinked(path: Path) {
        if (!isLink(path)) return
        val _ = files.delete(path)
    }

    private fun FileResult<*>.failureOrNull(): FileResult.Failure? = this as? FileResult.Failure

    private companion object {
        const val MAX_READ: Long = Limits.MAX_ENTRY_BYTES + 1L

        val STORAGE: Reading = Reading.Failed(AutostartFailure.Storage)
    }
}
