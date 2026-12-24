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

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.fileSystem
import com.davils.katalog.core.memory.memory
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.RelativePath
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.write
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.fixture.Waves
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.coroutineScope

class VirtualSourceTest : FunSpec({
    test("a file of the virtual file system is a source") {
        withFiles { files ->
            val samples = Waves.sine(FRAMES)
            val _ = files.write(path = PATH, bytes = Waves.bytesOf(samples))
            val read = Waves.open(files.mediaSource(PATH)).use { decoder -> Waves.rest(decoder) }
            read.toList() shouldBe samples.toList()
        }
    }

    test("a file that is not there cannot be read") {
        withFiles { files -> Waves.reasonOf(files.mediaSource(PATH)) shouldBe AudioFailureReason.Unreadable }
    }
}) {
    private companion object {
        const val FRAMES: Int = 3_000
        val SCHEME: Scheme = Scheme.of("sound")
        val PATH: Path = Path.of(scheme = SCHEME, relative = RelativePath.parse("tone.wav"))

        suspend fun withFiles(block: suspend (FileSystem) -> Unit) {
            coroutineScope {
                val files = fileSystem(this) { mount(SCHEME) { memory() } }
                block(files)
                files.close()
            }
        }
    }
}
