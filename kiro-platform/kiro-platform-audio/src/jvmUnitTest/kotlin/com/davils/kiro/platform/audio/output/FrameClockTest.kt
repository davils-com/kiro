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

package com.davils.kiro.platform.audio.output

import com.davils.kiro.platform.audio.output.internal.FrameClock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class FrameClockTest : FunSpec({
    test("the clock runs between two pieces, but never past the next one") {
        val time = TestTimeSource()
        val clock = FrameClock(sampleRate = RATE, largest = PIECE, time = time)
        time += PART.milliseconds
        clock.played shouldBe PART
        time += 5.seconds
        clock.played shouldBe PIECE
        clock.complete(PIECE)
        clock.played shouldBe PIECE
        time += PART.milliseconds
        clock.played shouldBe PIECE + PART
    }

    test("the clock stands while the sound is held") {
        val time = TestTimeSource()
        val clock = FrameClock(sampleRate = RATE, largest = PIECE, time = time)
        time += PART.milliseconds
        clock.pause()
        time += 1.seconds
        clock.played shouldBe PART
        clock.resume()
        time += PART.milliseconds
        clock.resume()
        clock.played shouldBe 2 * PART
        clock.pause()
        clock.complete(PIECE)
        clock.played shouldBe PIECE
    }

    test("the clock starts over") {
        val time = TestTimeSource()
        val clock = FrameClock(sampleRate = RATE, largest = PIECE, time = time)
        clock.complete(PIECE)
        clock.reset()
        time += PART.milliseconds
        clock.played shouldBe PART
        clock.pause()
        clock.reset()
        time += PART.milliseconds
        clock.played shouldBe 0L
    }
}) {
    private companion object {
        const val RATE: Int = 1_000
        const val PIECE: Int = 100
        const val PART: Long = 40L
    }
}
