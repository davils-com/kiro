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
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.internal.RawDecoder
import com.davils.kiro.platform.audio.decode.internal.formatOf
import com.davils.kiro.platform.audio.decode.internal.system.SystemSound
import com.davils.kiro.platform.audio.decode.internal.system.watched
import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.windows.MediaFoundation
import com.davils.kiro.platform.foreign.windows.MediaFoundationReader
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.lang.foreign.ValueLayout
import kotlin.math.round
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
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
    override val info: AudioInfo

    init {
        reader.choose(mapOf(MAJOR to SOUND, MINOR to FLOATS))
        val format = reader.current { type ->
            formatOf(
                rate = MediaFoundation.number(owner = type, key = RATE).toLong(),
                channels = MediaFoundation.number(owner = type, key = CHANNELS),
                position = 0L,
            )
        }
        val length = reader.length()
        info = AudioInfo(
            container = sound.container,
            codec = sound.codec ?: AudioCodec.Other,
            format = format,
            frames = sound.framesOf(length = length, format = format),
            length = length,
            tags = sound.tags,
        )
    }

    private suspend fun pull() {
        waiting = null
        while (waiting == null && !reader.isOver) {
            currentCoroutineContext().ensureActive()
            check(!source.isOverdue) { "Media Foundation gives no sound" }
            waiting = reader.take { sample, time ->
                waitingTime = time
                MediaFoundationReader.content(sample) { content -> content.toArray(ValueLayout.JAVA_FLOAT_UNALIGNED) }
            }
        }
    }

    override suspend fun next(): FloatArray? = source.watched {
        if (waiting == null) pull()
        val samples = waiting
        waiting = null
        samples
    }

    override suspend fun seek(frame: Long): Long = source.watched {
        val time = (frame.toDouble() / info.format.sampleRate).seconds - EARLIER
        reader.seek(time.coerceAtLeast(Duration.ZERO))
        pull()
        val start = round(waitingTime.toDouble(DurationUnit.SECONDS) * info.format.sampleRate)
        start.toLong().takeIf { waiting != null } ?: frame
    }

    override fun close() {
        reader.close()
    }

    companion object {
        private const val AUDIO: Int = -3
        private const val MAJOR: String = "48EBA18E-F8C9-4687-BF11-0A74C9F96A8F"
        private const val MINOR: String = "F7E34C9A-42E8-4714-B74B-CB29D72C35E5"
        private const val SOUND: String = "73647561-0000-0010-8000-00AA00389B71"
        private const val FLOATS: String = "00000003-0000-0010-8000-00AA00389B71"
        private const val CHANNELS: String = "37E48BF5-645E-4C5B-89DE-ADA9E29B696A"
        private const val RATE: String = "5FAEEAE7-0290-4C31-9E8A-C534F68D9DBA"

        private val EARLIER: Duration = 100.milliseconds

        private val types: Map<AudioContainer, String> =
            mapOf(AudioContainer.Mp4 to "audio/mp4", AudioContainer.Ogg to "audio/ogg")

        fun open(sound: SystemSound, source: NativeBytes): RawDecoder? {
            val reader = readerOf(sound = sound, source = source) ?: return null
            return builtOn(reader::close) { FoundationDecoder(sound = sound, source = source, reader = reader) }
        }

        private fun readerOf(sound: SystemSound, source: NativeBytes): MediaFoundationReader? {
            if (!MediaFoundation.isReady) return null
            val opened = isolated { MediaFoundationReader(stream = AUDIO, bytes = source, type = typeOf(sound)) }
            return opened.getOrNull()
        }

        private fun typeOf(sound: SystemSound): String? =
            types[sound.container] ?: "audio/aac".takeIf { sound.codec == AudioCodec.Aac }
    }
}
