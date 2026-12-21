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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.katalog.files.Disk
import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.macos.ServiceManagement
import com.davils.kiro.platform.foreign.windows.WindowsPackageIdentity
import com.davils.kiro.platform.foreign.windows.WindowsRegistry
import com.davils.knot.platform.OperatingSystem
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

@DavilsPlatformBinding
internal object NativePlatforms {
    fun current(dispatcher: CoroutineDispatcher = Dispatchers.IO): AutostartPlatform =
        of(system = OperatingSystem.resolve(System.getProperty("os.name")), dispatcher = dispatcher)

    private fun of(system: OperatingSystem?, dispatcher: CoroutineDispatcher): AutostartPlatform {
        val inspection = DiskInspection(Disk(dispatcher))
        return when (system) {
            OperatingSystem.MacOs -> MacosPlatform(items = ServiceManagement(), inspection = inspection)
            OperatingSystem.Windows -> windows(inspection)
            OperatingSystem.Linux -> LinuxPlatform(environment = System::getenv, inspection = inspection)
            OperatingSystem.Wasm, null -> UnknownPlatform
        }
    }

    private fun windows(inspection: LauncherInspection): AutostartPlatform = WindowsPlatform(
        registry = WindowsRegistry.takeIf { _ -> Foreign.isAllowed },
        packages = WindowsPackageIdentity(),
        inspection = inspection,
    )
}
