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
import io.kotest.core.spec.style.FunSpec

class SoundChainTest : FunSpec({
    test("another place is not softened by what was too loud before it") {
        val info = AudioInfo(container = AudioContainer.Wav, codec = AudioCodec.Pcm, format = Waves.format)
        val chain = SoundChain(Waves.format)
        val settings = SoundSettings()
        val loudnesses = listOf(1_000f, 0.5f)
        loudnesses.forEach { loudness ->
            chain.start(info)
            val samples = FloatArray(Waves.format.sampleRate) { loudness }
            val heard = chain.process(samples = samples, info = info, settings = settings)
            heard.last().near(value = minOf(a = loudness, b = 1f), reach = 0.001f)
            chain.reset()
        }
    }
})
