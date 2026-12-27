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

package com.davils.kiro.platform.audio.decode.internal.system.macos

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.internal.RawDecoder
import com.davils.kiro.platform.audio.decode.internal.formatOf
import com.davils.kiro.platform.audio.decode.internal.system.SystemSound
import com.davils.kiro.platform.audio.decode.internal.system.watched
import com.davils.kiro.platform.audio.output.internal.macos.CoreAudio
import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class ToolboxDecoder private constructor(
    private val sound: SystemSound,
    private val source: NativeBytes,
    private val file: ToolboxFile,
) : RawDecoder {
    private val arena = file.arena
    private val sheet = file.sheet
    override val info: AudioInfo
    private val list: MemorySegment
    private val data: MemorySegment

    init {
        val shape = arena.allocate(SHAPE_SIZE, Long.SIZE_BYTES.toLong())
        property(name = "ffmt", value = shape)
        val format = formatOf(
            rate = shape.get(ValueLayout.JAVA_DOUBLE, 0L).toLong(),
            channels = shape.get(ValueLayout.JAVA_INT, CHANNELS),
            position = 0L,
        )
        val code = shape.get(ValueLayout.JAVA_INT, CODE)
        val frameSize = format.channels * Float.SIZE_BYTES
        val rest = listOf(CoreAudio.codeOf("lpcm"), FLOATS, frameSize, 1, frameSize, format.channels, Float.SIZE_BITS)
        rest.forEachIndexed { index, value -> shape.set(ValueLayout.JAVA_INT, CODE + index * WORD, value) }
        Toolbox.call("ExtAudioFileSetProperty", sheet, CoreAudio.codeOf("cfmt"), SHAPE_SIZE.toInt(), shape)
        order(format.channels)
        val frames = arena.allocate(ValueLayout.JAVA_LONG)
        property(name = "#frm", value = frames)
        info = AudioInfo(
            container = sound.container,
            codec = sound.codec ?: codecs[code] ?: AudioCodec.Other,
            format = format,
            frames = frames.get(ValueLayout.JAVA_LONG, 0L).takeIf { count -> count > 0L },
            tags = sound.tags,
        )
        data = arena.allocate(PIECE.toLong() * frameSize, Float.SIZE_BYTES.toLong())
        list = arena.allocate(LIST_SIZE, Long.SIZE_BYTES.toLong())
        list.set(ValueLayout.JAVA_INT, 0L, 1)
        list.set(ValueLayout.JAVA_INT, LIST_CHANNELS, format.channels)
        list.set(ValueLayout.ADDRESS, LIST_DATA, data)
    }

    private fun property(name: String, value: MemorySegment) {
        val size = arena.allocateFrom(ValueLayout.JAVA_INT, value.byteSize().toInt())
        Toolbox.call("ExtAudioFileGetProperty", sheet, CoreAudio.codeOf(name), size, value)
    }

    private fun order(channels: Int) {
        val placed = WITH_CENTER.takeIf { sound.isCentered && channels == FOUR }
        val tag = placed ?: layouts.getOrNull(channels - 1) ?: return
        val layout = arena.allocate(LAYOUT_SIZE, Int.SIZE_BYTES.toLong())
        layout.set(ValueLayout.JAVA_INT, 0L, tag shl TAG_SHIFT or channels)
        val _ = Toolbox.status("ExtAudioFileSetProperty", sheet, CoreAudio.codeOf("cclo"), LAYOUT_SIZE.toInt(), layout)
    }

    override suspend fun next(): FloatArray? = source.watched {
        val count = arena.allocateFrom(ValueLayout.JAVA_INT, PIECE)
        list.set(ValueLayout.JAVA_INT, LIST_BYTES, data.byteSize().toInt())
        Toolbox.call("ExtAudioFileRead", sheet, count, list)
        val size = count.get(ValueLayout.JAVA_INT, 0L).toLong() * info.format.channels * Float.SIZE_BYTES
        val samples = data.asSlice(0L, size).toArray(ValueLayout.JAVA_FLOAT)
        samples.takeIf { size > 0L }
    }

    override suspend fun seek(frame: Long): Long = source.watched {
        Toolbox.call("ExtAudioFileSeek", sheet, frame)
        frame
    }

    override fun close() {
        source.close()
        file.close()
    }

    companion object {
        private const val PIECE: Int = 4_096
        private const val SHAPE_SIZE: Long = 40L
        private const val CODE: Long = 8L
        private const val WORD: Long = 4L
        private const val CHANNELS: Long = 28L
        private const val FLOATS: Int = 9
        private const val LIST_SIZE: Long = 24L
        private const val LIST_CHANNELS: Long = 8L
        private const val LIST_BYTES: Long = 12L
        private const val LIST_DATA: Long = 16L
        private const val LAYOUT_SIZE: Long = 32L
        private const val TAG_SHIFT: Int = 16
        private const val FOUR: Int = 4
        private const val WITH_CENTER: Int = 115
        private val layouts: List<Int> = listOf(100, 101, 113, 108, 117, 121)

        private val codecs: Map<Int, AudioCodec> = mapOf(
            "aac " to AudioCodec.Aac,
            "aach" to AudioCodec.Aac,
            "aacp" to AudioCodec.Aac,
            "alac" to AudioCodec.Alac,
            "opus" to AudioCodec.Opus,
            "flac" to AudioCodec.Flac,
            ".mp3" to AudioCodec.Mp3,
            "lpcm" to AudioCodec.Pcm,
        ).mapKeys { codec -> CoreAudio.codeOf(codec.key) }

        fun open(sound: SystemSound, source: NativeBytes): RawDecoder? {
            val file = ToolboxFile.open(source = source, sound = sound) ?: return null
            return builtOn(file::close) { ToolboxDecoder(sound = sound, source = source, file = file) }
        }
    }
}
