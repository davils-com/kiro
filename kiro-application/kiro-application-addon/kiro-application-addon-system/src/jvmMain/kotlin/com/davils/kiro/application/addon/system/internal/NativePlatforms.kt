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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.platform.foreign.dbus.DbusConnectors
import com.davils.kiro.platform.foreign.linux.TimerFdSystem
import com.davils.kiro.platform.foreign.macos.CocoaSystem
import com.davils.kiro.platform.foreign.windows.Win32System
import com.davils.knot.platform.OperatingSystem
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding

@DavilsPlatformBinding
internal object NativePlatforms {
    fun current(): SystemPlatform = of(OperatingSystem.resolve(System.getProperty("os.name")))

    @Suppress("MissingUseCall")
    fun of(system: OperatingSystem?): SystemPlatform = when (system) {
        OperatingSystem.MacOs -> MacosPlatform(CocoaSystem())
        OperatingSystem.Windows -> WindowsPlatform(Win32System())
        OperatingSystem.Linux -> linux()
        OperatingSystem.Wasm, null -> DetectorPlatform
    }

    private fun linux(): SystemPlatform = LinuxPlatform(
        system = TimerFdSystem(),
        environment = System::getenv,
        connector = DbusConnectors.descriptors(),
        processId = ProcessHandle.current().pid(),
    )
}
