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

package com.davils.kiro.platform.web.drive.internal.windows

import com.davils.kiro.platform.web.policy.WebProfile
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldEndWith

private val maps = WebProfile.Stored("maps")

private fun folder(environment: Map<String, String>): String = WindowsProfiles.folderOf(
    profile = maps,
    environment = environment,
    application = "app",
    home = """C:\Users\me""",
)

class WindowsProfilesTest : FunSpec({
    test("a profile lies in the data folder of the user that never roams") {
        folder(mapOf("LOCALAPPDATA" to """D:\Data""")) shouldBe """D:\Data\kiro\web\app\maps"""
        folder(emptyMap()) shouldBe """C:\Users\me\AppData\Local\kiro\web\app\maps"""
        folder(mapOf("LOCALAPPDATA" to " ")) shouldBe folder(emptyMap())
        WindowsProfiles.folderOf(maps) shouldEndWith "\\maps"
    }
})
