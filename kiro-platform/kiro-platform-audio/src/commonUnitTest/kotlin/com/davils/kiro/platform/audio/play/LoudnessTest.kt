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

package com.davils.kiro.platform.audio.play

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.near
import com.davils.kiro.platform.audio.play.internal.SoundChain
import com.davils.kiro.platform.audio.tag.AudioTags
import com.davils.kiro.platform.audio.tag.ReplayGain
import io.kotest.core.spec.style.FunSpec

class LoudnessTest : FunSpec({
    test("a sound is played as loud as its track or album wants") {
        val gain = ReplayGain(track = -20f, album = -6.0206f)
        peak(gain = gain, loudness = Loudness.Original).near(PEAK)
        peak(gain = gain, loudness = Loudness.Track).near(TENTH)
        peak(gain = gain, loudness = Loudness.Album).near(value = 0.25f, reach = REACH)
    }

    test("without a value of the album the one of the track counts, and without any nothing changes") {
        peak(gain = ReplayGain(track = -20f), loudness = Loudness.Album).near(TENTH)
        peak(gain = ReplayGain.None, loudness = Loudness.Track).near(PEAK)
    }

    test("a sound is not made louder than its peak allows") {
        val gain = ReplayGain(track = 20f, trackPeak = 0.8f)
        peak(gain = gain, loudness = Loudness.Track).near(value = 0.625f, reach = REACH)
    }
}) {
    private companion object {
        const val PEAK: Float = 0.5f
        const val TENTH: Float = 0.05f
        const val REACH: Float = 0.001f
        const val FRAMES: Int = 4_000

        fun peak(gain: ReplayGain, loudness: Loudness): Float {
            val info = AudioInfo(
                container = AudioContainer.Wav,
                codec = AudioCodec.Pcm,
                format = Waves.format,
                tags = AudioTags(gain = gain),
            )
            val chain = SoundChain(Waves.format)
            chain.start(info)
            val settings = SoundSettings(loudness = loudness)
            return chain.process(samples = Waves.sine(FRAMES), info = info, settings = settings).max()
        }
    }
}
