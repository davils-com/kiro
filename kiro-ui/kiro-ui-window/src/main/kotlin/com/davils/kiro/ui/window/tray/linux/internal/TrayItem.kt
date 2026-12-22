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

import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted

private const val UNKNOWN_METHOD: String = "org.freedesktop.DBus.Error.UnknownMethod"

private const val POINT: String = "ii"

internal class TrayItem(
    private val connection: DbusConnection,
    first: TrayContent,
    private val post: (() -> Unit) -> Unit,
) {
    private var content: TrayContent = first
    private val menu: TrayMenu = TrayMenu(connection = connection, first = first.entries, post = post)
    private var properties: Map<String, BusValue> = ItemProperties.of(first, menu.isThere)

    private val own: List<BusMethod> = listOf(
        method(member = "Activate", signature = POINT) { call -> activated(call) },
        method(member = "SecondaryActivate", signature = POINT) { call -> accepted(call) },
        method(member = "ContextMenu", signature = POINT) { call -> accepted(call) },
        method(member = "Scroll", signature = "is") { call -> accepted(call) },
        method(member = "ProvideXdgActivationToken", signature = "s") { call -> accepted(call) },
        standard(interfaceName = BusNames.PROPERTIES, member = "Get", signature = "ss") { call -> found(call) },
        standard(interfaceName = BusNames.PROPERTIES, member = "GetAll", signature = "s") { call -> foundAll(call) },
        standard(interfaceName = BusNames.PROPERTIES, member = "Set", signature = "ssv") { call ->
            refused(call, BusNames.READ_ONLY)
        },
        standard(interfaceName = BusNames.PEER, member = "Ping") { call -> accepted(call) },
        standard(interfaceName = BusNames.INTROSPECTABLE, member = "Introspect") { call -> introspected(call) },
    )

    private val methods: List<BusMethod> = own + menu.methods

    suspend fun update(next: TrayContent) {
        content = next
        menu.update(next.entries)
        val previous = properties
        properties = ItemProperties.of(next, menu.isThere)
        ItemProperties.signalsOf(previous, properties).forEach { signal ->
            val _ = connection.emit(path = BusNames.ITEM_PATH, interfaceName = BusNames.ITEM, member = signal)
        }
    }

    suspend fun answer(call: DbusMessage) {
        val method = methods.firstOrNull { known -> known.isCalledBy(call) }
        if (method == null) return refused(call, UNKNOWN_METHOD)
        if (method.signature != call.signature) return refused(call, BusNames.INVALID_ARGUMENTS)
        val answered = attempted { method.answer(call) }
        if (answered.isFailure) refused(call, BusNames.INVALID_ARGUMENTS)
    }

    override fun toString(): String = "TrayItem($menu)"

    private fun method(member: String, signature: String, answer: suspend (DbusMessage) -> Unit): BusMethod = BusMethod(
        path = BusNames.ITEM_PATH,
        interfaceName = BusNames.ITEM,
        member = member,
        signature = signature,
        answer = answer,
    )

    private fun standard(
        interfaceName: String,
        member: String,
        signature: String = "",
        answer: suspend (DbusMessage) -> Unit,
    ): BusMethod = BusMethod(
        path = null,
        interfaceName = interfaceName,
        member = member,
        signature = signature,
        answer = answer,
    )

    private suspend fun activated(call: DbusMessage) {
        post(content.onAction)
        accepted(call)
    }

    private suspend fun accepted(call: DbusMessage) {
        val _ = connection.reply(call)
    }

    private suspend fun refused(call: DbusMessage, name: String) {
        val _ = connection.refuse(call, name)
    }

    private suspend fun introspected(call: DbusMessage) {
        val _ = connection.reply(call, signature = "s") { string(Introspection.of(call.path)) }
    }

    private suspend fun found(call: DbusMessage) {
        val reader = call.reader()
        val values = valuesOf(path = call.path.orEmpty(), interfaceName = reader.string())
        val value = values[reader.string()] ?: return refused(call, BusNames.UNKNOWN_PROPERTY)
        val _ = connection.reply(call, signature = "v") { value.writeTo(this) }
    }

    private suspend fun foundAll(call: DbusMessage) {
        val values = valuesOf(path = call.path.orEmpty(), interfaceName = call.reader().string())
        val _ = connection.reply(call, signature = "a{sv}") {
            dictionary(values.mapValues { [_, value] -> value.entry })
        }
    }

    private fun valuesOf(path: String, interfaceName: String): Map<String, BusValue> {
        val known = mapOf(
            "${BusNames.ITEM_PATH} ${BusNames.ITEM}" to properties,
            "${BusNames.MENU_PATH} ${BusNames.MENU}" to MenuProperties.values,
        )
        return known["$path $interfaceName"].orEmpty()
    }
}
