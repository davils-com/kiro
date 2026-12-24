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

import com.davils.kiro.platform.audio.source.MediaReader
import kotlinx.io.bytestring.ByteString

internal class MemoryReader(private val bytes: ByteString) : MediaReader {
    override val size: Long = bytes.size.toLong()

    override suspend fun read(at: Long, into: ByteArray, offset: Int, length: Int): Int {
        if (at >= size) return -1
        val start = at.toInt()
        val count = minOf(a = length, b = bytes.size - start)
        bytes.copyInto(destination = into, destinationOffset = offset, startIndex = start, endIndex = start + count)
        return count
    }

    override fun close(): Unit = Unit
}
