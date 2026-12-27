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

package com.davils.kiro.platform.audio.decode.internal.ogg

import com.davils.kiro.platform.audio.decode.internal.ByteFeed

internal class OggSearch(private val feed: ByteFeed) {
    private var misses = 0
    var broken: Long? = null
        private set

    suspend fun first(position: Long, end: Long, isRight: (OggPage) -> Boolean): OggPage? {
        restart(position)
        var page = next(end)
        while (page != null && !isRight(page)) page = next(end)
        return page
    }

    suspend fun last(first: Long): List<OggPage> {
        val size = feed.size ?: return emptyList()
        val here = feed.position
        val pages = mutableListOf<OggPage>()
        restart((size - TAIL).coerceAtLeast(first))
        var page = next(size)
        while (page != null) {
            pages += page
            page = next(size)
        }
        feed.moveTo(here)
        return pages
    }

    private fun restart(position: Long) {
        feed.moveTo(position)
        misses = 0
        broken = null
    }

    private suspend fun next(end: Long): OggPage? {
        val last = minOf(a = end, b = feed.position + OggPage.LARGEST)
        var page: OggPage? = null
        while (page == null && misses < MOST_MISSES && isFound(last)) {
            page = OggPage.read(feed)
            if (page == null) {
                broken = feed.position
                feed.skip(1)
                misses++
            }
        }
        return page
    }

    private suspend fun isFound(end: Long): Boolean {
        while (feed.position < end && feed.fill(OggPage.HEAD)) {
            val isMark = OggPage.MARK.indices.all { index -> feed[index] == OggPage.MARK[index].code }
            if (isMark) return true
            feed.skip(1)
        }
        return false
    }

    private companion object {
        const val TAIL: Long = 128L * 1024L
        const val MOST_MISSES: Int = 16
    }
}
