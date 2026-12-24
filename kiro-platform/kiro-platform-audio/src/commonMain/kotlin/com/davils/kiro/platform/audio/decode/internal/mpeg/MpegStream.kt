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

import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.ByteFeed

internal class MpegStream(private val feed: ByteFeed) {
    private var pattern: MpegHead? = null

    suspend fun next(): MpegHead? {
        var searched = 0
        while (feed.fill(MpegHead.SIZE) && searched < Limits.SEARCH) {
            val head = MpegHead.of(bytes = feed.array, start = feed.offset)
            if (head != null && isTrue(head)) {
                pattern = pattern ?: head
                return head
            }
            feed.skip(1)
            searched++
        }
        return null
    }

    private suspend fun isTrue(head: MpegHead): Boolean {
        val known = pattern
        val isOther = known != null && !head.isLike(known)
        val isShort = !feed.fill(head.size)
        if (isOther || isShort) return known != null && !isOther
        return isFollowed(head = head, isKnown = known != null)
    }

    private suspend fun isFollowed(head: MpegHead, isKnown: Boolean): Boolean {
        if (!feed.fill(head.size + MpegHead.SIZE)) return true
        return MpegHead.of(bytes = feed.array, start = feed.offset + head.size)?.isLike(head) ?: isKnown
    }
}
