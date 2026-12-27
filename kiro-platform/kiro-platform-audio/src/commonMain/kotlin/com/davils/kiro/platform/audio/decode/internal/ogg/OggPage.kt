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
import com.davils.kiro.platform.audio.decode.internal.Checksum
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.little
import com.davils.kiro.platform.audio.decode.internal.unsigned

internal class OggPage private constructor(
    val start: Long,
    private val bytes: ByteArray,
    private val bodyStart: Int,
) {
    val isContinued: Boolean get() = bytes.unsigned(FLAGS) and CONTINUED != 0

    val isFirst: Boolean get() = bytes.unsigned(FLAGS) and FIRST != 0

    val isLast: Boolean get() = bytes.unsigned(FLAGS) and LAST != 0

    val isOpen: Boolean get() = bytes.unsigned(COUNT) > 0 && bytes.unsigned(bodyStart - 1) == FULL

    val place: Long? get() = bytes.little(index = PLACE, size = PLACE_SIZE).takeIf { value -> value >= 0L }

    val stream: Long get() = bytes.little(index = STREAM, size = WORD)

    fun pieces(): List<ByteArray> {
        val pieces = mutableListOf<ByteArray>()
        var start = bodyStart
        var end = bodyStart
        for (index in HEAD..<bodyStart) {
            val size = bytes.unsigned(index)
            end += size
            if (size < FULL || index == bodyStart - 1) {
                pieces += bytes.copyOfRange(fromIndex = start, toIndex = end)
                start = end
            }
        }
        return pieces
    }

    companion object {
        const val HEAD: Int = 27
        const val LARGEST: Int = 65_307
        const val MARK: String = "OggS"
        private const val WORD: Int = 4
        private const val FLAGS: Int = 5
        private const val PLACE: Int = 6
        private const val PLACE_SIZE: Int = 8
        private const val STREAM: Int = 14
        private const val SUM: Int = 22
        private const val COUNT: Int = 26
        private const val FULL: Int = 255
        private const val CONTINUED: Int = 1
        private const val FIRST: Int = 2
        private const val LAST: Int = 4
        private val GAP: ByteArray = ByteArray(WORD)

        suspend fun read(feed: ByteFeed): OggPage? {
            val bodyStart = bodyStartOf(feed) ?: return null
            val size = bodyStart + (HEAD..<bodyStart).sumOf { index -> feed[index] }
            val isWhole = feed.fill(size) && isRight(bytes = feed.array, start = feed.offset, size = size)
            val whole = feed.takeIf { isWhole }
            return whole?.run { OggPage(start = position, bytes = take(size), bodyStart = bodyStart) }
        }

        suspend fun isMarked(feed: ByteFeed): Boolean =
            feed.fill(WORD) && feed.array.latin(index = feed.offset, size = WORD) == MARK

        private suspend fun bodyStartOf(feed: ByteFeed): Int? {
            if (!feed.fill(HEAD)) return null
            val isMarked = feed.array.latin(index = feed.offset, size = WORD) == MARK && feed[WORD] == 0
            val bodyStart = HEAD + feed[COUNT]
            return bodyStart.takeIf { size -> isMarked && feed.fill(size) }
        }

        suspend fun require(feed: ByteFeed): OggPage =
            read(feed) ?: throw AudioException(AudioFailureReason.Damaged, feed.position)

        private fun isRight(bytes: ByteArray, start: Int, size: Int): Boolean {
            val at = start + SUM
            val head = Checksum.OggPage.of(bytes = bytes, start = start, end = at)
            val gap = Checksum.OggPage.of(bytes = GAP, start = 0, end = WORD, initial = head)
            val sum = Checksum.OggPage.of(bytes = bytes, start = at + WORD, end = start + size, initial = gap)
            return bytes.little(index = at, size = WORD).toInt() == sum
        }
    }
}
