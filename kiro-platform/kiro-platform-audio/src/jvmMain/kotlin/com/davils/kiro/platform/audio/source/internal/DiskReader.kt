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

import com.davils.katalog.files.DiskFile
import com.davils.katalog.files.FileChannel
import com.davils.kiro.platform.audio.source.MediaReader
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kore.core.annotation.DavilsInternal

@OptIn(DavilsInternal::class)
internal class DiskReader private constructor(
    private val channel: FileChannel,
    override val size: Long,
) : MediaReader {
    override suspend fun read(at: Long, into: ByteArray, offset: Int, length: Int): Int =
        channel.read(at = at, into = into, offset = offset, length = length)

    override fun close() {
        channel.close()
    }

    companion object {
        suspend fun open(file: DiskFile): DiskReader {
            val channel = file.open()
            val size = builtOn(channel::close) { channel.size() }
            return DiskReader(channel = channel, size = size.bytes)
        }
    }
}
