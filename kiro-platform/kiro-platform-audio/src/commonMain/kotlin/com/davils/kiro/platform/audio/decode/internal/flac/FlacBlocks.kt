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

package com.davils.kiro.platform.audio.decode.internal.flac

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.big
import com.davils.kiro.platform.audio.decode.internal.unsigned
import com.davils.kiro.platform.audio.tag.internal.PictureBlock
import com.davils.kiro.platform.audio.tag.internal.TagTexts
import com.davils.kiro.platform.audio.tag.internal.VorbisTexts

internal class FlacBlocks {
    private var found: FlacShape? = null
    private var count = 0
    private var taken = 0L
    val texts: TagTexts = TagTexts()

    val shape: FlacShape? get() = found

    suspend fun read(feed: ByteFeed) {
        var isLast = false
        while (!isLast) {
            val head = feed.take(HEAD)
            val size = head.big(index = 1, size = HEAD - 1).toInt()
            isLast = head.unsigned(0) and LAST != 0
            val kind = head.unsigned(0) and KIND
            val isWanted = kind in read && (kind != PICTURE || !texts.hasCover)
            admit(size = size.takeIf { isWanted } ?: 0, position = feed.position)
            if (isWanted) keep(kind = kind, bytes = feed.take(size), position = feed.position)
            if (!isWanted) feed.moveTo(feed.position + size)
        }
    }

    private fun admit(size: Int, position: Long) {
        count++
        taken += size
        if (count > Limits.CHUNKS || taken > Limits.BLOCKS) throw AudioException(AudioFailureReason.TooLarge, position)
    }

    fun add(kind: Int, bytes: ByteArray, position: Long) {
        admit(size = bytes.size, position = position)
        keep(kind = kind, bytes = bytes, position = position)
    }

    private fun keep(kind: Int, bytes: ByteArray, position: Long) {
        when (kind) {
            SHAPE -> found = FlacShape.of(bytes = bytes, position = position)
            TEXTS -> VorbisTexts.of(bytes = bytes, texts = texts)
            PICTURE -> PictureBlock.of(bytes)?.let(texts::addCover)
        }
    }

    companion object {
        const val HEAD: Int = 4
        const val LAST: Int = 0x80
        const val KIND: Int = 0x7F
        private const val SHAPE: Int = 0
        private const val TEXTS: Int = 4
        private const val PICTURE: Int = 6
        private val read: Set<Int> = setOf(SHAPE, TEXTS, PICTURE)
    }
}
