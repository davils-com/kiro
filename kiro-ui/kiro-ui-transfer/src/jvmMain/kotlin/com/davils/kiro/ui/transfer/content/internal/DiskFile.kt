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

package com.davils.kiro.ui.transfer.content.internal

import com.davils.katalog.files.Disk
import com.davils.katalog.files.info
import com.davils.katalog.files.read
import com.davils.katalog.files.toFilePath
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.size.DataSize
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.runBlocking
import kotlinx.io.Source
import kotlinx.io.readByteArray
import java.nio.file.Path
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import com.davils.katalog.files.DiskFile as StoredFile

internal class DiskFile(val path: Path, private val dispatcher: CoroutineDispatcher) : TransferFile {
    override val name: String get() = "${path.fileName ?: path}"

    override val size: DataSize?
        get() {
            val measured = isolated { runBlocking { storedIn(EmptyCoroutineContext).info() } }
            val found = measured.getOrNull()?.takeIf { info -> info.isFile }
            return found?.size
        }

    override suspend fun readBytes(limit: DataSize): Outcome<ByteArray, TransferRefusal> {
        val read = attempted { storedIn(dispatcher).read { source -> bytesOf(source, limit) } }
        return read.getOrDefault(Outcome.Failure(TransferRefusal.Unreadable))
    }

    override fun equals(other: Any?): Boolean = other is DiskFile && path == other.path

    override fun hashCode(): Int = path.hashCode()

    override fun toString(): String = "TransferFile"

    private fun storedIn(context: CoroutineContext): StoredFile = Disk(context).file(path.toFilePath())

    private fun bytesOf(source: Source, limit: DataSize): Outcome<ByteArray, TransferRefusal> {
        val most = limit.bytes.coerceAtMost(Int.MAX_VALUE - RESERVE)
        if (source.request(most + 1)) return Outcome.Failure(TransferRefusal.TooLarge)
        return Outcome.Success(source.readByteArray())
    }

    private companion object {
        const val RESERVE: Long = 16L
    }
}
