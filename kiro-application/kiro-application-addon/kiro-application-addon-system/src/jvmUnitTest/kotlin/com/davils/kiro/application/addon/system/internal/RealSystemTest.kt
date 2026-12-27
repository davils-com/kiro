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

import com.davils.kiro.application.addon.system.InhibitReason
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.platform.foreign.dbus.DbusConnectors
import com.davils.kiro.platform.foreign.linux.TimerFdSystem
import com.davils.kiro.platform.foreign.macos.CocoaSystem
import com.davils.kiro.platform.foreign.windows.Win32System
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlin.time.Duration.Companion.minutes

private const val TRUE: String = "true"

private val name: String = System.getProperty("os.name")

private val isAllowed: Boolean = System.getenv("KIRO_SYSTEM_TESTS") == TRUE || System.getenv("GITHUB_ACTIONS") == TRUE

private suspend fun opened(
    platform: SystemPlatform,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    check: suspend (PlatformSource) -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    val source = platform.open(RecordingSink(), scope, "kiro-test")
    try {
        check(source)
    } finally {
        source.close()
        scope.cancel()
    }
}

@Suppress("MissingUseCall")
private fun macos(): SystemPlatform = MacosPlatform(CocoaSystem(isNativeAllowed = true, timeout = 1.minutes))

private suspend fun held(source: PlatformSource) {
    val held = source.inhibit(Inhibition.Idle, InhibitReason("kiro.test"))
    held.shouldNotBeNull()
    held.close()
}

class RealSystemTest : FunSpec({
    test("macOS tells its power, its session, its clock and its network and keeps itself awake")
        .config(enabled = isAllowed && name.startsWith("Mac")) {
            opened(macos()) { source ->
                source.capabilities shouldContain SystemCapability.SuspendEvents
                source.capabilities shouldContain SystemCapability.NetworkEvents
                source.capabilities shouldContain SystemCapability.InhibitSleep
                source.zone.shouldNotBeNull()
                held(source)
            }
        }

    test("Windows tells its session, its sleep and its network and keeps itself awake")
        .config(enabled = isAllowed && name.startsWith("Windows")) {
            opened(WindowsPlatform(Win32System(isNativeAllowed = true, timeout = 1.minutes))) { source ->
                source.capabilities shouldContain SystemCapability.SuspendEvents
                source.capabilities shouldContain SystemCapability.ShutdownEvents
                held(source)
            }
        }

    test("Linux tells the jumps of its clock and what its system bus offers")
        .config(enabled = isAllowed && name.startsWith("Linux")) {
            val platform = LinuxPlatform(
                system = TimerFdSystem(isNativeAllowed = true),
                environment = System::getenv,
                connector = DbusConnectors.descriptors(isNativeAllowed = true),
                processId = ProcessHandle.current().pid(),
            )
            opened(platform) { source -> source.capabilities shouldContain SystemCapability.ClockEvents }
        }
})
