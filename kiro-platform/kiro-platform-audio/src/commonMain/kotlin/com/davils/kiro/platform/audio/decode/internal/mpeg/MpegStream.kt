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

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ByteFeed

internal class MpegStream(private val feed: ByteFeed) {
    private var pattern: MpegHead? = null

    suspend fun next(): MpegHead? {
        var searched = 0
        var isGap = false
        while (feed.fill(MpegHead.SIZE) && searched < Limits.SEARCH) {
            val head = headAt(0)?.takeIf { found -> isTrue(head = found, isGap = isGap) }
            if (head != null) {
                pattern = pattern ?: head
                return head
            }
            val tag = MpegTags.sizeAt(feed = feed, index = 0)
            feed.moveTo(feed.position + (tag ?: 1L))
            if (tag == null) searched++
            isGap = true
        }
        val isLost = pattern != null && searched >= Limits.SEARCH
        if (isLost) throw AudioException(AudioFailureReason.Damaged, feed.position)
        return null
    }

    private suspend fun isTrue(head: MpegHead, isGap: Boolean): Boolean {
        val known = pattern
        val isOther = known != null && !head.isLike(known)
        if (isOther) refuse(head)
        if (isOther || (known != null && !isGap)) return !isOther
        return isBacked(head)
    }

    private suspend fun isBacked(head: MpegHead): Boolean {
        if (!feed.fill(head.size)) return false
        val isLast = !feed.fill(head.size + MpegHead.SIZE)
        return isLast || headAt(head.size)?.isLike(head) == true || MpegTags.sizeAt(feed, head.size) != null
    }

    private suspend fun refuse(head: MpegHead) {
        var at = 0
        var count = 0
        var current: MpegHead? = head
        while (current != null && count < CERTAIN) {
            at += current.size
            current = headAt(at).takeIf { found -> found?.isLike(head) == true }
            count++
        }
        if (current != null) throw AudioException(AudioFailureReason.Unsupported, feed.position)
    }

    private suspend fun headAt(index: Int): MpegHead? {
        val isInside = feed.fill(index + MpegHead.SIZE)
        return feed.takeIf { isInside }?.run { MpegHead.of(bytes = array, start = offset + index) }
    }

    private companion object {
        const val CERTAIN: Int = 3
    }
}
