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

import com.davils.katalog.directories.HostPath
import com.davils.katalog.files.PathStyle
import com.davils.knot.environment.Environment
import com.davils.knot.platform.OperatingSystem

private const val CONFIG_HOME: String = "XDG_CONFIG_HOME"

internal fun autostartPlace(system: OperatingSystem?, environment: Environment, home: String?): HostPath? =
    when (system) {
        OperatingSystem.MacOs -> homeOf(home)?.resolve("Library", "LaunchAgents")
        OperatingSystem.Linux -> configHomeOf(environment, home)?.resolve("autostart")
        OperatingSystem.Windows -> null
        OperatingSystem.Wasm -> null
        null -> null
    }

private fun homeOf(home: String?): HostPath? = home?.let { text -> HostPath.parseOrNull(text, PathStyle.Posix) }

private fun configHomeOf(environment: Environment, home: String?): HostPath? {
    val named = environment.variable(CONFIG_HOME)?.let { text -> HostPath.parseOrNull(text, PathStyle.Posix) }
    return named ?: homeOf(home)?.resolve(".config")
}
