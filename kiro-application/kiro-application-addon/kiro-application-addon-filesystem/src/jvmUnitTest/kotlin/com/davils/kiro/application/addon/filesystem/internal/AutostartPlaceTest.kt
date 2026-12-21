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

package com.davils.kiro.application.addon.filesystem.internal

import com.davils.knot.environment.Environment
import com.davils.knot.environment.environment
import com.davils.knot.platform.OperatingSystem
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HOME: String = "/home/ops"

private fun configHome(value: String): Environment = environment(Environment.EMPTY) {
    variable("XDG_CONFIG_HOME", value)
}

class AutostartPlaceTest : FunSpec({
    context("the autostart directory") {
        test("is the launch agents of the user on macOS") {
            autostartPlace(OperatingSystem.MacOs, Environment.EMPTY, HOME)?.toString() shouldBe
                "/home/ops/Library/LaunchAgents"
        }

        test("follows the configuration home of XDG on Linux") {
            autostartPlace(OperatingSystem.Linux, Environment.EMPTY, HOME)?.toString() shouldBe
                "/home/ops/.config/autostart"
            autostartPlace(OperatingSystem.Linux, configHome("/etc/ops"), HOME)?.toString() shouldBe
                "/etc/ops/autostart"
        }

        test("ignores a relative configuration home of XDG") {
            autostartPlace(OperatingSystem.Linux, configHome("conf"), HOME)?.toString() shouldBe
                "/home/ops/.config/autostart"
        }

        test("does not exist without a home or on other systems") {
            autostartPlace(OperatingSystem.MacOs, Environment.EMPTY, null) shouldBe null
            autostartPlace(OperatingSystem.Linux, Environment.EMPTY, "relative") shouldBe null
            autostartPlace(OperatingSystem.Windows, Environment.EMPTY, HOME) shouldBe null
            autostartPlace(OperatingSystem.Wasm, Environment.EMPTY, HOME) shouldBe null
            autostartPlace(null, Environment.EMPTY, HOME) shouldBe null
        }
    }
})
