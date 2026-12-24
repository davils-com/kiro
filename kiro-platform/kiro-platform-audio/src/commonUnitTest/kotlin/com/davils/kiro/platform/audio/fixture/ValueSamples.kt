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

package com.davils.kiro.platform.audio.fixture

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.analyze.ChannelOutline
import com.davils.kiro.platform.audio.analyze.SoundLevel
import com.davils.kiro.platform.audio.analyze.SoundOutline
import com.davils.kiro.platform.audio.convert.AudioConversion
import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.audio.play.Equalizer
import com.davils.kiro.platform.audio.play.EqualizerBand
import com.davils.kiro.platform.audio.play.PlayerItem
import com.davils.kiro.platform.audio.play.PlayerState
import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.audio.play.SoundSettings
import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.NowPlaying
import com.davils.kiro.platform.audio.session.SessionApp
import com.davils.kiro.platform.audio.session.SessionState
import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kiro.platform.audio.tag.AudioCover
import com.davils.kiro.platform.audio.tag.AudioTag
import com.davils.kiro.platform.audio.tag.AudioTags
import com.davils.kiro.platform.audio.tag.ReplayGain
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration.Companion.seconds

internal object ValueSamples {
    val all: List<ValueSample> get() = listOf(shapes(), outlines(), playing(), tags(), sessions()).flatten()

    private fun shapes(): List<ValueSample> {
        val format = Waves.format
        val info = AudioInfo(container = AudioContainer.Wav, codec = AudioCodec.Pcm, format = format)
        val failure = AudioFailure(reason = AudioFailureReason.Damaged, position = 3L)
        val other = AudioFailure(AudioFailureReason.Damaged)
        val device = AudioDevice(id = "a", name = "A")
        val conversion = AudioConversion()
        return listOf(
            ValueSample("AudioFormat", listOf(format, format.copy(), format.copy(channels = 1))),
            ValueSample("AudioInfo", listOf(info, info.copy(), info.copy(bitDepth = 16))),
            ValueSample("AudioFailure", listOf(failure, AudioFailure(reason = other.reason, position = 3L), other)),
            ValueSample("AudioDevice", listOf(device, device.copy(), device.copy(isDefault = true))),
            ValueSample("AudioConversion", listOf(conversion, conversion.copy(), conversion.copy(limit = 1L))),
        )
    }

    private fun outlines(): List<ValueSample> {
        val level = SoundLevel(peak = 1f, mean = 0.5f)
        val channel = ChannelOutline(lowest = listOf(-1f), highest = listOf(1f), mean = listOf(0.5f))
        val outline = SoundOutline(channels = listOf(channel), length = 1.seconds)
        return listOf(
            ValueSample("SoundLevel", listOf(level, level.copy(), level.copy(peak = 0f))),
            ValueSample("ChannelOutline", listOf(channel, channel.copy(), channel.copy(mean = listOf(0f)))),
            ValueSample("SoundOutline", listOf(outline, outline.copy(), outline.copy(length = 2.seconds))),
        )
    }

    private fun playing(): List<ValueSample> {
        val band = EqualizerBand(frequency = 100f, gain = 3f)
        val equalizer = Equalizer(bands = listOf(band))
        val settings = SoundSettings()
        val state = PlayerState()
        val source = mediaSourceOf(ByteString())
        return listOf(
            ValueSample("EqualizerBand", listOf(band, band.copy(), band.copy(gain = 1f))),
            ValueSample("Equalizer", listOf(equalizer, equalizer.copy(), equalizer.copy(gain = 1f))),
            ValueSample("SoundSettings", listOf(settings, settings.copy(), settings.copy(volume = 0f))),
            ValueSample("PlayerState", listOf(state, state.copy(), state.copy(status = PlayerStatus.Ended))),
            ValueSample("PlayerItem", listOf("a", "a", "b").map { id -> PlayerItem(id = id, source = source) }),
        )
    }

    private fun tags(): List<ValueSample> {
        val cover = coverOf("image/png")
        val gain = ReplayGain(track = 1f)
        val tags = AudioTags(cover = cover)
        return listOf(
            ValueSample("AudioCover", listOf(cover, coverOf("image/png"), coverOf(""))),
            ValueSample("ReplayGain", listOf(gain, ReplayGain(track = 1f), ReplayGain.None)),
            ValueSample("AudioTags", listOf(tags, tags.copy(), tags.copy(texts = mapOf(AudioTag.Title to "A")))),
        )
    }

    private fun sessions(): List<ValueSample> {
        val now = NowPlaying(title = "Rain")
        val state = SessionState()
        val seek = MediaCommand.Seek(1.seconds)
        return listOf(
            ValueSample("SessionApp", listOf("Kiro", "Kiro", "K").map { name -> SessionApp(id = "kiro", name = name) }),
            ValueSample("NowPlaying", listOf(now, now.copy(), now.copy(album = "Weather"))),
            ValueSample("SessionState", listOf(state, state.copy(), state.copy(now = now))),
            ValueSample("Seek", listOf(seek, MediaCommand.Seek(1.seconds), MediaCommand.Seek(2.seconds))),
        )
    }

    private fun coverOf(type: String): AudioCover = AudioCover(type = type, bytes = ByteString(1))
}
