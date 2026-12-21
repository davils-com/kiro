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

package com.davils.kiro.platform.foreign.linux

import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.withTempDirectory
import com.davils.katalog.files.write
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

private const val APP: String = "com.davils.Kiro"

private const val INFO: String = """[Application]
name=com.davils.Kiro

[Instance]
name=x
"""

private const val UNNAMED: String = """[Instance]
name=x
"""

private const val HUGE: Int = 70_000

private const val TOO_LONG: Int = 260

private suspend fun inDirectory(
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    test: suspend (DiskDirectory) -> Unit,
) {
    Disk(dispatcher).withTempDirectory(prefix = "kiro") { directory -> test(directory) }
}

class FlatpakTest : FunSpec({
    test("the sandbox is named by the environment first") {
        inDirectory { directory ->
            val absent = directory.path.resolve("info")
            val named = mapOf("FLATPAK_ID" to APP)
            val broken = mapOf("FLATPAK_ID" to "no id")

            Flatpak.detect(named::get, directory.disk, absent) shouldBe FlatpakSandbox(APP)
            Flatpak.detect(broken::get, directory.disk, absent) shouldBe null
            Flatpak.detect({ null }, directory.disk, absent) shouldBe null
            Flatpak.detect(named::get, directory.disk) shouldBe FlatpakSandbox(APP)
        }
    }

    test("the sandbox is found by its file") {
        inDirectory { directory ->
            val info = directory.path.resolve("info")
            val unnamed = directory.path.resolve("unnamed")
            val huge = directory.path.resolve("huge")
            directory.disk.file(info).write(INFO)
            directory.disk.file(unnamed).write(UNNAMED)
            directory.disk.file(huge).write("a".repeat(HUGE))

            Flatpak.detect({ null }, directory.disk, info) shouldBe FlatpakSandbox(APP)
            Flatpak.detect({ null }, directory.disk, unnamed) shouldBe FlatpakSandbox(null)
            Flatpak.detect({ null }, directory.disk, huge) shouldBe FlatpakSandbox(null)
            Flatpak.detect({ null }, directory.disk, directory.path) shouldBe FlatpakSandbox(null)
        }
    }

    test("an id is valid as Flatpak requires it") {
        Flatpak.isValid(APP) shouldBe true
        Flatpak.isValid("kiro") shouldBe false
        Flatpak.isValid("com.1davils.Kiro") shouldBe false
        Flatpak.isValid("com." + "a".repeat(TOO_LONG)) shouldBe false
        FlatpakSandbox(APP).hashCode() shouldBe APP.hashCode()
        "${FlatpakSandbox(APP)}" shouldBe "FlatpakSandbox(appId=com.davils.Kiro)"
    }
})
