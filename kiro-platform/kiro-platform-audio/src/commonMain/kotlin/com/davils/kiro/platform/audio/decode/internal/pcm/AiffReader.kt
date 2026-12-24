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

package com.davils.kiro.platform.audio.decode.internal.pcm

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.big
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.tag.AudioTag
import com.davils.kiro.platform.audio.tag.AudioTags
import com.davils.kiro.platform.audio.tag.internal.Id3Reader

internal class AiffReader(private val feed: ByteFeed) {
    private var shape: AiffShape? = null
    private var data: Section? = null
    private var tags: AudioTags = AudioTags.None
    private val texts = mutableMapOf<AudioTag, String>()

    suspend fun open(): PcmDecoder {
        feed.skip(HEAD)
        var count = 0
        while (count < Limits.CHUNKS && feed.fill(CHUNK_HEAD)) {
            val head = feed.take(CHUNK_HEAD)
            val size = head.big(index = NAME, size = NAME)
            val chunk = Section(name = head.latin(index = 0, size = NAME), start = feed.position, size = size)
            read(chunk)
            if (shape != null && data != null && feed.size == null) break
            feed.moveTo(chunk.end + chunk.size % 2)
            count++
        }
        return decoder()
    }

    private suspend fun read(chunk: Section) {
        when (chunk.name) {
            "COMM" -> shape = AiffShape.of(bytes = small(chunk), position = chunk.start)
            "SSND" -> data = data ?: samples(chunk)
            "ID3 " -> tags = Id3Reader.of(small(chunk)) ?: tags
            "NAME" -> texts[AudioTag.Title] = text(chunk)
            "AUTH" -> texts[AudioTag.Artist] = text(chunk)
            "ANNO" -> texts[AudioTag.Comment] = text(chunk)
        }
    }

    private suspend fun samples(chunk: Section): Section {
        val before = feed.take(CHUNK_HEAD).big(index = 0, size = NAME) + CHUNK_HEAD
        return Section(name = chunk.name, start = chunk.start + before, size = (chunk.size - before).coerceAtLeast(0L))
    }

    private suspend fun text(chunk: Section): String {
        val bytes = small(chunk)
        val text = bytes.latin(index = 0, size = bytes.size.coerceAtMost(Limits.TEXT))
        return text.trim { char -> char <= ' ' }
    }

    private suspend fun small(chunk: Section): ByteArray {
        if (chunk.size > Limits.TAG) throw AudioException(AudioFailureReason.TooLarge, chunk.start)
        return feed.take(chunk.size.toInt())
    }

    private fun decoder(): PcmDecoder {
        val shape = shape ?: throw AudioException(AudioFailureReason.Damaged, feed.position)
        val data = data ?: throw AudioException(AudioFailureReason.Damaged, feed.position)
        val frameSize = shape.coding.size * shape.format.channels
        val end = minOf(a = feed.size ?: data.end, b = data.end)
        val frames = minOf(a = shape.frames, b = (end - data.start).coerceAtLeast(0L) / frameSize)
        val info = AudioInfo(
            container = AudioContainer.Aiff,
            codec = AudioCodec.Pcm,
            format = shape.format,
            frames = frames,
            bitDepth = shape.coding.bits,
            tags = tags.copy(texts = texts + tags.texts),
        )
        val section = Section(name = data.name, start = data.start, size = frames * frameSize)
        return PcmDecoder(info = info, feed = feed, coding = shape.coding, isBig = shape.isBig, section = section)
    }

    private companion object {
        const val HEAD: Int = 12
        const val CHUNK_HEAD: Int = 8
        const val NAME: Int = 4
    }
}
