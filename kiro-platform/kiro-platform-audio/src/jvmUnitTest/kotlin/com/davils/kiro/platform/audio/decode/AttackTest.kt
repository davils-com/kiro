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

import com.davils.kiro.platform.audio.fixture.Dice
import com.davils.kiro.platform.audio.fixture.FlacSums
import com.davils.kiro.platform.audio.fixture.OggPages
import com.davils.kiro.platform.audio.fixture.Sounds
import com.davils.kiro.platform.audio.fixture.TagBytes
import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.longs.shouldBeLessThan
import kotlinx.io.bytestring.ByteString

class AttackTest : FunSpec({
    context("a damaged file ends in a value and never in an exception") {
        withTests(files) { name ->
            val whole = bytesOf(name)
            val dice = Dice(name.length)
            repeat(ROUNDS) {
                val bytes = whole.copyOf()
                repeat(1 + dice.next(CHANGES)) { bytes[dice.next(bytes.size)] = dice.next(VALUES).toByte() }
                consumed(bytes) shouldBeLessThan MOST
            }
        }
    }

    context("a damaged file whose sums are right ends in a value and never in an exception") {
        withTests(files.filterNot { name -> name.endsWith(".mp3") || name.endsWith(".wav") }) { name ->
            val whole = bytesOf(name)
            val pages = OggPages.startsOf(whole)
            val sums = FlacSums.none.takeIf { pages.isNotEmpty() } ?: FlacSums.of(whole)
            val dice = Dice(name.length + 3)
            repeat(ROUNDS * 2) {
                val bytes = whole.copyOf()
                repeat(1 + dice.next(CHANGES)) { bytes[dice.next(bytes.size)] = dice.next(VALUES).toByte() }
                sums.repair(bytes)
                OggPages.repair(file = bytes, starts = pages)
                consumed(bytes) shouldBeLessThan MOST
            }
        }
    }

    context("a head that lies ends in a value and never in an exception") {
        withTests(files) { name ->
            val whole = bytesOf(name)
            val dice = Dice(name.length + 1)
            repeat(ROUNDS) {
                val bytes = whole.copyOf()
                val head = minOf(a = 200, b = bytes.size - MARK)
                repeat(CHANGES / 2) { bytes[MARK + dice.next(head)] = dice.next(VALUES).toByte() }
                consumed(bytes) shouldBeLessThan MOST
            }
        }
    }

    context("a file that ends too early ends in a value and never in an exception") {
        withTests(files) { name ->
            val whole = bytesOf(name)
            val dice = Dice(name.length + 2)
            repeat(ROUNDS) { consumed(whole.copyOf(dice.next(whole.size))) shouldBeLessThan MOST }
        }
    }
}) {
    private companion object {
        const val ROUNDS: Int = 60
        const val MOST: Long = 5_000_000L
        const val CHANGES: Int = 8
        const val VALUES: Int = 256
        const val MARK: Int = 4
        const val TAGGED: String = "tagged.mp3"
        val files: List<String> = listOf(
            "plain.flac",
            "packed.oga",
            "joint.mp3",
            "variable.mp3",
            "half.mp3",
            "stereo.ogg",
            "surround.ogg",
            "plain.flac.wav",
            TAGGED,
        )

        val tagged: ByteArray by lazy {
            val names = listOf("TIT2", "TPE1", "TXXX", "APIC")
            val body = names.fold(ByteArray(0)) { all, name -> all + TagBytes.frame(name, TagBytes.text(name)) }
            TagBytes.tag(version = 3, body = body) + Sounds.bytesOf("joint.mp3")
        }

        fun bytesOf(name: String): ByteArray = tagged.takeIf { name == TAGGED } ?: Sounds.bytesOf(name)

        suspend fun consumed(bytes: ByteArray): Long {
            val opened = AudioDecoders().open(mediaSourceOf(ByteString(bytes)))
            val decoder = opened.getOrNull() ?: return 0L
            var frames = 0L
            decoder.use {
                val _ = decoder.seek(700)
                var block = decoder.read().getOrNull()
                while (block != null && frames < MOST) {
                    frames += block.frames
                    block = decoder.read().getOrNull()
                }
            }
            return frames
        }
    }
}
