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

package com.davils.kiro.platform.audio.source

import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.readBytes
import com.davils.katalog.files.withTempDirectory
import com.davils.katalog.files.write
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.convert.mediaSink
import com.davils.kiro.platform.audio.fixture.Waves
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class DiskSourceTest : FunSpec({
    test("a file on the disk is a source") {
        withDirectory { directory ->
            val file = directory.file("tone.wav")
            val samples = Waves.sine(Waves.format.sampleRate)
            file.write(Waves.bytesOf(samples).toByteArray())
            Waves.open(file.mediaSource()).use { decoder -> Waves.rest(decoder).toList() shouldBe samples.toList() }
        }
    }

    test("a file that is not there cannot be read") {
        withDirectory { directory ->
            Waves.reasonOf(directory.file("none.wav").mediaSource()) shouldBe AudioFailureReason.Unreadable
        }
    }

    test("a file on the disk is a target") {
        withDirectory { directory ->
            val file = directory.file("bytes")
            val bytes = byteArrayOf(1, 2, 3)
            file.open { create() }.use { channel -> channel.mediaSink().write(at = 0L, from = bytes) }
            file.readBytes().toList() shouldBe bytes.toList()
        }
    }
}) {
    private companion object {
        suspend fun withDirectory(
            dispatcher: CoroutineDispatcher = Dispatchers.IO,
            block: suspend (DiskDirectory) -> Unit,
        ) {
            Disk(dispatcher).withTempDirectory(prefix = "kiro") { directory -> block(directory) }
        }
    }
}
