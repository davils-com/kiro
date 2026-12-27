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

import com.davils.kiro.platform.foreign.dbus.DbusBus
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kiro.platform.foreign.linux.FakeLinuxSystem
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val SANDBOX: String = "FLATPAK_ID"

private const val PROCESS: Long = 31

private const val WORDS: Int = 4

internal class LinuxBuses(
    val bus: FakeBus = FakeBus(),
    sandbox: String? = null,
    sessionId: String? = null,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val timeout: Duration = 3.seconds,
) : AutoCloseable {
    private val variables: Map<String, String?> = mapOf(SANDBOX to sandbox, "XDG_SESSION_ID" to sessionId)
    val scope: CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)
    val system: DbusMock = DbusMock(bus = DbusBus.System, isPassingFds = true) { call -> bus.answer(this, call) }
    val session: DbusMock = DbusMock(bus = DbusBus.Session) { call -> bus.answer(this, call) }
    val clock: FakeLinuxSystem = FakeLinuxSystem()
    val sink: RecordingSink = RecordingSink(isReleasing = false)

    suspend fun open(): PlatformSource {
        session.start(scope)
        val platform = LinuxPlatform(
            system = clock,
            environment = { name -> session.environment(name) ?: variables[name] },
            connector = system.connector(scope),
            processId = PROCESS,
            timeout = timeout,
            firstWait = 50.milliseconds,
        )
        return platform.open(sink, scope, "plant")
    }

    fun inhibits(): List<List<String>> = system.callsOf("Inhibit").map { call ->
        val reader = call.reader()
        List(WORDS) { reader.string() }
    }

    override fun close() {
        system.close()
        session.close()
        scope.cancel()
    }

    override fun toString(): String = "LinuxBuses"
}
