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

import com.davils.kiro.application.addon.autostart.Limits
import com.davils.kiro.application.addon.autostart.UnsupportedReason
import com.davils.kiro.platform.foreign.dbus.DbusAddress
import com.davils.kiro.platform.foreign.linux.Flatpak
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlin.time.Duration

private const val FLATPAK_ID: String = "FLATPAK_ID"

private const val EXTENSION: String = ".desktop"

internal class LinuxPlatform(
    private val environment: (String) -> String?,
    override val inspection: LauncherInspection,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val responseTimeout: Duration = Limits.PORTAL_TIMEOUT,
) : AutostartPlatform {
    override suspend fun entryOf(placement: Placement): Entry {
        val isSandboxed = environment(FLATPAK_ID)?.let(Flatpak::isValid) == true
        if (isSandboxed) return portalOf(placement)
        return desktopOf(placement)
    }

    override fun toString(): String = "LinuxPlatform"

    private fun desktopOf(placement: Placement): Entry {
        val launcher = placement.launcher
        val reason = UnsupportedReason.NoLauncher.takeIf { launcher == null }
            ?: UnsupportedReason.NoMount.takeUnless { placement.hasMount }
        if (reason != null || launcher == null) return UnsupportedEntry(reason ?: UnsupportedReason.NoLauncher)
        return FileEntry(
            files = placement.files,
            name = "${placement.appId}$EXTENSION",
            launcher = launcher,
            content = DesktopEntries.render(name = placement.name, launcher = launcher),
            isTurnedOff = DesktopEntries::isTurnedOff,
        )
    }

    private fun portalOf(placement: Placement): Entry {
        val launcher = placement.launcher
        val bus = DbusAddress.of(environment)
        if (launcher == null || bus == null) {
            val reason = UnsupportedReason.NoLauncher.takeIf { launcher == null } ?: UnsupportedReason.NoSessionBus
            return UnsupportedEntry(reason)
        }
        val portal = BackgroundPortal(
            bus = bus,
            dispatcher = dispatcher,
            busTimeout = Limits.BUS_TIMEOUT,
            responseTimeout = responseTimeout,
        )
        return PortalEntry(
            portal = portal,
            marker = PortalMarker(placement.files),
            launcher = launcher,
            reason = placement.reason,
        )
    }
}
