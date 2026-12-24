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

package com.davils.kiro.platform.audio.convert

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.fixture.TinyFlac
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.longs.shouldBeLessThan
import io.kotest.matchers.shouldBe

class ConversionLimitsTest : FunSpec({
    test("a small file that grows without end is stopped at the limit") {
        val limit = 1_000_000L
        val room = 200
        val file = TinyFlac.file(frames = 60, blockSize = 65_536, channels = 8)
        val sink = PieceSink()
        val outcome = AudioConverter().convert(
            source = Waves.sourceOf(file),
            target = sink,
            conversion = AudioConversion(limit = limit),
        )
        outcome.failureOrNull()?.reason shouldBe AudioFailureReason.TooLarge
        sink.end shouldBeLessThan limit + room
    }

    test("a sound that becomes much longer is written in small pieces") {
        val frames = 16_384
        val factor = 48L
        val most = 32_768
        val file = TinyFlac.file(frames = 1, blockSize = frames, sampleRate = 1_000)
        val sink = PieceSink()
        val outcome = AudioConverter().convert(
            source = Waves.sourceOf(file),
            target = sink,
            conversion = AudioConversion(sampleRate = 48_000),
        )
        outcome.getOrNull()?.frames shouldBe frames * factor
        sink.largest shouldBeLessThan most
    }

    test("a conversion has a limit that is no less than nothing") {
        shouldThrow<IllegalArgumentException> { AudioConversion(limit = -1L) }
    }
}) {
    private class PieceSink : MediaSink {
        var largest: Int = 0
            private set

        var end: Long = 0L
            private set

        override suspend fun write(at: Long, from: ByteArray) {
            largest = maxOf(a = largest, b = from.size)
            end = maxOf(a = end, b = at + from.size)
        }
    }
}
