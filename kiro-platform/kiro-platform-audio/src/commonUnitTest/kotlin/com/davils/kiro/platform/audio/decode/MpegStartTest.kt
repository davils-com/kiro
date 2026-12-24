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

import com.davils.kiro.platform.audio.decode.internal.mpeg.MpegHead
import com.davils.kiro.platform.audio.decode.internal.mpeg.MpegStart
import com.davils.kiro.platform.audio.fixture.Bytes
import com.davils.kiro.platform.audio.fixture.bytes
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class MpegStartTest : FunSpec({
    test("the first frame tells the count of frames and what surrounds the sound") {
        val delay = 576
        val padding = 1_000
        val frames = 50L
        val frame = first("Info") {
            big(value = 0xFL, size = Bytes.WORD)
            big(value = frames, size = Bytes.WORD)
            skip(count = 129)
            big(value = delay.toLong() shl 12 or padding.toLong(), size = 3)
            skip(count = 20)
        }
        val start = read(frame).shouldNotBeNull()
        start.frames shouldBe frames
        start.delay shouldBe delay
        start.padding shouldBe padding
        start.lead shouldBe delay + DECODER_DELAY
    }

    test("a first frame without these values cuts nothing") {
        val start = read(first("Xing") { skip(Bytes.WORD) }).shouldNotBeNull()
        start.frames.shouldBeNull()
        start.lead shouldBe 0L
        start.padding shouldBe 0
    }

    test("the other kind of first frame tells the count of frames, or not") {
        val frames = 77L
        val whole = first("VBRI") {
            skip(count = 10)
            big(value = frames, size = Bytes.WORD)
        }
        val start = read(whole).shouldNotBeNull()
        start.frames shouldBe frames
        start.lead shouldBe 0L
        val short = read(first("VBRI") { skip(1) }).shouldNotBeNull()
        short.frames.shouldBeNull()
    }

    test("a first frame that counts nothing does not know the length") {
        val named = first("Xing") {
            big(value = 1L, size = Bytes.WORD)
            skip(Bytes.WORD)
        }
        val other = first("VBRI") { skip(count = 14) }
        listOf(named, other).forEach { frame ->
            val start = read(frame).shouldNotBeNull()
            start.frames.shouldBeNull()
        }
    }

    test("a frame with sound is no first frame") {
        read(HEAD + ByteArray(HEAD.size * 2)).shouldBeNull()
        read(HEAD).shouldBeNull()
    }
}) {
    private companion object {
        const val DECODER_DELAY: Long = 529L
        const val SIDE: Int = 32
        val HEAD: ByteArray = byteArrayOf(-1, 0xFB.toByte(), 0x90.toByte(), 0x00)

        fun first(name: String, fields: Bytes.() -> Unit): ByteArray = bytes {
            add(HEAD)
            skip(SIDE)
            latin(name)
            fields()
        }

        fun read(frame: ByteArray): MpegStart? {
            val head = MpegHead.of(bytes = HEAD, start = 0).shouldNotBeNull()
            return MpegStart.of(frame = frame, head = head)
        }
    }
}
