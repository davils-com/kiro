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

import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.platform.foreign.macos.NotificationCenter
import com.davils.kore.core.annotation.DavilsInternal

internal enum class MacosNotification(
    val center: NotificationCenter,
    val notification: String,
    val capability: SystemCapability,
) {
    Locked(NotificationCenter.Distributed, "com.apple.screenIsLocked", SystemCapability.LockEvents),
    Unlocked(NotificationCenter.Distributed, "com.apple.screenIsUnlocked", SystemCapability.LockEvents),
    Resigned(
        NotificationCenter.Workspace,
        "NSWorkspaceSessionDidResignActiveNotification",
        SystemCapability.SessionEvents,
    ),
    Became(
        NotificationCenter.Workspace,
        "NSWorkspaceSessionDidBecomeActiveNotification",
        SystemCapability.SessionEvents,
    ),
    PowerOff(NotificationCenter.Workspace, "NSWorkspaceWillPowerOffNotification", SystemCapability.ShutdownEvents),
    Clock(NotificationCenter.Default, "NSSystemClockDidChangeNotification", SystemCapability.ClockEvents),
    Zone(NotificationCenter.Default, "NSSystemTimeZoneDidChangeNotification", SystemCapability.TimeZoneEvents),
    ZoneDistributed(
        NotificationCenter.Distributed,
        "NSSystemTimeZoneDidChangeDistributedNotification",
        SystemCapability.TimeZoneEvents,
    ),
    Locale(NotificationCenter.Default, "NSCurrentLocaleDidChangeNotification", SystemCapability.LocaleEvents),
    Languages(
        NotificationCenter.Distributed,
        "AppleLanguagePreferencesChangedNotification",
        SystemCapability.LocaleEvents,
    ),
}
