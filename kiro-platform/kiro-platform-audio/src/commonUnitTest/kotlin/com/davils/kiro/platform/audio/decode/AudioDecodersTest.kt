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

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.fixture.LentSource
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.bytes
import com.davils.kiro.platform.audio.source.MediaReader
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs

class AudioDecodersTest : FunSpec({
    test("a decoder of the application comes first, and gets the head of the file") {
        val heads = mutableListOf<String>()
        OwnDecoder().use { own ->
            val silent = AudioDecoderFactory { _, _ -> null }
            val factory = AudioDecoderFactory { _, bytes ->
                heads += bytes.toByteArray().decodeToString()
                own
            }
            val opened = AudioDecoders(listOf(silent, factory)).open(Waves.sourceOf(MARK.encodeToByteArray()))
            opened.getOrNull() shouldBeSameInstanceAs own
        }
        heads shouldBe listOf(MARK)
    }

    test("a decoder of the application that knows nothing leaves the file to the others") {
        val decoders = AudioDecoders(listOf(AudioDecoderFactory { _, _ -> null }))
        val opened = decoders.open(Waves.sourceOf(Waves.sine(2)))
        val found = opened.getOrNull().shouldNotBeNull()
        found.use { decoder -> decoder.info.codec shouldBe AudioCodec.Pcm }
    }

    test("a decoder of the application that breaks ends in a value") {
        val decoders = AudioDecoders(listOf(AudioDecoderFactory { _, _ -> error("Broken") }))
        Waves.reasonOf(source = Waves.sourceOf(Waves.sine(2)), decoders = decoders) shouldBe AudioFailureReason.Damaged
    }

    test("what nobody knows is an unknown format, and a source that does not open is unreadable") {
        val decoders = AudioDecoders(isAskingSystem = false)
        val unknown = Waves.sourceOf(file = ByteArray(100))
        Waves.reasonOf(source = unknown, decoders = decoders) shouldBe AudioFailureReason.UnknownFormat
        Waves.reasonOf(source = { error("Gone") }) shouldBe AudioFailureReason.Unreadable
    }

    test("an Ogg file with a wrong sum is damaged") {
        val page = bytes {
            latin("OggS")
            of(0, 2)
            skip(count = 20)
            of(1, 1, 0)
        }
        Waves.reasonOf(page) shouldBe AudioFailureReason.Damaged
    }

    test("a decoder of the application that hands on to Kiro leaves no source open") {
        val sound = Waves.bytesOf(Waves.sine(2)).toByteArray()
        val source = LentSource(MARK.encodeToByteArray() + sound)
        val factory = AudioDecoderFactory { _, _ ->
            source.head = MARK.length
            val inner = AudioDecoders(isAskingSystem = false).open(source)
            inner.getOrNull()
        }
        val opened = AudioDecoders(listOf(factory)).open(source)
        val decoder = opened.getOrNull().shouldNotBeNull()
        decoder.close()
        source.opened shouldBe 2
        source.closed shouldBe 2
    }

    test("the source of a sound that Kiro reads stays open until its decoder is closed") {
        val source = LentSource(Waves.bytesOf(Waves.sine(2)).toByteArray())
        val opened = AudioDecoders().open(source)
        source.closed shouldBe 0
        val decoder = opened.getOrNull().shouldNotBeNull()
        decoder.close()
        source.closed shouldBe 1
    }

    test("the source is closed when its file is refused") {
        EmptyReader().use { reader ->
            Waves.reasonOf(source = { reader }) shouldBe AudioFailureReason.UnknownFormat
            reader.isClosed shouldBe true
        }
    }
}) {
    private companion object {
        const val MARK: String = "MINE"
    }

    private class EmptyReader : MediaReader {
        override val size: Long = 0L

        var isClosed: Boolean = false
            private set

        override suspend fun read(at: Long, into: ByteArray, offset: Int, length: Int): Int = -1

        override fun close() {
            isClosed = true
        }
    }

    private class OwnDecoder : AudioDecoder {
        override val info: AudioInfo =
            AudioInfo(container = AudioContainer.Other, codec = AudioCodec.Other, format = Waves.format)

        override suspend fun read(): Outcome<AudioBlock?, AudioFailure> = Outcome.Success(null)

        override suspend fun seek(frame: Long): Outcome<Unit, AudioFailure> = Outcome.Success(Unit)

        override fun close(): Unit = Unit
    }
}
