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

import com.davils.kiro.application.addon.autostart.UnsupportedReason
import com.davils.kiro.platform.foreign.windows.PackageIdentity
import com.davils.kiro.platform.foreign.windows.Registry
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class WindowsPlatform(
    private val registry: Registry?,
    private val packages: PackageIdentity,
    override val inspection: LauncherInspection,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AutostartPlatform {
    override suspend fun entryOf(placement: Placement): Entry {
        val found = registry
        val launcher = placement.launcher
        val isPackaged = found?.let { _ -> withContext(dispatcher) { packages.isPackaged() } }
        val reason = UnsupportedReason.NativeAccess.takeIf { found == null }
            ?: UnsupportedReason.Package.takeIf { isPackaged != false }
            ?: UnsupportedReason.NoLauncher.takeIf { launcher == null }
        if (reason != null || found == null || launcher == null) {
            return UnsupportedEntry(reason ?: UnsupportedReason.NoLauncher)
        }
        return RunKeyEntry(registry = found, name = placement.appId, launcher = launcher, dispatcher = dispatcher)
    }

    override fun toString(): String = "WindowsPlatform"
}
