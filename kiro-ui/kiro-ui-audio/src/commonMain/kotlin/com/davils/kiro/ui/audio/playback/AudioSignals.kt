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

package com.davils.kiro.ui.audio.playback

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.analyze.AudioAnalyzer
import com.davils.kiro.platform.audio.analyze.SoundLevel
import com.davils.kiro.platform.audio.analyze.SoundOutline
import com.davils.kiro.ui.audio.signal.AudioLevels
import com.davils.kiro.ui.audio.signal.AudioScope
import com.davils.kiro.ui.audio.signal.AudioSpectrum
import com.davils.kiro.ui.audio.signal.ChannelLevel
import com.davils.kiro.ui.audio.signal.Decibels
import com.davils.kiro.ui.audio.signal.FrequencyRange
import com.davils.kiro.ui.audio.signal.Samples
import com.davils.kiro.ui.audio.signal.WaveformChannel
import com.davils.kiro.ui.audio.signal.WaveformPeaks
import kotlin.math.log10

private const val WINDOW: Int = 2_048
private const val LOWEST: Float = 20f
private const val HIGHEST: Float = 20_000f
private const val AMPLITUDE: Float = 20f

/**
 * Remembers how loud the channels of a playback are, for a level meter.
 *
 * @param playback what is heard.
 * @return the levels, which change with every frame while it plays.
 * @since 1.0.0
 */
@Composable
public fun rememberAudioLevels(playback: AudioPlayback): State<AudioLevels> {
    val analyzer = remember { AudioAnalyzer(WINDOW) }
    return rememberHeard(playback = playback, silence = AudioLevels(emptyList())) { block ->
        analyzer.levels(block).toAudioLevels()
    }
}

/**
 * Remembers which tones a playback holds, for a spectrum.
 *
 * @param playback what is heard.
 * @param bands how many bands to look at, spaced as an ear hears.
 * @return the spectrum, which changes with every frame while it plays.
 * @throws IllegalArgumentException if [bands] is not positive.
 * @since 1.0.0
 */
@Composable
public fun rememberAudioSpectrum(playback: AudioPlayback, bands: Int): State<AudioSpectrum> {
    require(bands > 0) { "A spectrum needs a band, not $bands" }
    val analyzer = remember { AudioAnalyzer(WINDOW) }
    val range = remember { FrequencyRange(lowest = LOWEST, highest = HIGHEST) }
    val silence = remember(bands) {
        AudioSpectrum(magnitudes = Samples(FloatArray(bands) { AudioAnalyzer.SILENCE }), range = range)
    }
    return rememberHeard(playback = playback, silence = silence) { block ->
        val magnitudes = analyzer.spectrum(block = block, bands = bands, lowest = LOWEST, highest = HIGHEST)
        AudioSpectrum(magnitudes = Samples(magnitudes), range = range)
    }
}

/**
 * Remembers the latest samples of a playback, for an oscilloscope or a goniometer.
 *
 * @param playback what is heard.
 * @return the samples, which change with every frame while it plays.
 * @since 1.0.0
 */
@Composable
public fun rememberAudioScope(playback: AudioPlayback): State<AudioScope> {
    val analyzer = remember { AudioAnalyzer(WINDOW) }
    val silence = AudioScope(left = Samples.Empty, right = Samples.Empty)
    return rememberHeard(playback = playback, silence = silence) { block ->
        val last = minOf(a = 1, b = block.format.channels - 1)
        AudioScope(
            left = Samples(FloatArray(block.frames) { frame -> block[frame, 0] }),
            right = Samples(FloatArray(block.frames) { frame -> block[frame, last] }),
            correlation = analyzer.correlation(block),
        )
    }
}

@Composable
private fun <T> rememberHeard(playback: AudioPlayback, silence: T, read: (AudioBlock) -> T): State<T> {
    val signal = remember(playback) { mutableStateOf(silence) }
    val isPlaying = playback.state.isPlaying
    LaunchedEffect(playback, isPlaying) {
        while (isPlaying) {
            withInfiniteAnimationFrameNanos { }
            playback.player.heard(WINDOW)?.let { block -> signal.value = read(block) }
        }
        signal.value = silence
    }
    return signal
}

/**
 * Turns the levels of an analyzer into what a level meter shows.
 *
 * @return the levels in decibels.
 * @since 1.0.0
 */
public fun List<SoundLevel>.toAudioLevels(): AudioLevels = AudioLevels(
    map { level ->
        ChannelLevel(
            peak = decibelsOf(level.peak),
            rms = decibelsOf(level.mean),
            isClipping = level.peak >= 1f,
        )
    },
)

private fun decibelsOf(amplitude: Float): Decibels = Decibels(AMPLITUDE * log10(amplitude))

/**
 * Turns the outline of a sound into what a waveform shows.
 *
 * @return the peaks of every channel.
 * @since 1.0.0
 */
public fun SoundOutline.toWaveformPeaks(): WaveformPeaks = WaveformPeaks(
    channels = channels.map { channel ->
        WaveformChannel(
            minimums = Samples(channel.lowest.toFloatArray()),
            maximums = Samples(channel.highest.toFloatArray()),
            rms = Samples(channel.mean.toFloatArray()),
        )
    },
    duration = length,
)
