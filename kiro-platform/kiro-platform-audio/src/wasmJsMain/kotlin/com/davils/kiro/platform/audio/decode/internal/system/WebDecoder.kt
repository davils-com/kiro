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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.platform.audio.decode.internal.system

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.internal.RawDecoder
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.pcm.internal.PcmCoding
import kotlinx.coroutines.await
import kotlin.js.Promise

internal class WebDecoder private constructor(sound: SystemSound, private val buffer: JsAny) : RawDecoder {
    private val frames = framesOf(buffer)
    private var place = 0

    override val info: AudioInfo = AudioInfo(
        container = sound.container,
        codec = sound.codec ?: AudioCodec.Other,
        format = AudioFormat(sampleRate = rateOf(buffer).toInt(), channels = channelsOf(buffer)),
        frames = frames.toLong(),
        tags = sound.tags,
    )

    override suspend fun next(): FloatArray? {
        val count = minOf(a = PIECE, b = frames - place)
        if (count <= 0) return null
        val latin = pieceOf(buffer = buffer, start = place, count = count)
        place += count
        return PcmCoding.Float32.decode(ByteArray(latin.length) { index -> latin[index].code.toByte() })
    }

    override suspend fun seek(frame: Long): Long {
        place = minOf(a = frame, b = frames.toLong()).toInt()
        return place.toLong()
    }

    companion object {
        private const val PIECE: Int = 4_096

        suspend fun open(sound: SystemSound, bytes: ByteArray): WebDecoder? {
            val buffer = decoded(bytes.latin(index = 0, size = bytes.size)).await()
            return buffer?.let { found -> WebDecoder(sound = sound, buffer = found) }
        }
    }
}

@JsFun(
    """(latin) => {
        if (typeof OfflineAudioContext === "undefined") return Promise.resolve(null);
        const bytes = new Uint8Array(latin.length);
        for (let index = 0; index < bytes.length; index++) bytes[index] = latin.charCodeAt(index);
        return new OfflineAudioContext(1, 1, 48000).decodeAudioData(bytes.buffer).catch(() => null);
    }""",
)
private external fun decoded(latin: String): Promise<JsAny?>

@JsFun("(buffer) => buffer.length")
private external fun framesOf(buffer: JsAny): Int

@JsFun("(buffer) => buffer.numberOfChannels")
private external fun channelsOf(buffer: JsAny): Int

@JsFun("(buffer) => buffer.sampleRate")
private external fun rateOf(buffer: JsAny): Double

@JsFun(
    """(buffer, start, count) => {
        const channels = buffer.numberOfChannels;
        const samples = new Float32Array(count * channels);
        for (let channel = 0; channel < channels; channel++) {
            const data = buffer.getChannelData(channel);
            for (let frame = 0; frame < count; frame++) samples[frame * channels + channel] = data[start + frame];
        }
        const bytes = new Uint8Array(samples.buffer);
        let text = "";
        for (let index = 0; index < bytes.length; index += 4096) {
            text += String.fromCharCode.apply(null, bytes.subarray(index, index + 4096));
        }
        return text;
    }""",
)
private external fun pieceOf(buffer: JsAny, start: Int, count: Int): String
