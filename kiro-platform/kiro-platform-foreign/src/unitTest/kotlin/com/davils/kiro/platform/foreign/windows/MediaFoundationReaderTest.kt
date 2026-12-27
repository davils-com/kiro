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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kiro.platform.foreign.isWindowsSystemTest
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.awaitCancellation
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val WAIT: Long = 30

private const val TYPE: String = "audio/wav"

private const val SILENCE: Long = 4_096

private fun framesOf(reader: MediaFoundationReader): Long {
    var frames = 0L
    while (!reader.isOver) {
        val taken = reader.take { sample -> sample.content { memory -> memory.byteSize() / Float.SIZE_BYTES } }
        frames += taken ?: 0L
    }
    return frames
}

private fun hearAgain(reader: MediaFoundationReader) {
    while (true) {
        val _ = framesOf(reader)
        reader.seek(Duration.ZERO)
    }
}

class MediaFoundationReaderTest : FunSpec({
    test("a wave is heard whole, also after going back").config(enabled = isWindowsSystemTest) {
        MediaFoundationReader.isReady shouldBe true
        val reader = MediaFoundationReader(bytes = WaveBytes.of(), type = TYPE, isFilm = false)
        val sound = reader.listen()
        sound.rate shouldBe WaveBytes.RATE
        sound.channels shouldBe 1
        reader.length() shouldBe 2.seconds
        framesOf(reader) shouldBe WaveBytes.FRAMES
        reader.seek(Duration.ZERO)
        framesOf(reader) shouldBe WaveBytes.FRAMES
        reader.close()
        reader.close()
        shouldThrow<IllegalStateException> { reader.length() }
    }

    test("what is no media is refused").config(enabled = isWindowsSystemTest) {
        val bytes = NativeBytes(size = SILENCE) { _, _, _, length -> length }
        shouldThrow<IllegalStateException> { MediaFoundationReader(bytes = bytes, type = null, isFilm = false) }
        bytes.close()
        val wave = WaveBytes.of()
        shouldThrow<IllegalStateException> { MediaFoundationReader(bytes = wave, type = TYPE, isFilm = true).shape() }
        wave.close()
    }

    test("closing ends a reading that waits for its source").config(enabled = isWindowsSystemTest) {
        val waiting = CountDownLatch(1)
        val isOpen = AtomicBoolean()
        val bytes = WaveBytes.of {
            if (isOpen.get()) {
                waiting.countDown()
                awaitCancellation()
            }
        }
        val reader = MediaFoundationReader(bytes = bytes, type = TYPE, isFilm = false)
        isOpen.set(true)
        val reading = Thread { val _ = runCatching { hearAgain(reader) } }
        reading.start()
        waiting.await(WAIT, TimeUnit.SECONDS) shouldBe true
        reader.close()
        reading.join(WAIT.seconds.inWholeMilliseconds)
        reading.isAlive shouldBe false
    }
})
