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

import com.davils.kiro.platform.foreign.dbus.DbusCall
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted

internal object Buses {
    const val BUS: String = "org.freedesktop.DBus"

    const val PROPERTIES: String = "org.freedesktop.DBus.Properties"

    fun bus(member: String, signature: String = "", write: DbusWriter.() -> Unit = {}): DbusCall = DbusCall(
        destination = BUS,
        path = "/org/freedesktop/DBus",
        interfaceName = BUS,
        member = member,
        signature = signature,
        write = write,
    )

    fun matching(rule: String): DbusCall = bus(member = "AddMatch", signature = "s") { string(rule) }

    suspend fun ownerOf(connection: DbusConnection, name: String): String? {
        val reply = connection.call(bus(member = "GetNameOwner", signature = "s") { string(name) }) ?: return null
        return read(reply) { reader().string() }
    }

    suspend fun property(connection: DbusConnection, place: BusPlace, name: String): Any? {
        val call = DbusCall(
            destination = place.service,
            path = place.path,
            interfaceName = PROPERTIES,
            member = "Get",
            signature = "ss",
        ) {
            string(place.interfaceName)
            string(name)
        }
        val reply = connection.call(call) ?: return null
        return read(reply) { reader().value() }
    }

    suspend fun properties(connection: DbusConnection, place: BusPlace): Map<String, Any?>? {
        val call = DbusCall(
            destination = place.service,
            path = place.path,
            interfaceName = PROPERTIES,
            member = "GetAll",
            signature = "s",
        ) { string(place.interfaceName) }
        val reply = connection.call(call) ?: return null
        return read(reply) { reader().variants() }
    }

    suspend fun <T> read(message: DbusMessage, block: DbusMessage.() -> T): T? {
        val read = attempted { message.block() }
        return read.getOrNull()
    }
}
