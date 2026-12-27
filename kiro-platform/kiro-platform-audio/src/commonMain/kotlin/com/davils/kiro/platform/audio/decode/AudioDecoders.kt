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

package com.davils.kiro.platform.audio.decode

import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.ExactDecoder
import com.davils.kiro.platform.audio.decode.internal.OwnCodecs
import com.davils.kiro.platform.audio.decode.internal.guarded
import com.davils.kiro.platform.audio.decode.internal.orThrow
import com.davils.kiro.platform.audio.decode.internal.readable
import com.davils.kiro.platform.audio.decode.internal.system.SystemSound
import com.davils.kiro.platform.audio.decode.internal.system.systemDecoderOf
import com.davils.kiro.platform.audio.source.MediaReader
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import kotlinx.io.bytestring.ByteString

/**
 * Opens sounds. It knows a file by its content, never by its name.
 *
 * The factories of the application come first. Then Kiro reads WAV, AIFF, FLAC, MP3 and Ogg Vorbis with decoders of its
 * own, written in Kotlin, which a damaged or hostile file cannot make write past a buffer. For the other kinds of files
 * it knows, such as those with AAC, ALAC or Opus, it asks the operating system or the browser; Windows opens no Ogg
 * file, so Opus is unsupported there. Their decoders are native code Kiro cannot check, so an application that opens
 * files of strangers may leave them out. A file of no known kind never reaches them.
 *
 * @property factories the formats the application adds, asked in their order.
 * @property isAskingSystem whether the operating system reads what Kiro cannot.
 * @since 1.0.0
 */
public class AudioDecoders(
    public val factories: List<AudioDecoderFactory> = emptyList(),
    public val isAskingSystem: Boolean = true,
) {
    /**
     * Opens a sound.
     *
     * @param source where the bytes come from.
     * @return the decoder, which the caller closes, or why the sound cannot be read.
     * @since 1.0.0
     */
    public suspend fun open(source: MediaSource): Outcome<AudioDecoder, AudioFailure> = guarded {
        val reader = readable(position = 0L) { source.open() }
        var isKept = false
        try {
            val decoder = added(source = source, reader = reader) ?: own(reader).also { own -> isKept = own != null }
            decoder ?: throw AudioException(AudioFailureReason.UnknownFormat)
        } finally {
            if (!isKept) isolated { reader.close() }
        }
    }

    private suspend fun added(source: MediaSource, reader: MediaReader): AudioDecoder? {
        if (factories.isEmpty()) return null
        val feed = ByteFeed(reader)
        val _ = feed.fill(HEAD)
        val head = ByteString(feed.take(minOf(a = HEAD, b = feed.available)))
        return factories.firstNotNullOfOrNull { factory -> factory.open(source = source, head = head) }
    }

    private suspend fun own(reader: MediaReader): AudioDecoder? {
        val own = guarded { OwnCodecs.open(ByteFeed(reader)) }
        val reason = own.failureOrNull()?.reason ?: AudioFailureReason.Unsupported.takeIf { own.getOrNull() == null }
        val isForeign = isAskingSystem && reason == AudioFailureReason.Unsupported
        val foreign = SystemSound.takeIf { isForeign }?.of(reader)
        val found = foreign?.let { sound -> systemDecoderOf(sound) }
        return (found ?: own.orThrow())?.let { raw -> ExactDecoder(raw = raw, reader = reader) }
    }

    private companion object {
        const val HEAD: Int = 64
    }
}
