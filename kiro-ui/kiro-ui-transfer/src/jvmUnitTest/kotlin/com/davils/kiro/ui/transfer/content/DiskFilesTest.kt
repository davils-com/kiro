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

package com.davils.kiro.ui.transfer.content

import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.core.size.DataSize
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.engine.spec.tempfile
import io.kotest.matchers.shouldBe
import java.nio.file.Path

private const val SIZE: Long = 5L

private val Place: Path = Path.of("/tmp/a")

class DiskFilesTest : FunSpec({
    context("a file on the disk") {
        test("tells its name and size and is read up to its limit") {
            val found = tempfile(suffix = ".TXT")
            found.writeText("12345")
            val file = transferFile(found.toPath())

            file.name shouldBe found.name
            file.extension shouldBe "txt"
            file.size shouldBe DataSize(SIZE)
            file.path shouldBe found.toPath()
            val bytes = file.readBytes(DataSize(SIZE)).getOrNull()
            bytes?.decodeToString() shouldBe "12345"
            file.readBytes(DataSize(SIZE - 1)).failureOrNull() shouldBe TransferRefusal.TooLarge
            file.readBytes(DataSize(Long.MAX_VALUE)).isSuccess shouldBe true
            "$file" shouldBe "TransferFile"
        }

        test("is unreadable when it is a directory or gone") {
            val directory = transferFile(tempdir().toPath())
            val missing = transferFile(Path.of("/missing/a.txt"))

            directory.size shouldBe null
            directory.readBytes(DataSize(1)).failureOrNull() shouldBe TransferRefusal.Unreadable
            missing.size shouldBe null
            missing.readBytes(DataSize(1)).failureOrNull() shouldBe TransferRefusal.Unreadable
            val root = Path.of("/").toAbsolutePath()
            transferFile(root).name shouldBe "$root"
        }

        test("is equal to one with the same place") {
            val file = transferFile(Place)
            file shouldBe transferFile(Place)
            file.hashCode() shouldBe transferFile(Place).hashCode()
            MemoryTransferFile("a").path shouldBe null
        }
    }
})
