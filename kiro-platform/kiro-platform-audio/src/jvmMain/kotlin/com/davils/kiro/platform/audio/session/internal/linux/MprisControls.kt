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

package com.davils.kiro.platform.audio.session.internal.linux

import com.davils.katalog.files.Disk
import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.MediaControls
import com.davils.kiro.platform.audio.session.SessionApp
import com.davils.kiro.platform.audio.session.SessionState
import com.davils.kiro.platform.audio.session.internal.DisplayControls
import com.davils.kiro.platform.foreign.dbus.DbusAddress
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class MprisControls(
    private val environment: (String) -> String? = System::getenv,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val timeout: Duration = 5.seconds,
    private val pauses: List<Duration> = usualPauses,
) : MediaControls {
    override suspend fun present(
        app: SessionApp,
        states: Flow<SessionState>,
        onCommand: (MediaCommand) -> Unit,
    ): Boolean = coroutineScope {
        val controls = DisplayControls(dispatcher) { _, clock, command ->
            val properties = MprisProperties(app = app, clock = clock)
            val commands = MprisCommands(clock = clock, properties = properties)
            val session = MprisSession(
                scope = this,
                name = nameOf(app),
                pauses = pauses,
                connect = ::connected,
                serve = { bus ->
                    MprisService(connection = bus, properties = properties, commands = commands, onCommand = command)
                },
            )
            val display = MprisDisplay(
                session = session,
                clock = clock,
                properties = properties,
                covers = MprisCovers(Disk(dispatcher)),
            )
            display.takeIf { session.start() }
        }
        controls.present(app = app, states = states, onCommand = onCommand)
    }

    private suspend fun connected(): DbusConnection? = DbusAddress.of(environment)?.let { path ->
        DbusConnection.open(path = path, dispatcher = dispatcher, timeout = timeout)
    }

    private fun nameOf(app: SessionApp): String =
        "${Mpris.ROOT}.${app.id}.instance${ProcessHandle.current().pid()}_${count.incrementAndGet()}"

    private companion object {
        val count: AtomicInteger = AtomicInteger()
        val usualPauses: List<Duration> = listOf(1.seconds, 2.seconds, 4.seconds, 8.seconds, 16.seconds)
    }
}
