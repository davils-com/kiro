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

package com.davils.kiro.platform.audio.tag.internal

import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.unsigned
import com.davils.kiro.platform.audio.tag.AudioTag
import com.davils.kiro.platform.audio.tag.AudioTags

internal object OldId3 {
    private const val SIZE: Int = 128
    private const val MARK: String = "TAG"
    private const val TITLE: Int = 3
    private const val ARTIST: Int = 33
    private const val ALBUM: Int = 63
    private const val DATE: Int = 93
    private const val COMMENT: Int = 97
    private const val TRACK_MARK: Int = 125
    private const val TRACK: Int = 126
    private const val LONG: Int = 30
    private const val SHORT: Int = 4
    private const val COMMENT_SIZE: Int = 28

    suspend fun of(feed: ByteFeed): AudioTags {
        val here = feed.position
        val size = feed.size?.takeIf { end -> end - here >= SIZE } ?: return AudioTags.None
        feed.moveTo(size - SIZE)
        val bytes = feed.take(SIZE)
        feed.moveTo(here)
        return read(bytes)
    }

    private fun read(bytes: ByteArray): AudioTags {
        if (bytes.latin(index = 0, size = MARK.length) != MARK) return AudioTags.None
        val texts = TagTexts()
        texts.add(tag = AudioTag.Title, text = text(bytes = bytes, index = TITLE, size = LONG))
        texts.add(tag = AudioTag.Artist, text = text(bytes = bytes, index = ARTIST, size = LONG))
        texts.add(tag = AudioTag.Album, text = text(bytes = bytes, index = ALBUM, size = LONG))
        texts.add(tag = AudioTag.Date, text = text(bytes = bytes, index = DATE, size = SHORT))
        texts.add(tag = AudioTag.Comment, text = text(bytes = bytes, index = COMMENT, size = COMMENT_SIZE))
        val track = bytes.unsigned(TRACK).takeIf { number -> number > 0 && bytes.unsigned(TRACK_MARK) == 0 }
        texts.add(tag = AudioTag.Track, text = track?.toString().orEmpty())
        return texts.build()
    }

    private fun text(bytes: ByteArray, index: Int, size: Int): String =
        bytes.latin(index = index, size = size).substringBefore('\u0000')
}
