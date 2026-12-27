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

package com.davils.kiro.platform.web.drive.internal.macos

import com.davils.kiro.platform.web.policy.WebProfile
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.util.UUID

private val maps = WebProfile.Stored("maps")

private fun startedWith(command: String, path: String? = null): (String) -> String? {
    val place = mapOf("java.class.path" to "/opt/a.jar", "user.dir" to "/opt")
    return (place + mapOf("sun.java.command" to command, "jpackage.app-path" to path))::get
}

class WebKitProfilesTest : FunSpec({
    test("programs that share a launcher share no profile") {
        val first = WebKitProfiles.idOf(maps, startedWith("FirstKt"))

        first shouldBe WebKitProfiles.idOf(maps, startedWith("FirstKt --quiet"))
        first shouldNotBe WebKitProfiles.idOf(maps, startedWith("SecondKt"))
        first shouldNotBe WebKitProfiles.idOf(WebProfile.Stored("mails"), startedWith("FirstKt"))
        UUID.fromString(first).toString() shouldBe first
    }

    test("an application of its own keeps its profile wherever it lies") {
        val installed = WebKitProfiles.idOf(maps, startedWith(command = "A", path = "/Applications/A.app"))
        val moved = WebKitProfiles.idOf(maps, startedWith(command = "A", path = "/Users/me/A.app"))

        installed shouldBe moved
    }
})
