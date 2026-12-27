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
package com.davils.kiro.application.addon.secret.audit.internal

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.file.WriteMode
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.lines
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readBytes
import com.davils.katalog.core.writeText
import com.davils.kiro.application.addon.secret.internal.FileExclusion
import kotlinx.coroutines.flow.Flow
import kotlinx.io.bytestring.decodeToString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val TAIL: Long = 8_192

private const val PREFIX: String = "audit-"

private const val SUFFIX: String = ".log"

private val directory: Path = Path.parse("logs://secrets")

private val guard: Path = Path.parse("logs://secrets/audit.lock")

private val patience: Duration = 5.seconds

internal class AuditFile(private val files: FileSystem) {
    private val exclusion: FileExclusion =
        FileExclusion(files = files, directory = directory, guard = guard, timeout = patience)

    suspend fun size(name: String = CURRENT): Long = files.stat(pathOf(name)).getOrNull()?.size ?: 0

    suspend fun lastLine(name: String = CURRENT): String? {
        val size = size(name)
        if (size == 0L) return null
        val bytes = files.readBytes(path = pathOf(name), offset = maxOf(a = 0, b = size - TAIL)).getOrThrow()
        val text = bytes.decodeToString()
        return text.trimEnd('\n').substringAfterLast('\n')
    }

    suspend fun append(line: String) {
        val _ = files.writeText(path = pathOf(CURRENT), text = "$line\n", mode = WriteMode.Append).getOrThrow()
    }

    suspend fun archive(name: String) {
        val _ = files.move(source = pathOf(CURRENT), target = pathOf(name)).getOrThrow()
    }

    suspend fun archives(): List<String> {
        val entries = files.list(directory).getOrThrow()
        val names = entries.mapNotNull { entry -> entry.path.name }
        val numbers = names.mapNotNull(::numberOf).sortedDescending()
        return numbers.map(::archiveOf)
    }

    fun archiveOf(number: Long): String = "$PREFIX$number$SUFFIX"

    fun lines(name: String): Flow<FileResult<String>> = files.lines(pathOf(name))

    suspend fun <T> exclusively(block: suspend () -> T): T = exclusion.run(
        onFailure = { failure -> throw IllegalStateException("The audit trail is out of reach: ${failure.failure}") },
        block = block,
    )

    private fun numberOf(name: String): Long? {
        val number = name.removeSurrounding(prefix = PREFIX, suffix = SUFFIX)
        return number.takeUnless { found -> found == name }?.toLongOrNull()
    }

    private fun pathOf(name: String): Path = Path.parse("logs://secrets/$name")

    companion object {
        const val CURRENT: String = "audit.log"
    }
}
