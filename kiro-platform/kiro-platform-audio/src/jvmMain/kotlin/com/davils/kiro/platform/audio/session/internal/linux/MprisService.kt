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

import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.internal.linux.MprisValue.Companion.write
import com.davils.kiro.platform.foreign.dbus.DbusCall
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class MprisService(
    private val connection: DbusConnection,
    private val properties: MprisProperties,
    private val commands: MprisCommands,
    private val onCommand: (MediaCommand) -> Unit,
) {
    private val reads: Map<String, (DbusMessage) -> MprisAnswer> = mapOf(
        "Get" to ::read,
        "GetAll" to ::readAll,
        "Set" to { MprisAnswer(refusal = "org.freedesktop.DBus.Error.PropertyReadOnly") },
    )

    private val interfaces: Map<String, (DbusMessage) -> MprisAnswer?> = mapOf(
        Mpris.PLAYER to ::commanded,
        Mpris.ROOT to { call -> done.takeIf { call.member in quiet } },
        Mpris.PROPERTIES to { call -> reads[call.member]?.invoke(call) },
        Mpris.INTROSPECTABLE to { call -> described().takeIf { call.member == "Introspect" } },
        Mpris.PEER to { call -> done.takeIf { call.member == "Ping" } },
    )

    suspend fun start(scope: CoroutineScope, name: String, onLost: () -> Unit): Boolean {
        connection.listen(
            scope = scope,
            onCall = { call -> hear(scope, call) },
            onClosed = onLost,
            onSignal = DbusMessage::closeFds,
        )
        if (connection.call(bus(member = "Hello")) == null) return false
        val request = bus(member = "RequestName", signature = "su") {
            string(name)
            int(DO_NOT_QUEUE)
        }
        return connection.call(request)?.run { reader().int() } == OWNER
    }

    private fun hear(scope: CoroutineScope, call: DbusMessage): Boolean {
        val isHere = call.path == Mpris.PATH || call.interfaceName == Mpris.PEER
        val answered = isolated { interfaces[call.interfaceName]?.takeIf { isHere }?.invoke(call) }
        val answer = answered.getOrDefault(invalid) ?: return false
        call.closeFds()
        val _ = scope.launch { answer.send(connection = connection, call = call) }
        return true
    }

    private fun described(): MprisAnswer = MprisAnswer(signature = "s") { string(MprisDescription.of(properties)) }

    private fun commanded(call: DbusMessage): MprisAnswer? {
        if (!commands.isKnown(call)) return null
        commands.of(call)?.let(onCommand)
        return done
    }

    private fun read(call: DbusMessage): MprisAnswer {
        val reader = call.reader()
        val found = properties.of(reader.string())?.get(reader.string())
        val value = found ?: return MprisAnswer(refusal = "org.freedesktop.DBus.Error.UnknownProperty")
        return MprisAnswer(signature = "v") { value.writeTo(this) }
    }

    private fun readAll(call: DbusMessage): MprisAnswer {
        val found = properties.of(call.reader().string()) ?: return invalid
        return MprisAnswer(signature = "a{sv}") { write(found) }
    }

    private fun bus(member: String, signature: String = "", write: DbusWriter.() -> Unit = {}): DbusCall = DbusCall(
        destination = Mpris.BUS,
        path = Mpris.BUS_PATH,
        interfaceName = Mpris.BUS,
        member = member,
        signature = signature,
        write = write,
    )

    private companion object {
        const val DO_NOT_QUEUE: Int = 4
        const val OWNER: Int = 1
        val quiet: Set<String> = setOf("Raise", "Quit")
        val done: MprisAnswer = MprisAnswer()
        val invalid: MprisAnswer = MprisAnswer(refusal = "org.freedesktop.DBus.Error.InvalidArgs")
    }
}
