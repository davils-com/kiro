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

package com.davils.kiro.platform.video.decode.internal

import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.lang.foreign.MemorySegment

class WatchTest : FunSpec({
    val size = 8

    fun read(bytes: NativeBytes): Int = bytes.read(at = 0L, into = MemorySegment.ofArray(ByteArray(size)))

    test("what the system made of a source is handed on, and so is what it says about the film") {
        val bytes = NativeBytes(size.toLong()) { _, _, _, length -> length }
        bytes.watched { read(bytes) } shouldBe size
        shouldThrow<IllegalStateException> { bytes.watched { error("No film") } }.message shouldBe "No film"
        bytes.close()
    }

    test("a source that breaks is unreadable, and what the system made of it is given back") {
        val released = mutableListOf<Int>()
        val bytes = NativeBytes(size.toLong()) { _, _, _, _ -> error("The disk is gone") }
        val lost = shouldThrow<VideoException> { bytes.watched(release = released::add) { read(bytes) } }
        lost.failure.reason shouldBe VideoFailureReason.Unreadable
        released shouldBe listOf(-1)
        bytes.close()
    }
})
