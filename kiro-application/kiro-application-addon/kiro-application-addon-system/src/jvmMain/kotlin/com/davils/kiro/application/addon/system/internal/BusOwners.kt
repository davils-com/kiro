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

import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kore.core.annotation.DavilsInternal
import java.util.concurrent.ConcurrentHashMap

private const val CHANGED: String = "NameOwnerChanged"

internal class BusOwners {
    private val owners: MutableMap<String, String> = ConcurrentHashMap()

    suspend fun follow(connection: DbusConnection, place: BusPlace) {
        val _ = connection.call(Buses.matching(ruleOf(place)))
        Buses.ownerOf(connection, place.service)?.let { owner -> val _ = owners.putIfAbsent(place.service, owner) }
    }

    fun isOwned(place: BusPlace): Boolean = place.service in owners

    fun isOwner(place: BusPlace, sender: String?): Boolean = sender != null && owners[place.service] == sender

    fun isChange(message: DbusMessage): Boolean = message.sender == Buses.BUS && message.member == CHANGED

    fun arrived(message: DbusMessage): BusPlace? {
        val reader = message.reader()
        val service = reader.string()
        val _ = reader.string()
        val owner = reader.string()
        val place = BusPlace.Watched.firstOrNull { found -> found.service == service } ?: return null
        if (owner.isNotEmpty()) owners[service] = owner
        if (owner.isEmpty()) owners.remove(service)
        return place.takeIf { owner.isNotEmpty() }
    }

    override fun toString(): String = "BusOwners(${owners.size})"

    private fun ruleOf(place: BusPlace): String =
        "type='signal',sender='${Buses.BUS}',interface='${Buses.BUS}',member='$CHANGED',arg0='${place.service}'"
}
