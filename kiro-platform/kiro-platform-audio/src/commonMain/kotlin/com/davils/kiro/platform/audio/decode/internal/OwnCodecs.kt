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

package com.davils.kiro.platform.audio.decode.internal

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.flac.FlacDecoder
import com.davils.kiro.platform.audio.decode.internal.mpeg.MpegDecoder
import com.davils.kiro.platform.audio.decode.internal.mpeg.MpegHead
import com.davils.kiro.platform.audio.decode.internal.ogg.OggChain
import com.davils.kiro.platform.audio.decode.internal.ogg.OggFlacDecoder
import com.davils.kiro.platform.audio.decode.internal.ogg.OggPage
import com.davils.kiro.platform.audio.decode.internal.ogg.OggStream
import com.davils.kiro.platform.audio.decode.internal.pcm.AiffReader
import com.davils.kiro.platform.audio.decode.internal.pcm.WaveReader
import com.davils.kiro.platform.audio.decode.internal.vorbis.Allowance
import com.davils.kiro.platform.audio.decode.internal.vorbis.VorbisDecoder
import com.davils.kiro.platform.audio.decode.internal.vorbis.VorbisSetup
import com.davils.kiro.platform.audio.tag.AudioTags
import com.davils.kiro.platform.audio.tag.internal.Id3Reader
import com.davils.kiro.platform.audio.tag.internal.OldId3

internal object OwnCodecs {
    private enum class Family(val names: Set<String>, private val kinds: Set<String> = emptySet()) {
        Wave(names = setOf("RIFF", "RF64", "BW64"), kinds = setOf("WAVE")),
        Aiff(names = setOf("FORM"), kinds = setOf("AIFF", "AIFC")),
        Flac(names = setOf("fLaC")),
        Ogg(names = setOf(OggPage.MARK)),
        ;

        fun isKind(kind: String): Boolean = kinds.isEmpty() || kind in kinds
    }

    private const val NAME: Int = 4
    private const val KIND: Int = 8
    private const val HEAD: Int = 12
    private const val OGG_FLAC: String = "\u007FFLAC"

    suspend fun open(feed: ByteFeed): RawDecoder? {
        val tags = tagsOf(feed)
        val _ = feed.fill(HEAD)
        val name = nameAt(feed = feed, index = 0)
        val kind = nameAt(feed = feed, index = KIND)
        val family = Family.entries.firstOrNull { family -> name in family.names && family.isKind(kind) }
        return when (family) {
            Family.Wave -> WaveReader(feed).open()
            Family.Aiff -> AiffReader(feed).open()
            Family.Flac -> FlacDecoder.open(feed)
            Family.Ogg -> ogg(feed)
            null -> mpeg(feed = feed, tags = tags)
        }
    }

    private suspend fun ogg(feed: ByteFeed): RawDecoder {
        val [stream, head] = OggStream.open(feed)
        val first = linkOf(feed = feed, stream = stream, head = head, chain = Allowance())
        return OggChain(feed = feed, first = first) { next, start, chain ->
            linkOf(feed = feed, stream = next, head = start, chain = chain)
        }
    }

    private suspend fun linkOf(feed: ByteFeed, stream: OggStream, head: ByteArray, chain: Allowance): RawDecoder {
        val isVorbis = VorbisSetup.isHead(packet = head, kind = VorbisSetup.IDENTITY)
        if (isVorbis) return VorbisDecoder.open(feed = feed, stream = stream, head = head, chain = chain)
        if (!isOggFlac(head)) throw AudioException(AudioFailureReason.Unsupported)
        return OggFlacDecoder.open(feed = feed, stream = stream, head = head)
    }

    private suspend fun mpeg(feed: ByteFeed, tags: AudioTags?): RawDecoder? {
        val isMpeg = tags != null || isMpeg(feed)
        if (!isMpeg) return null
        return MpegDecoder.open(feed = feed, tags = tags ?: OldId3.of(feed))
    }

    private fun isOggFlac(head: ByteArray): Boolean =
        head.size >= OGG_FLAC.length && head.latin(index = 0, size = OGG_FLAC.length) == OGG_FLAC

    private suspend fun tagsOf(feed: ByteFeed): AudioTags? {
        var tags: AudioTags? = null
        var size = sizeOf(feed)
        while (size != null) {
            if (size > Limits.TAG) throw AudioException(AudioFailureReason.TooLarge, feed.position)
            val found = Id3Reader.of(feed.take(size))
            tags = tags ?: found ?: AudioTags.None
            size = sizeOf(feed)
        }
        return tags
    }

    private suspend fun sizeOf(feed: ByteFeed): Int? {
        if (!feed.fill(Id3Reader.HEAD)) return null
        val end = feed.offset + Id3Reader.HEAD
        return Id3Reader.sizeOf(feed.array.copyOfRange(fromIndex = feed.offset, toIndex = end))
    }

    private suspend fun isMpeg(feed: ByteFeed): Boolean =
        feed.fill(MpegHead.SIZE) && MpegHead.of(bytes = feed.array, start = feed.offset) != null

    private fun nameAt(feed: ByteFeed, index: Int): String {
        val isInside = index + NAME <= feed.available
        if (!isInside) return ""
        return feed.array.latin(index = feed.offset + index, size = NAME)
    }
}
