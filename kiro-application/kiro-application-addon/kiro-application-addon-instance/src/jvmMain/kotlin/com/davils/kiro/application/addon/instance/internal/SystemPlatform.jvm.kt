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

package com.davils.kiro.application.addon.instance.internal

import com.davils.katalog.files.Disk
import com.davils.kiro.application.addon.instance.Limits
import com.davils.kiro.platform.foreign.windows.Win32System
import com.davils.kiro.platform.foreign.windows.WindowsSystem
import com.davils.knot.environment.Environment
import com.davils.knot.platform.OperatingSystem
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.Dispatchers

private const val ACTIVATION_TOKEN: String = "XDG_ACTIVATION_TOKEN"

private const val STARTUP_ID: String = "DESKTOP_STARTUP_ID"

private const val FIRST_PRINTABLE: Char = ' '

private const val DELETE: Char = '\u007F'

internal actual fun systemPlatform(): InstancePlatform = platformOf(
    system = OperatingSystem.resolve(System.getProperty("os.name")),
    environment = Environment.SYSTEM,
    windows = ::windowsOf,
)

internal fun windowsOf(): WindowsSystem = Win32System()

internal fun platformOf(
    system: OperatingSystem?,
    environment: Environment,
    windows: () -> WindowsSystem,
    courier: Courier = KonnectCourier(Dispatchers.IO),
    machines: Machines = Machines(Disk(Dispatchers.IO)),
): InstancePlatform = InstancePlatform(
    election = { installation, _ -> LockElection(installation) },
    machine = { machines.nameOf(system) },
    courier = courier,
    foreground = foregroundOf(system, windows),
    token = { tokenOf(environment) },
    links = { emptyList() },
    processId = ProcessHandle.current().pid(),
    isConcluding = true,
)

internal fun tokenOf(environment: Environment): String? {
    val token = environment.variable(ACTIVATION_TOKEN) ?: environment.variable(STARTUP_ID)
    val isValid = token != null &&
        token.length in 1..Limits.MAX_TOKEN_LENGTH &&
        token.none { character -> character < FIRST_PRINTABLE || character == DELETE }
    return token.takeIf { _ -> isValid }
}

private fun foregroundOf(system: OperatingSystem?, windows: () -> WindowsSystem): (Long) -> Unit {
    if (system != OperatingSystem.Windows) return { _ -> }
    return { processId ->
        if (processId in 0..Int.MAX_VALUE) {
            val _ = windows().allowForeground(processId.toInt())
        }
    }
}
