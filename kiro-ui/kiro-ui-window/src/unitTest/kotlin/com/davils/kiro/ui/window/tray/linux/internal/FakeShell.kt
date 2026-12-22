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

package com.davils.kiro.ui.window.tray.linux.internal

import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal

internal class FakeShell : AutoCloseable {
    @Volatile
    var owner: String? = ":1.7"

    @Volatile
    var isHosting: Boolean = true

    @Volatile
    var isRefusing: Boolean = false

    val bus: DbusMock = DbusMock { call -> answer(call) }

    val registrations: List<String>
        get() = bus.callsOf("RegisterStatusNotifierItem").map { call ->
            val reader = call.reader()
            reader.string()
        }

    fun changeOwner(next: String?) {
        owner = next
        bus.signal(path = BusNames.BUS_PATH, interfaceName = BusNames.BUS, member = "NameOwnerChanged") {
            string(BusNames.WATCHER)
            string("")
            string(next.orEmpty())
        }
    }

    suspend fun item(member: String, signature: String = "", write: DbusWriter.() -> Unit = {}): DbusMessage? =
        bus.call(
            path = BusNames.ITEM_PATH,
            interfaceName = BusNames.ITEM,
            member = member,
            signature = signature,
            write = write,
        )

    suspend fun menu(member: String, signature: String = "", write: DbusWriter.() -> Unit = {}): DbusMessage? =
        bus.call(
            path = BusNames.MENU_PATH,
            interfaceName = BusNames.MENU,
            member = member,
            signature = signature,
            write = write,
        )

    suspend fun standard(
        path: String,
        interfaceName: String,
        member: String,
        signature: String = "",
        write: DbusWriter.() -> Unit = {},
    ): DbusMessage? = bus.call(
        path = path,
        interfaceName = interfaceName,
        member = member,
        signature = signature,
        write = write,
    )

    override fun close() {
        bus.close()
    }

    private fun DbusMock.answer(call: DbusMessage) {
        when (call.member) {
            "Hello" -> reply(call) { string(":1.42") }
            "AddMatch" -> reply(call)
            "GetNameOwner" -> owner?.let { name -> reply(call) { string(name) } } ?: refuse(call)
            "RegisterStatusNotifierItem" -> registered(call)
            "Get" -> reply(call) { variant("b") { boolean(isHosting) } }
        }
    }

    private fun DbusMock.registered(call: DbusMessage) {
        if (isRefusing) return refuse(call)
        reply(call)
    }
}
