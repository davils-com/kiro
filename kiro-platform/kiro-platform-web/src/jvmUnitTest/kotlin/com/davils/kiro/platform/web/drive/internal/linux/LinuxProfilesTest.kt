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

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.web.policy.WebProfile
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldStartWith

private const val DATA: String = "XDG_DATA_HOME"
private const val HOME: String = "/home/me"

private val maps = WebProfile.Stored("maps")

private fun folder(data: String? = null, application: String = "a"): String = LinuxProfiles.folderOf(
    profile = maps,
    environment = listOfNotNull(data).associateBy { DATA },
    application = application,
    home = HOME,
)

class LinuxProfilesTest : FunSpec({
    test("a profile lies in the data folder of the user") {
        folder() shouldStartWith "$HOME/.local/share/kiro/web/"
        folder() shouldEndWith "/maps"
        folder(data = "/data") shouldStartWith "/data/kiro/web/"
    }

    test("a data folder that is not a whole path counts for nothing") {
        folder(data = "data") shouldBe folder()
    }

    test("two applications never share a profile") {
        folder(application = "a") shouldNotBe folder(application = "b")
        LinuxProfiles.folderOf(maps) shouldEndWith "/maps"
    }
})
