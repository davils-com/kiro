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

package com.davils.kiro.platform.video.play.internal

import com.davils.kiro.platform.audio.decode.AudioDecoder
import com.davils.kiro.platform.audio.decode.AudioDecoderFactory
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kore.core.outcome.getOrNull
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration

internal class LateSound(private val sounds: AudioDecoders, private val start: Duration) : AudioDecoderFactory {
    override suspend fun open(source: MediaSource, head: ByteString): AudioDecoder? {
        val opened = sounds.open(source).getOrNull()
        return opened?.let(::late)
    }

    private fun late(sound: AudioDecoder): AudioDecoder = LateDecoder(sound = sound, start = start)

    companion object {
        fun of(sounds: AudioDecoders, start: Duration): AudioDecoders {
            if (!start.isPositive()) return sounds
            return AudioDecoders(factories = listOf(LateSound(sounds = sounds, start = start)), isAskingSystem = false)
        }
    }
}
