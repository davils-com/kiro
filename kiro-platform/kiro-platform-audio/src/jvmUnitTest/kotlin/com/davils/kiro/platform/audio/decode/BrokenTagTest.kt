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

package com.davils.kiro.platform.audio.decode

import com.davils.kiro.platform.audio.convert.AudioConverter
import com.davils.kiro.platform.audio.convert.MemorySink
import com.davils.kiro.platform.audio.fixture.Bytes
import com.davils.kiro.platform.audio.fixture.Sounds
import com.davils.kiro.platform.audio.fixture.TagBytes
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.bytes
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class BrokenTagTest : FunSpec({
    context("a sound whose tag has a frame without an end is read and converted all the same") {
        withTests(files.keys) { kind ->
            val file = files.getValue(kind)
            val whole = Waves.decoded(Waves.sourceOf(file))
            val frames = whole.samples.size.toLong() / whole.info.format.channels
            val converted = AudioConverter().convert(source = Waves.sourceOf(file), target = MemorySink())
            converted.getOrNull().shouldNotBeNull().frames shouldBe frames
        }
    }
}) {
    private companion object {
        const val RATE: Long = 0x400EAC44L
        val tag: ByteArray = TagBytes.tag(version = 3, body = TagBytes.headOf(name = "TIT2", size = 0x7FFFFFFFL))

        val files: Map<String, ByteArray> = mapOf(
            "MP3" to tag + Sounds.bytesOf("joint.mp3"),
            "WAV" to Sounds.bytesOf("plain.flac.wav") + Bytes.littleChunk("id3 ", tag),
            "AIFF" to aiff(),
        )

        fun aiff(): ByteArray {
            val shape = bytes {
                big(value = 1L, size = 2)
                big(value = 1L, size = Bytes.WORD)
                big(value = 16L, size = 2)
                big(value = RATE, size = Bytes.WORD)
                skip(6)
            }
            val sound = Bytes.bigChunk("COMM", shape) + Bytes.bigChunk("SSND", ByteArray(10))
            val chunks = sound + Bytes.bigChunk("ID3 ", tag)
            return Bytes.bigChunk("FORM", "AIFF".encodeToByteArray() + chunks)
        }
    }
}
