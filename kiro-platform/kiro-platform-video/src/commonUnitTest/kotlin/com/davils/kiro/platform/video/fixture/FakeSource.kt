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

package com.davils.kiro.platform.video.fixture

import com.davils.kiro.platform.audio.source.MediaReader
import com.davils.kiro.platform.audio.source.MediaSource

internal class FakeSource(
    private val content: ByteArray,
    private val limit: Int = Int.MAX_VALUE,
    private val isMeasured: Boolean = true,
) : MediaSource {
    var closed: Int = 0
        private set

    override suspend fun open(): MediaReader = object : MediaReader {
        override val size: Long? = content.size.toLong().takeIf { isMeasured }

        override suspend fun read(at: Long, into: ByteArray, offset: Int, length: Int): Int {
            check(at < limit) { "The disk is gone" }
            val start = at.toInt()
            val count = minOf(a = length, b = content.size - start)
            repeat(count) { index -> into[offset + index] = content[start + index] }
            return count.takeIf { found -> found > 0 } ?: -1
        }

        override fun close() {
            closed++
        }
    }
}
