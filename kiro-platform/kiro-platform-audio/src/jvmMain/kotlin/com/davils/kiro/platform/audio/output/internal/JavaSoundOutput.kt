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

package com.davils.kiro.platform.audio.output.internal

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.audio.output.AudioLine
import com.davils.kiro.platform.audio.output.AudioOutput
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.DataLine
import javax.sound.sampled.Mixer
import javax.sound.sampled.SourceDataLine
import javax.sound.sampled.AudioFormat as JavaFormat

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class JavaSoundOutput : AudioOutput {
    override suspend fun devices(): List<AudioDevice> {
        val asked = DataLine.Info(SourceDataLine::class.java, null)
        val mixers = AudioSystem.getMixerInfo().filter { info -> AudioSystem.getMixer(info).isLineSupported(asked) }
        return mixers.mapIndexed { index, info ->
            AudioDevice(id = info.name, name = info.description.ifBlank { info.name }, isDefault = index == 0)
        }
    }

    override suspend fun open(format: AudioFormat, device: AudioDevice?): AudioLine {
        val mixer = device?.let(::mixerOf)
        val shapes = listOf(
            format,
            AudioFormat(sampleRate = STUDIO_RATE, channels = STEREO),
            AudioFormat(sampleRate = DISC_RATE, channels = STEREO),
        )
        val shape = shapes.first { shape -> AudioSystem.isLineSupported(infoOf(shape)) }
        val line = AudioSystem.getSourceDataLine(javaFormatOf(shape), mixer)
        return JavaSoundLine(format = shape, line = line)
    }

    private fun mixerOf(device: AudioDevice): Mixer.Info {
        val mixer = AudioSystem.getMixerInfo().firstOrNull { info -> info.name == device.id }
        return checkNotNull(mixer) { "The chosen device is not here" }
    }

    private fun infoOf(format: AudioFormat): DataLine.Info =
        DataLine.Info(SourceDataLine::class.java, javaFormatOf(format))

    private fun javaFormatOf(format: AudioFormat): JavaFormat =
        JavaFormat(format.sampleRate.toFloat(), Short.SIZE_BITS, format.channels, true, false)

    private companion object {
        const val STUDIO_RATE: Int = 48_000
        const val DISC_RATE: Int = 44_100
        const val STEREO: Int = 2
    }
}
