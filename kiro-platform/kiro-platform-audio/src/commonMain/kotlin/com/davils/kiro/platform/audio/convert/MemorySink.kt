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

package com.davils.kiro.platform.audio.convert

import com.davils.kiro.platform.audio.Limits
import kotlinx.io.bytestring.ByteString

/**
 * Keeps a converted sound in memory, for a short one or to pass it on as a whole.
 *
 * @param limit the most bytes it takes.
 * @throws IllegalArgumentException if [limit] is negative.
 * @since 1.0.0
 */
public class MemorySink(private val limit: Int = Limits.SINK) : MediaSink {
    private var bytes = ByteArray(0)
    private var size = 0

    init {
        require(limit >= 0) { "A sink cannot take $limit bytes" }
    }

    override suspend fun write(at: Long, from: ByteArray) {
        val end = at + from.size
        require(at in 0L..size) { "A gap lies before $at" }
        require(end <= limit) { "The sound needs more than $limit bytes" }
        if (end > bytes.size) bytes = bytes.copyOf(maxOf(a = end, b = minOf(a = size * 2L, b = limit.toLong())).toInt())
        from.copyInto(destination = bytes, destinationOffset = at.toInt())
        size = maxOf(a = size, b = end.toInt())
    }

    /**
     * Returns what was written.
     *
     * @return a copy of the bytes.
     * @since 1.0.0
     */
    public fun toByteString(): ByteString = ByteString(data = bytes, startIndex = 0, endIndex = size)
}
