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

import androidx.compose.runtime.mutableStateOf
import com.davils.kiro.platform.audio.analyze.ChannelOutline
import com.davils.kiro.platform.audio.analyze.SoundLevel
import com.davils.kiro.platform.audio.analyze.SoundOutline
import com.davils.kiro.ui.audio.signal.ChannelLevel
import com.davils.kiro.ui.audio.signal.Decibels
import com.davils.kiro.ui.audio.signal.Samples
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds

class AudioSignalsTest : FunSpec({
    test("levels become decibels, and silence is endlessly quiet") {
        val levels = listOf(SoundLevel(peak = 1f, mean = 0.1f), SoundLevel(peak = 0f, mean = 0f)).toAudioLevels()
        val silence = Decibels(Float.NEGATIVE_INFINITY)
        val loud = ChannelLevel(peak = Decibels(0f), rms = Decibels(-20f), isClipping = true)
        val quiet = ChannelLevel(peak = silence, rms = silence)
        levels.channels shouldBe listOf(loud, quiet)
    }

    test("the largest sample of 16 bits counts as clipping, on both sides of zero") {
        val top = Short.MAX_VALUE / 32_768f
        val levels = listOf(top, 1f, 0.99f).map { peak -> SoundLevel(peak = peak, mean = 0f) }
        val shown = levels.toAudioLevels()
        shown.channels.map { channel -> channel.isClipping } shouldBe listOf(true, true, false)
    }

    test("a clip indicator stays lit until it is reset") {
        val hold = ClipHold()
        val quiet = SoundLevel(peak = 0f, mean = 0f)
        val clipped = listOf(quiet, SoundLevel(peak = 1f, mean = 1f)).toAudioLevels()
        val signal = mutableStateOf(hold.take(clipped))
        val held = HeldAudioLevels(measured = signal, hold = hold)
        signal.value = hold.take(listOf(quiet, quiet).toAudioLevels())
        held.value.channels.map { channel -> channel.isClipping } shouldBe listOf(false, true)
        val last = held.value.channels.last()
        val quietest = signal.value.channels.last()
        last.peak shouldBe quietest.peak
        held.resetClip()
        held.value shouldBe signal.value
    }

    test("an outline becomes the peaks of a waveform") {
        val mean = 0.5f
        val channel = ChannelOutline(lowest = listOf(-1f), highest = listOf(1f), mean = listOf(mean))
        val peaks = SoundOutline(channels = listOf(channel), length = 2.seconds).toWaveformPeaks()
        val left = peaks.channels.single()
        peaks.duration shouldBe 2.seconds
        left.minimums shouldBe Samples(floatArrayOf(-1f))
        left.maximums shouldBe Samples(floatArrayOf(1f))
        left.rms shouldBe Samples(floatArrayOf(mean))
    }
})
