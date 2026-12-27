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

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.flac.FlacBlocks
import com.davils.kiro.platform.audio.fixture.CountingSource
import com.davils.kiro.platform.audio.fixture.FakeSource
import com.davils.kiro.platform.audio.fixture.OggWriter
import com.davils.kiro.platform.audio.fixture.TagBytes
import com.davils.kiro.platform.audio.fixture.TinyFlac
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.bytes
import com.davils.kiro.platform.audio.tag.AudioCover
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString

class FlacBlocksTest : FunSpec({
    test("the texts of a file end at a limit, however many blocks they fill") {
        val source = endless()
        source.open().use { reader ->
            val feed = ByteFeed(reader)
            val error = shouldThrow<AudioException> { FlacBlocks().read(feed) }
            error.failure.reason shouldBe AudioFailureReason.TooLarge
            feed.position shouldBeLessThan Limits.BLOCKS + 2L * LARGEST
        }
    }

    test("a picture behind the cover is passed over and not read") {
        val first = block(kind = PICTURE, content = TagBytes.picture(type = PNG, data = byteArrayOf(1)))
        val second = TagBytes.picture(type = PNG, data = ByteArray(1024 * 1024))
        val source = CountingSource(first + block(kind = PICTURE or LAST, content = second))
        val blocks = FlacBlocks()
        source.open().use { reader -> blocks.read(ByteFeed(reader)) }
        blocks.texts.build().cover shouldBe AudioCover(type = PNG, bytes = ByteString(1))
        source.bytesRead shouldBeLessThan second.size.toLong()
    }

    test("the blocks of a sound in Ogg are counted like those of a file") {
        val shape = TinyFlac.file(frames = 0, blockSize = 16)
        shape[MARK] = 0
        val writer = OggWriter()
        val head = bytes {
            of(0x7F)
            latin("FLAC")
            of(1, 0, 0, 0)
            add(shape)
        }
        writer.packet(content = head, place = 0L)
        repeat(Limits.CHUNKS) { writer.packet(content = block(kind = PADDING, content = ByteArray(2)), place = 0L) }
        writer.packet(content = block(kind = PADDING or LAST, content = ByteArray(2)), place = 0L)
        Waves.reasonOf(writer.toByteArray()) shouldBe AudioFailureReason.TooLarge
    }
}) {
    private companion object {
        const val PNG: String = "image/png"
        const val PADDING: Int = 1
        const val MARK: Int = 4
        const val TEXTS: Int = 4
        const val PICTURE: Int = 6
        const val LAST: Int = 0x80
        const val LARGEST: Int = 0xFFFFFF
        const val SIZE_BYTES: Int = 3
        const val FILE: Long = 1L shl 40

        fun block(kind: Int, content: ByteArray): ByteArray = headOf(kind = kind, size = content.size) + content

        fun headOf(kind: Int, size: Int): ByteArray = bytes {
            of(kind)
            big(value = size.toLong(), size = SIZE_BYTES)
        }

        fun endless(): FakeSource {
            val head = headOf(kind = TEXTS, size = LARGEST)
            val period = head.size + LARGEST
            return FakeSource(FILE) { at, into, offset, length ->
                into.fill(element = 0, fromIndex = offset, toIndex = offset + length)
                val start = (at % period).toInt()
                for (place in start..<minOf(a = head.size, b = start + length)) {
                    into[offset + place - start] = head[place]
                }
                val next = period - start
                minOf(a = next, b = length)
            }
        }
    }
}
