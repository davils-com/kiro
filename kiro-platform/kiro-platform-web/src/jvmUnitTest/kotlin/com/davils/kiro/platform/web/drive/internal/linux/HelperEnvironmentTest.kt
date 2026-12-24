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

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly

class HelperEnvironmentTest : FunSpec({
    test("the helper gets what a window, a sound and a network need") {
        val names = listOf(
            "PATH",
            "HOME",
            "DISPLAY",
            "WAYLAND_DISPLAY",
            "XDG_RUNTIME_DIR",
            "LC_ALL",
            "DBUS_SESSION_BUS_ADDRESS",
            "https_proxy",
            "HTTPS_PROXY",
            "GST_PLUGIN_PATH",
        )

        names.filter(HelperEnvironment::isKnown) shouldContainExactly names
    }

    test("the secrets of an application stay with it") {
        val names = listOf(
            "AWS_SECRET_ACCESS_KEY",
            "DATABASE_PASSWORD",
            "GITHUB_TOKEN",
            "KIRO_LICENSE",
            "LD_PRELOAD",
            "MY_PATH",
            "PATHS",
            "SSH_AUTH_SOCK",
            "",
        )

        names.filter(HelperEnvironment::isKnown).shouldBeEmpty()
    }
})
