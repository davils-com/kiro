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

package com.davils.kiro.platform.audio.output.internal.windows

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.output.AudioLine
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.windows.WindowsSpeaker
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import kotlinx.coroutines.delay
import kotlin.concurrent.Volatile
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class WasapiLine(override val format: AudioFormat, private val device: String?) : AudioLine {
    private val endpoint: String? = device ?: WindowsSpeaker.usualEndpoint()

    private val speaker: WindowsSpeaker = WindowsSpeaker(
        endpoint = endpoint,
        rate = format.sampleRate,
        channels = format.channels,
        places = SpeakerPlaces.of(format.channels),
    )

    private var isRunning = true
    private var checked = TimeSource.Monotonic.markNow()

    @Volatile
    private var written = 0L

    override val played: Long get() = (written - speaker.waiting).coerceAtLeast(0L)

    init {
        builtOn(::close) { speaker.start() }
    }

    override suspend fun write(samples: FloatArray) {
        follow()
        val channels = format.channels
        val frames = samples.size / channels
        var done = 0
        while (done < frames) {
            val count = minOf(a = speaker.size - speaker.waiting, b = frames - done)
            if (count == 0) delay(WAIT)
            if (count > 0) speaker.put(samples = samples, start = done * channels, count = count * channels)
            done += count
            written += count
        }
    }

    private fun follow() {
        if (device != null || checked.elapsedNow() < INTERVAL) return
        checked = TimeSource.Monotonic.markNow()
        check(WindowsSpeaker.usualEndpoint() == endpoint) { "Windows plays through another device now" }
    }

    override fun pause() {
        if (isRunning) speaker.stop()
        isRunning = false
    }

    override fun resume() {
        if (!isRunning) speaker.start()
        isRunning = true
    }

    override fun flush() {
        if (isRunning) speaker.stop()
        speaker.reset()
        if (isRunning) speaker.start()
        written = 0L
    }

    override fun close() {
        speaker.close()
    }

    private companion object {
        val WAIT: Duration = 5.milliseconds
        val INTERVAL: Duration = 1.seconds
    }
}
