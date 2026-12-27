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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.audio.decode.internal.system

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.ogg.OggStream
import com.davils.kiro.platform.audio.decode.internal.system.measure.AacShape
import com.davils.kiro.platform.audio.decode.internal.system.measure.AdtsFrames
import com.davils.kiro.platform.audio.decode.internal.system.measure.measureOf
import com.davils.kiro.platform.audio.source.MediaKind
import com.davils.kiro.platform.audio.source.MediaReader
import com.davils.kiro.platform.audio.tag.AudioTags
import com.davils.kiro.platform.audio.tag.internal.Mp4Blank
import com.davils.kiro.platform.audio.tag.internal.Mp4Cut
import com.davils.kiro.platform.audio.tag.internal.Mp4Facts
import com.davils.kiro.platform.audio.tag.internal.Mp4Fragments
import com.davils.kiro.platform.audio.tag.internal.Mp4Tags
import com.davils.kiro.platform.audio.tag.internal.VorbisTexts
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.io.bytestring.ByteString
import kotlin.math.round
import kotlin.time.Duration
import kotlin.time.DurationUnit

internal class SystemSound private constructor(
    val reader: MediaReader,
    val size: Long,
    val kind: MediaKind,
    val container: AudioContainer,
    val codec: AudioCodec?,
    val tags: AudioTags,
    val cut: Mp4Cut?,
    val isCentered: Boolean,
    private val blank: Mp4Blank?,
    private val fragments: Mp4Fragments?,
) {
    fun lengthOf(told: Duration?): Duration? {
        val own = told?.takeIf { time -> fragments == null && time.isPositive() }
        return own ?: fragments?.length
    }

    fun framesOf(length: Duration?, format: AudioFormat): Long? {
        val isExact = container != AudioContainer.Other && fragments == null
        val seconds = length?.toDouble(DurationUnit.SECONDS) ?: 0.0
        val frames = round(seconds * format.sampleRate).toLong()
        return frames.takeIf { count -> isExact && count > 0L }
    }

    suspend fun read(at: Long, into: ByteArray, offset: Int, length: Int): Int {
        val count = reader.read(at = at, into = into, offset = offset, length = length)
        blank?.clear(bytes = into, offset = offset, count = count, at = at)
        return count
    }

    suspend fun wholeBytes(): ByteArray {
        if (size > Limits.WINDOW) throw AudioException(AudioFailureReason.TooLarge)
        val bytes = ByteFeed(reader).take(size.toInt())
        blank?.clear(bytes = bytes, offset = 0, count = bytes.size, at = 0L)
        val unpacked = measureOf(bytes = bytes, codec = codec).bytes
        if (unpacked > Limits.UNPACKED) throw AudioException(AudioFailureReason.TooLarge)
        return bytes
    }

    companion object {
        private const val NAME: Int = 4
        private const val OPUS: String = "OpusHead"
        private const val OPUS_TEXTS: String = "OpusTags"

        suspend fun of(reader: MediaReader): SystemSound? {
            val feed = ByteFeed(reader)
            val _ = feed.fill(MediaKind.HEAD)
            val count = minOf(a = feed.available, b = MediaKind.HEAD)
            val head = ByteString(feed.array, startIndex = feed.offset, endIndex = feed.offset + count)
            val size = reader.size
            val kind = MediaKind.of(head)
            if (size == null || kind == null) return null
            return opened(feed = feed, reader = reader, size = size, kind = kind)
        }

        private suspend fun opened(feed: ByteFeed, reader: MediaReader, size: Long, kind: MediaKind): SystemSound {
            if (kind == MediaKind.Ogg) return ogg(feed = feed, reader = reader, size = size)
            return other(feed = feed, reader = reader, size = size, kind = kind)
        }

        private suspend fun other(feed: ByteFeed, reader: MediaReader, size: Long, kind: MediaKind): SystemSound {
            val isMp4 = feed.array.latin(index = feed.offset + NAME, size = NAME) == "ftyp"
            val end = feed.offset + feed.available
            val layout = AdtsFrames.layoutOf(feed.array.copyOfRange(fromIndex = feed.offset, toIndex = end))
            val facts = Mp4Tags.takeIf { isMp4 }?.of(feed) ?: Mp4Facts.None
            return SystemSound(
                reader = reader,
                size = size,
                kind = kind,
                container = AudioContainer.Mp4.takeIf { isMp4 } ?: AudioContainer.Other,
                codec = facts.codec ?: AudioCodec.Aac.takeIf { kind == MediaKind.Adts },
                tags = facts.tags,
                cut = facts.cut,
                isCentered = (layout ?: facts.layout) == AacShape.WITH_CENTER,
                blank = facts.blank,
                fragments = facts.fragments,
            )
        }

        private suspend fun ogg(feed: ByteFeed, reader: MediaReader, size: Long): SystemSound {
            val [stream, head] = OggStream.open(feed)
            val isOpus = startsWith(bytes = head, name = OPUS)
            val second = stream.next()?.bytes ?: ByteArray(0)
            val isTexts = isOpus && startsWith(bytes = second, name = OPUS_TEXTS)
            val tags = VorbisTexts.takeIf { isTexts }?.of(bytes = second, start = OPUS_TEXTS.length)
            val codec = AudioCodec.Opus.takeIf { isOpus }
            return SystemSound(
                reader = reader,
                size = size,
                kind = MediaKind.Ogg,
                container = AudioContainer.Ogg,
                codec = codec,
                tags = tags ?: AudioTags.None,
                cut = null,
                isCentered = false,
                blank = null,
                fragments = null,
            )
        }

        private fun startsWith(bytes: ByteArray, name: String): Boolean =
            bytes.size >= name.length && bytes.latin(index = 0, size = name.length) == name
    }
}
