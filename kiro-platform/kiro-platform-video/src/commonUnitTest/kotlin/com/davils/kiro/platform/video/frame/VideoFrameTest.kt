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

package com.davils.kiro.platform.video.frame

import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.frame.internal.FramePool
import com.davils.kiro.platform.video.frame.internal.HeapPixels
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.kotest.matchers.types.shouldNotBeSameInstanceAs
import kotlin.time.Duration

private const val SIZE: Int = 8
private const val MANY: Int = 6

@OptIn(DavilsInternal::class)
class VideoFrameTest : FunSpec({
    val size = VideoSize(width = 2, height = 1)

    test("a frame lends its pixels until it is released") {
        val bytes = ByteArray(SIZE) { index -> index.toByte() }
        val frame = VideoFrame(size = size, time = Duration.ZERO, bytes = bytes)
        frame.read { found -> found.last().toInt() } shouldBe SIZE - 1
        frame.draw { found -> found } shouldBeSameInstanceAs bytes
        frame.toString() shouldBe "VideoFrame(size=VideoSize(width=2, height=1), time=0s)"
        frame.release()
        frame.release()
        frame.read { 1 }.shouldBeNull()
        frame.draw { 1 }.shouldBeNull()
    }

    test("the memory of a frame is only used again once nobody reads it") {
        val pool = FramePool()
        val bytes = pool.take(SIZE)
        val frame = VideoFrame(size = size, time = Duration.ZERO, pixels = HeapPixels(content = bytes, pool = pool))
        val other = frame.read {
            frame.release()
            pool.take(SIZE)
        }
        other shouldNotBeSameInstanceAs bytes
        pool.take(SIZE) shouldBeSameInstanceAs bytes
        pool.take(SIZE) shouldNotBeSameInstanceAs bytes
    }

    test("a pool keeps a few pieces of memory and forgets those of another size") {
        val pool = FramePool()
        val pieces = List(MANY) { ByteArray(SIZE) }
        pieces.forEach(pool::give)
        val found = List(MANY) { pool.take(SIZE) }
        found.count { bytes -> pieces.any { piece -> piece === bytes } } shouldBe MANY - 2
        pieces.take(2).forEach(pool::give)
        pool.give(ByteArray(2))
        pool.take(2).size shouldBe 2
        pool.take(SIZE) shouldNotBeSameInstanceAs pieces.first()
    }

    test("pixels that do not fill the frame are refused") {
        shouldThrow<IllegalArgumentException> { VideoFrame(size = size, time = Duration.ZERO, bytes = ByteArray(1)) }
    }
})
