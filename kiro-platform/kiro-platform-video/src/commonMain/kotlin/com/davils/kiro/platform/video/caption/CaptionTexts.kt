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

package com.davils.kiro.platform.video.caption

import com.davils.kiro.platform.audio.source.MediaReader
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.caption.internal.CaptionBlocks
import com.davils.kiro.platform.video.decode.internal.VideoException
import com.davils.kiro.platform.video.decode.internal.guarded
import com.davils.kiro.platform.video.decode.internal.orThrow
import com.davils.kiro.platform.video.decode.internal.readable
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.yield

private const val PIECE: Int = 64 * 1024

/**
 * Reads captions in WebVTT or SubRip, which it tells apart by their first line. A caption that breaks the rules is left
 * out, as a browser does, and the text of one ends after 2000 letters.
 *
 * @param text the whole text, at most 8 million characters and 100000 captions.
 * @return the captions, or why the text has none.
 * @since 1.0.0
 */
public fun captionsOf(text: String): Outcome<Captions, VideoFailure> = CaptionBlocks.read(text)

/**
 * Reads a file of captions in WebVTT or SubRip. The file is written in UTF-8.
 *
 * @param source where the bytes come from.
 * @return the captions, or why the file has none.
 * @since 1.0.0
 */
public suspend fun captionsOf(source: MediaSource): Outcome<Captions, VideoFailure> = guarded {
    val bytes = readable(source::open).use { reader -> bytesOf(reader) }
    yield()
    CaptionBlocks.readSharing(bytes.decodeToString(throwOnInvalidSequence = true)).orThrow()
}

private suspend fun bytesOf(reader: MediaReader): ByteArray {
    val size = reader.size
    if (size != null && size > Limits.TEXT) throw VideoException(VideoFailureReason.TooLarge)
    var bytes = ByteArray(size?.toInt() ?: PIECE)
    var count = 0
    var read = 1
    while (read > 0 && count.toLong() != size) {
        if (count == bytes.size) bytes = enlarged(bytes)
        read = readable {
            reader.read(at = count.toLong(), into = bytes, offset = count, length = bytes.size - count)
        }
        count += maxOf(a = read, b = 0)
    }
    if (size != null && count < size) throw VideoException(VideoFailureReason.Unreadable)
    return bytes.copyOf(count)
}

private fun enlarged(bytes: ByteArray): ByteArray {
    if (bytes.size > Limits.TEXT) throw VideoException(VideoFailureReason.TooLarge)
    return bytes.copyOf(minOf(a = bytes.size * 2, b = Limits.TEXT + 1))
}
