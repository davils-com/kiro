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

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.isWindowsSystemTest
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val DIRECTORY: String = """C:\Windows\system32"""

private const val ABSENT: String = "kiro-no-such-library.dll"

class SystemDirectoryTest : FunSpec({
    test("names a library below the system directory") {
        SystemDirectory.pathOf(directory = DIRECTORY, name = "user32") shouldBe """C:\Windows\system32\user32.dll"""
        val slashed = """$DIRECTORY\"""
        SystemDirectory.pathOf(directory = slashed, name = "icu.dll") shouldBe """C:\Windows\system32\icu.dll"""
    }

    test("tells a bare name from a path") {
        SystemDirectory.isBare("icu.dll") shouldBe true
        listOf("""C:\icu.dll""", "./icu.dll", "C:icu.dll").none(SystemDirectory::isBare) shouldBe true
    }

    test("takes no name that leads out of the system directory") {
        listOf("", ".", "..", """..\icu.dll""", "../icu.dll", "C:icu.dll").forEach { name ->
            shouldThrow<IllegalArgumentException> { SystemDirectory.pathOf(directory = DIRECTORY, name = name) }
        }
    }

    test("opens what the system directory holds and nothing else").config(enabled = isWindowsSystemTest) {
        Foreign.library("user32").find("GetSystemMetrics").isPresent shouldBe true
        shouldThrow<IllegalArgumentException> { Foreign.library(ABSENT) }
    }

    test("shows its name") {
        "$SystemDirectory" shouldBe "SystemDirectory"
    }
})
