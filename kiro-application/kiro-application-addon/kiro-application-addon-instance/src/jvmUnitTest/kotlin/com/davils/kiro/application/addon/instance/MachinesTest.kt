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

package com.davils.kiro.application.addon.instance

import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.FileException
import com.davils.katalog.files.withTempDirectory
import com.davils.katalog.files.write
import com.davils.kiro.application.addon.instance.internal.Machines
import com.davils.knot.platform.OperatingSystem
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldMatch
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

private const val ID: String = "0123456789abcdef0123456789abcdef"

private const val OTHER: String = "fedcba9876543210fedcba9876543210"

private suspend fun inDirectory(
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    test: suspend (DiskDirectory) -> Unit,
) {
    Disk(dispatcher).withTempDirectory(prefix = "kiro") { directory -> test(directory) }
}

class MachinesTest : FunSpec({
    test("names the machine by a hash of the first place that has its id") {
        inDirectory { directory ->
            val first = directory.path.resolve("first")
            val second = directory.path.resolve("second")
            val machines = Machines(directory.disk, listOf(first, second))
            machines.nameOf(OperatingSystem.Linux) shouldBe null
            directory.disk.file(second).write("$ID\n")
            val name = machines.nameOf(OperatingSystem.Linux).shouldNotBeNull()
            name shouldMatch Regex("[0-9a-f]{16}")
            ID shouldNotContain name
            directory.disk.file(first).write(OTHER)
            machines.nameOf(OperatingSystem.Linux) shouldNotBe name
        }
    }

    test("knows no machine by a text that is no id, nor on another system") {
        inDirectory { directory ->
            val place = directory.path.resolve("id")
            val machines = Machines(directory.disk, listOf(place))
            listOf("", "uninitialized\n", ID.uppercase(), "$ID$ID").forEach { text ->
                directory.disk.file(place).write(text)
                machines.nameOf(OperatingSystem.Linux) shouldBe null
            }
            directory.disk.file(place).write(ID)
            machines.nameOf(OperatingSystem.MacOs) shouldBe null
            machines.nameOf(OperatingSystem.Windows) shouldBe null
            machines.nameOf(null) shouldBe null
        }
    }

    test("tells an id that cannot be read from one that is not there") {
        inDirectory { directory ->
            val machines = Machines(directory.disk, listOf(directory.path))
            val _ = shouldThrow<FileException> { machines.nameOf(OperatingSystem.Linux) }
        }
    }
})
