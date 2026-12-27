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

package com.davils.kiro.platform.audio.fixture

import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.SessionApp
import com.davils.kiro.platform.audio.session.SessionState
import com.davils.kiro.platform.audio.session.internal.linux.Mpris
import com.davils.kiro.platform.audio.session.internal.linux.MprisControls
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal class FakeSessionBus(state: SessionState, private val answer: Int? = 1) {
    val commands: MutableList<MediaCommand> = CopyOnWriteArrayList()
    val states: MutableStateFlow<SessionState> = MutableStateFlow(state)
    val outcomes: MutableList<Boolean> = CopyOnWriteArrayList()

    @Volatile
    var isGone: Boolean = false

    private val bus: DbusMock = DbusMock { call -> answered(call) }

    val names: List<String> get() = bus.callsOf("RequestName").map { call -> call.reader().string() }

    suspend fun serve(test: suspend FakeSessionBus.() -> Unit) {
        coroutineScope {
            bus.use { serving ->
                serving.start(this)
                val environment = { name: String -> serving.environment(name).takeUnless { isGone } }
                val controls = MprisControls(environment = environment, pauses = pauses)
                val session = launch { outcomes += controls.present(App, states) { command -> commands += command } }
                try {
                    test()
                } finally {
                    withContext(NonCancellable) { session.cancelAndJoin() }
                }
            }
        }
    }

    fun drop() {
        bus.send(ByteArray(DbusMessage.PREFIX))
    }

    fun signals(member: String): List<DbusMessage> = bus.signals.filter { signal -> signal.member == member }

    suspend fun call(
        interfaceName: String,
        member: String,
        path: String = Mpris.PATH,
        write: DbusWriter.() -> Unit = {},
    ): DbusMessage? = bus.call(path = path, interfaceName = interfaceName, member = member, write = write)

    suspend fun player(member: String, write: DbusWriter.() -> Unit = {}): DbusMessage? =
        call(interfaceName = Mpris.PLAYER, member = member, write = write)

    suspend fun properties(interfaceName: String = Mpris.PLAYER): Map<String, Any?> {
        val answer = call(interfaceName = Mpris.PROPERTIES, member = "GetAll") { string(interfaceName) }
        return answer?.run { reader().variants() }.orEmpty()
    }

    private fun DbusMock.answered(call: DbusMessage) {
        when (call.member) {
            "Hello" -> reply(call) { string(":1.7") }
            "RequestName" -> answer?.let { found -> reply(call) { int(found) } } ?: refuse(call)
        }
    }

    companion object {
        private val pauses: List<Duration> = List(100) { 20.milliseconds }
        val App: SessionApp = SessionApp(id = "kiro", name = "Kiro")
    }
}
