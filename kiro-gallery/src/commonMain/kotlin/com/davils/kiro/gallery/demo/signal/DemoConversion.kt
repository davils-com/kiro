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

package com.davils.kiro.gallery.demo.signal

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kiro.platform.audio.analyze.SoundOutline
import com.davils.kiro.platform.audio.analyze.outline
import com.davils.kiro.platform.audio.convert.AudioConversion
import com.davils.kiro.platform.audio.convert.AudioConverter
import com.davils.kiro.platform.audio.convert.MemorySink
import com.davils.kiro.platform.audio.convert.SampleDepth
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kiro.ui.audio.playback.toWaveformPeaks
import com.davils.kiro.ui.audio.signal.WaveformPeaks
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration.Companion.seconds

private const val PIECES: Int = 800
private const val KILOBYTE: Int = 1_024

@Stable
internal class DemoConversion(private val dispatcher: CoroutineDispatcher = Dispatchers.Default) {
    private val source = DemoSource(16.seconds)
    private val converter = AudioConverter(demoDecoders)

    var depth: SampleDepth by mutableStateOf(SampleDepth.Bits16)
    var progress: Float by mutableStateOf(0f)
        private set
    var summary: String by mutableStateOf("Nothing converted yet")
        private set
    var peaks: WaveformPeaks? by mutableStateOf(null)
        private set

    suspend fun convert() {
        val sink = MemorySink()
        val conversion = AudioConversion(depth)
        val converted = withContext(dispatcher) {
            converter.convert(source = source, target = sink, conversion = conversion) { done -> progress = done ?: 0f }
        }
        val file = sink.toByteString()
        val size = file.size / KILOBYTE
        val format = converted.getOrNull()?.format
        summary = format?.run { "WAV as $depth with $sampleRate Hz, $size KiB" } ?: "The sound could not be converted"
        peaks = withContext(dispatcher) { outlineOf(file)?.toWaveformPeaks() }
    }

    private suspend fun outlineOf(file: ByteString): SoundOutline? {
        val opened = AudioDecoders(isAskingSystem = false).open(mediaSourceOf(file))
        val outline = opened.getOrNull()?.use { decoder -> decoder.outline(PIECES) }
        return outline?.getOrNull()
    }
}
