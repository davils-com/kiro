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

package com.davils.kiro.platform.audio.decode.internal.mpeg

import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.little
import com.davils.kiro.platform.audio.tag.internal.Id3Reader

internal object MpegTags {
    private const val APE: String = "APETAGEX"
    private const val APE_SIZE: Int = 32
    private const val APE_LENGTH: Int = 12
    private const val APE_FLAGS: Int = 20
    private const val WORD: Int = 4
    private const val IS_HEAD: Long = 1L shl 29
    private const val HAS_HEAD: Long = 1L shl 31
    private const val OLD: String = "TAG"
    private const val OLD_SIZE: Int = 128
    private val starts: Set<Int> = setOf('I'.code, 'A'.code, 'T'.code)

    suspend fun sizeAt(feed: ByteFeed, index: Int): Long? {
        val isStart = feed.fill(index + 1) && feed[index] in starts
        if (!isStart) return null
        val size = newSizeAt(feed, index) ?: apeSizeAt(feed, index) ?: oldSizeAt(feed, index)
        val rest = feed.size?.let { end -> end - feed.position - index } ?: Long.MAX_VALUE
        return size?.takeIf { count -> count <= rest }
    }

    suspend fun behind(feed: ByteFeed): Long {
        val end = feed.size ?: return 0L
        val here = feed.position
        val old = sizeBefore(feed = feed, end = end, start = here, size = OLD_SIZE, find = ::oldSizeAt)
        val ape = sizeBefore(feed = feed, end = end - old, start = here, size = APE_SIZE, find = ::apeSizeBefore)
        feed.moveTo(here)
        return (old + ape).coerceAtMost(end - here)
    }

    private suspend fun sizeBefore(
        feed: ByteFeed,
        end: Long,
        start: Long,
        size: Int,
        find: suspend (ByteFeed, Int) -> Long?,
    ): Long {
        val place = end - size
        if (place < start) return 0L
        feed.moveTo(place)
        return find(feed, 0) ?: 0L
    }

    private suspend fun newSizeAt(feed: ByteFeed, index: Int): Long? {
        if (!feed.fill(index + Id3Reader.HEAD)) return null
        val start = feed.offset + index
        val head = feed.array.copyOfRange(fromIndex = start, toIndex = start + Id3Reader.HEAD)
        return Id3Reader.sizeOf(head)?.toLong()
    }

    private suspend fun apeSizeAt(feed: ByteFeed, index: Int): Long? {
        val flags = apeAt(feed = feed, index = index, place = APE_FLAGS) ?: return null
        val length = apeAt(feed = feed, index = index, place = APE_LENGTH).takeIf { flags and IS_HEAD != 0L }
        return APE_SIZE + (length ?: 0L)
    }

    private suspend fun apeSizeBefore(feed: ByteFeed, index: Int): Long? {
        val flags = apeAt(feed = feed, index = index, place = APE_FLAGS) ?: return null
        val length = apeAt(feed = feed, index = index, place = APE_LENGTH)
        val head = APE_SIZE.takeIf { flags and HAS_HEAD != 0L } ?: 0
        return length?.plus(head)
    }

    private suspend fun apeAt(feed: ByteFeed, index: Int, place: Int): Long? {
        val isApe = feed.fill(index + APE_SIZE) && names(feed = feed, index = index, name = APE)
        return feed.takeIf { isApe }?.run { array.little(index = offset + index + place, size = WORD) }
    }

    private suspend fun oldSizeAt(feed: ByteFeed, index: Int): Long? {
        val isLast = feed.fill(index + OLD_SIZE) && !feed.fill(index + OLD_SIZE + 1)
        return OLD_SIZE.toLong().takeIf { isLast && names(feed = feed, index = index, name = OLD) }
    }

    private fun names(feed: ByteFeed, index: Int, name: String): Boolean =
        feed.array.latin(index = feed.offset + index, size = name.length) == name
}
