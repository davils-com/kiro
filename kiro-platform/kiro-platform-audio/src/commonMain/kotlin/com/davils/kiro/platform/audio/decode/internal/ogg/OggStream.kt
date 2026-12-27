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

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ByteFeed

internal class OggStream private constructor(private val feed: ByteFeed, private val stream: Long) {
    private val ready = ArrayDeque<OggPacket>()
    private val joint = OggJoint()
    private val search = OggSearch(feed)
    private var hasBegun = false
    private var isDone = false

    suspend fun next(): OggPacket? {
        while (ready.isEmpty() && !isDone) {
            val page = nextPage()
            if (page != null) add(page)
            if (page == null) isDone = true
        }
        return ready.removeFirstOrNull()
    }

    suspend fun require(): OggPacket = next() ?: throw AudioException(AudioFailureReason.Damaged, feed.position)

    private suspend fun nextPage(): OggPage? {
        var page: OggPage? = null
        var isFollowed = false
        while (page == null && !isFollowed && feed.fill(OggPage.HEAD)) {
            val found = OggPage.require(feed)
            isFollowed = hasBegun && found.isFirst
            if (isFollowed) feed.moveTo(found.start)
            page = found.takeIf { !isFollowed && found.stream == stream }
        }
        return page
    }

    private fun add(page: OggPage) {
        hasBegun = true
        isDone = page.isLast
        if (!page.isContinued) joint.clear()
        val isLost = page.isContinued && !joint.isOpen
        val pieces = page.pieces()
        val whole = pieces.size - (1.takeIf { page.isOpen } ?: 0)
        pieces.forEachIndexed { index, piece ->
            val isKept = index > 0 || !isLost
            if (isKept) joint.add(piece)
            if (isKept && index < whole) ready += packetOf(page = page, isEnd = index == whole - 1)
        }
    }

    private fun packetOf(page: OggPage, isEnd: Boolean): OggPacket =
        OggPacket(bytes = joint.take(), place = page.place.takeIf { isEnd }, isLast = isEnd && page.isLast)

    suspend fun moveBefore(place: Long, first: Long): Boolean {
        ready.clear()
        joint.clear()
        isDone = false
        var low = first
        var high = feed.size ?: first
        var start = first
        while (place > 0L && high - low > CLOSE) {
            val middle = low + (high - low) / 2
            val found = search.first(position = middle, end = high) { page -> placeOf(page) != null }
            val isBefore = found?.place?.let { value -> value < place } == true
            if (!isBefore) high = middle
            if (isBefore) {
                low = middle
                start = found.start
            }
        }
        feed.moveTo(start)
        return start > first
    }

    private fun placeOf(page: OggPage): Long? = page.place.takeIf { page.stream == stream }

    suspend fun lastPlace(first: Long): Long? {
        val pages = search.last(first).takeUnless(::isChained)
        return pages?.run { mapNotNull(::placeOf).lastOrNull() }
    }

    suspend fun isChained(first: Long): Boolean = isChained(search.last(first))

    private fun isChained(pages: List<OggPage>): Boolean {
        val isForeign = pages.isNotEmpty() && pages.none { page -> page.stream == stream }
        return isForeign || pages.any(OggPage::isFirst) || isBrokenBehind(pages)
    }

    private fun isBrokenBehind(pages: List<OggPage>): Boolean {
        val last = pages.lastOrNull { page -> page.stream == stream }
        val broken = search.broken
        return broken != null && last?.isLast == true && broken > last.start
    }

    companion object {
        private const val CLOSE: Long = 8_192L

        suspend fun open(feed: ByteFeed): Pair<OggStream, ByteArray> {
            val page = OggPage.require(feed)
            return opened(feed = feed, page = page) ?: throw AudioException(AudioFailureReason.Damaged, feed.position)
        }

        suspend fun after(feed: ByteFeed): Pair<OggStream, ByteArray>? {
            val page = OggGap(feed).end()
            return page?.let { found -> opened(feed = feed, page = found) }
        }

        private fun opened(feed: ByteFeed, page: OggPage): Pair<OggStream, ByteArray>? {
            val head = page.takeIf(OggPage::isFirst)?.pieces()
            return head?.firstOrNull()?.let { bytes -> OggStream(feed = feed, stream = page.stream) to bytes }
        }
    }
}
