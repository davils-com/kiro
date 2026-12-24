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

package com.davils.kiro.platform.audio.decode.internal.vorbis

import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.ogg.OggPacket
import com.davils.kiro.platform.audio.decode.internal.ogg.OggStream

internal class VorbisPackets(
    private val stream: OggStream,
    private val first: Long,
    private val sizeOf: (ByteArray) -> Int?,
) {
    private val waiting = ArrayDeque<OggPacket>()

    suspend fun next(): OggPacket? = waiting.removeFirstOrNull() ?: stream.next()

    suspend fun begin(): Long {
        val end = gathered()
        val place = beginOf(end) ?: 0L
        return place.takeUnless { end?.isLast == true } ?: place.coerceAtLeast(0L)
    }

    suspend fun moveBefore(place: Long): Long? {
        waiting.clear()
        val isLater = stream.moveBefore(place = place, first = first)
        if (!isLater) return null
        return beginOf(gathered()?.takeUnless(OggPacket::isLast)) ?: Long.MAX_VALUE
    }

    private suspend fun gathered(): OggPacket? {
        var size = 0L
        var found = stream.next()
        while (found != null) {
            waiting += found
            size += found.bytes.size
            if (found.place != null) return found
            ensure(waiting.size < Limits.PACKETS && size <= Limits.WINDOW)
            found = stream.next()
        }
        return null
    }

    private fun beginOf(end: OggPacket?): Long? {
        val sizes = waiting.mapNotNull { found -> sizeOf(found.bytes) }
        val count = sizes.zipWithNext { before, after -> (before + after) / 4 }.sum()
        return end?.place?.minus(count)
    }
}
