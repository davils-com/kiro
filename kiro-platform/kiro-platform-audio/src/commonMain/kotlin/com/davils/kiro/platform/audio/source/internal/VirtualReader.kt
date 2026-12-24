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

package com.davils.kiro.platform.audio.source.internal

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readBytes
import com.davils.kiro.platform.audio.source.MediaReader

internal class VirtualReader private constructor(
    private val system: FileSystem,
    private val path: Path,
    override val size: Long,
) : MediaReader {
    override suspend fun read(at: Long, into: ByteArray, offset: Int, length: Int): Int {
        if (at >= size) return -1
        val bytes = system.readBytes(path = path, offset = at, length = length.toLong()).orThrow()
        bytes.copyInto(destination = into, destinationOffset = offset)
        return bytes.size
    }

    override fun close(): Unit = Unit

    companion object {
        suspend fun open(system: FileSystem, path: Path): VirtualReader {
            val attributes = system.stat(path).orThrow()
            return VirtualReader(system = system, path = path, size = attributes.size)
        }

        private fun <T> FileResult<T>.orThrow(): T = when (this) {
            is FileResult.Success -> value
            is FileResult.Failure -> throw UnreadableFile(failure)
        }
    }
}
