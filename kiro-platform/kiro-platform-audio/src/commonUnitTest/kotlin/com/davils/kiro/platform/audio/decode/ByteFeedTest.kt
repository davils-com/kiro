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

import com.davils.kiro.platform.audio.fixture.CountingSource
import com.davils.kiro.platform.audio.fixture.TinyFlac
import com.davils.kiro.platform.audio.fixture.Waves
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.longs.shouldBeLessThan
import io.kotest.matchers.shouldBe

class ByteFeedTest : FunSpec({
    test("a file whose frames are smaller than it says is read once") {
        val frames = 5_000
        val size = 16
        val file = TinyFlac.file(frames = frames, blockSize = size, largestFrame = 0xFFFFFFL)
        val source = CountingSource(file)
        Waves.decoded(source).samples.size shouldBe frames * size
        source.bytesRead shouldBeLessThan file.size * 2L
    }
})
