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

package com.davils.kiro.platform.audio.play.internal

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.play.Loudness
import com.davils.kiro.platform.audio.play.SoundSettings
import com.davils.kiro.platform.audio.signal.internal.EqualizerFilter
import com.davils.kiro.platform.audio.signal.internal.Fader
import com.davils.kiro.platform.audio.signal.internal.FormatChange
import com.davils.kiro.platform.audio.signal.internal.Limiter
import com.davils.kiro.platform.audio.signal.internal.Tempo
import kotlin.math.pow

internal class SoundChain(private val format: AudioFormat) {
    private val tempo = Tempo(channels = format.channels, sampleRate = format.sampleRate)
    private val equalizer = EqualizerFilter(channels = format.channels, sampleRate = format.sampleRate)
    private val limiter = Limiter(channels = format.channels, sampleRate = format.sampleRate)
    private val fader = Fader(channels = format.channels, sampleRate = format.sampleRate)
    private var change: FormatChange? = null

    val pending: Int get() = tempo.pending

    fun start(info: AudioInfo) {
        change = FormatChange(from = info.format, to = format)
    }

    fun process(samples: FloatArray, info: AudioInfo, settings: SoundSettings): FloatArray =
        colored(samples = change?.process(samples) ?: samples, info = info, settings = settings)

    fun endOfTrack(info: AudioInfo, settings: SoundSettings): FloatArray =
        colored(samples = change?.finish() ?: FloatArray(0), info = info, settings = settings)

    fun endOfQueue(settings: SoundSettings): FloatArray = finished(samples = tempo.finish(), settings = settings)

    fun reset() {
        change = null
        tempo.reset()
        equalizer.reset()
        limiter.reset()
    }

    private fun colored(samples: FloatArray, info: AudioInfo, settings: SoundSettings): FloatArray {
        val gain = gainOf(info = info, loudness = settings.loudness)
        val loud = samples.takeIf { gain == 1f } ?: FloatArray(samples.size) { index -> samples[index] * gain }
        return finished(samples = tempo.process(samples = loud, speed = settings.speed), settings = settings)
    }

    private fun finished(samples: FloatArray, settings: SoundSettings): FloatArray {
        val sound = samples.copyOf()
        equalizer.shape(settings.equalizer)
        equalizer.process(sound)
        limiter.process(sound)
        fader.process(samples = sound, target = 0f.takeIf { settings.isMuted } ?: curved(settings.volume))
        return sound
    }

    private fun curved(volume: Float): Float = volume * volume

    private fun gainOf(info: AudioInfo, loudness: Loudness): Float {
        val gain = info.tags.gain
        val isAlbum = loudness == Loudness.Album && gain.album != null
        val decibels = (gain.album.takeIf { isAlbum } ?: gain.track).takeIf { loudness != Loudness.Original }
        val peak = gain.albumPeak.takeIf { isAlbum } ?: gain.trackPeak ?: 0f
        val change = decibels?.coerceIn(minimumValue = -MOST_GAIN, maximumValue = MOST_GAIN) ?: 0f
        val wanted = 10f.pow(change / DECIBELS)
        return wanted.takeIf { factor -> decibels == null || factor * peak <= 1f } ?: (1 / peak)
    }

    private companion object {
        const val DECIBELS: Float = 20f
        const val MOST_GAIN: Float = 24f
    }
}
