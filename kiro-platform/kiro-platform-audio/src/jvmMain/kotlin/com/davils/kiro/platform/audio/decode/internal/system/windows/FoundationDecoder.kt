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

package com.davils.kiro.platform.audio.decode.internal.system.windows

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.RawDecoder
import com.davils.kiro.platform.audio.decode.internal.formatOf
import com.davils.kiro.platform.audio.decode.internal.system.Approach
import com.davils.kiro.platform.audio.decode.internal.system.SystemSound
import com.davils.kiro.platform.audio.decode.internal.system.watched
import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.windows.MediaFoundationReader
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.lang.foreign.ValueLayout
import kotlin.math.round
import kotlin.time.Duration
import kotlin.time.DurationUnit

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class FoundationDecoder private constructor(
    sound: SystemSound,
    private val source: NativeBytes,
    private val reader: MediaFoundationReader,
) : RawDecoder {
    private var waiting: FloatArray? = null
    private var waitingTime = Duration.ZERO
    private var firstTime: Duration? = null
    private val end = reader.length()
    override val info: AudioInfo
    override val lead: Long

    init {
        val heard = reader.listen()
        val format = formatOf(rate = heard.rate.toLong(), channels = heard.channels, position = 0L)
        val cut = sound.cut.takeIf { sound.codec == AudioCodec.Aac }
        val length = cut?.length ?: sound.lengthOf(end)
        lead = cut?.leadOf(format) ?: 0L
        info = AudioInfo(
            container = sound.container,
            codec = sound.codec ?: AudioCodec.Other,
            format = format,
            frames = sound.framesOf(length = length, format = format).takeUnless { cut?.isOpen == true },
            length = length,
            tags = sound.tags,
        )
    }

    private suspend fun pull() {
        waiting = null
        while (waiting == null && !reader.isOver) {
            currentCoroutineContext().ensureActive()
            check(!source.isOverdue) { "Media Foundation gives no sound" }
            waiting = reader.take { sample ->
                waitingTime = sample.time
                sample.content { content -> content.toArray(ValueLayout.JAVA_FLOAT_UNALIGNED) }
            }
            if (reader.isChanged) throw AudioException(AudioFailureReason.Unsupported)
        }
        firstTime = firstTime ?: waitingTime
    }

    override suspend fun next(): FloatArray? = source.watched {
        if (waiting == null) pull()
        val samples = waiting
        waiting = null
        samples
    }

    override suspend fun seek(frame: Long): Long = source.watched {
        if (firstTime == null) pull()
        val first = firstTime ?: Duration.ZERO
        reader.seek(Approach.of(frame = frame, format = info.format, first = first, length = end))
        pull()
        val start = round((waitingTime - first).toDouble(DurationUnit.SECONDS) * info.format.sampleRate)
        start.toLong().takeIf { waiting != null } ?: frame
    }

    override fun close() {
        reader.close()
    }

    companion object {
        private val types: Map<AudioContainer, String> =
            mapOf(AudioContainer.Mp4 to "audio/mp4", AudioContainer.Ogg to "audio/ogg")

        fun open(sound: SystemSound, source: NativeBytes): RawDecoder? {
            val reader = readerOf(sound = sound, source = source) ?: return null
            return builtOn(reader::close) { FoundationDecoder(sound = sound, source = source, reader = reader) }
        }

        private fun readerOf(sound: SystemSound, source: NativeBytes): MediaFoundationReader? {
            if (!MediaFoundationReader.isReady) return null
            val opened = isolated { MediaFoundationReader(bytes = source, type = typeOf(sound), isFilm = false) }
            return opened.getOrNull()
        }

        private fun typeOf(sound: SystemSound): String? =
            types[sound.container] ?: "audio/aac".takeIf { sound.codec == AudioCodec.Aac }
    }
}
