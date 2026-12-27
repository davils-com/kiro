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

package com.davils.kiro.application.addon.autostart.fixture

import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kore.core.annotation.DavilsInternal
import java.util.concurrent.CopyOnWriteArrayList

private const val UNIQUE: String = ":1.7"

private const val REQUEST: String = "org.freedesktop.portal.Request"

internal class FakePortal {
    private val asked: MutableList<Map<String, Any?>> = CopyOnWriteArrayList()

    @Volatile
    var response: Int = 0

    @Volatile
    var isGranting: Boolean = true

    @Volatile
    var isAnswering: Boolean = true

    @Volatile
    var isLeaving: Boolean = false

    @Volatile
    var isRefusing: Boolean = false

    @Volatile
    var isMissing: Boolean = false

    @Volatile
    var sender: String? = null

    val requests: List<Map<String, Any?>> get() = asked.toList()

    fun answer(bus: DbusMock, call: DbusMessage) {
        val handlers = mapOf<String, () -> Unit>(
            "Hello" to { bus.reply(call) { string(UNIQUE) } },
            "AddMatch" to { bus.reply(call) },
            "RequestBackground" to { requested(bus, call) },
        )
        handlers[call.member]?.invoke()
    }

    override fun toString(): String = "FakePortal(requests=${asked.size})"

    private fun requested(bus: DbusMock, call: DbusMessage) {
        val refusal = "ServiceUnknown".takeIf { isMissing } ?: "Failed".takeIf { isRefusing }
        if (refusal != null) return bus.refuse(call, "org.freedesktop.DBus.Error.$refusal")
        val reader = call.reader()
        val _ = reader.string()
        val options = reader.variants()
        asked += options
        val handle = "/org/freedesktop/portal/desktop/request/1_7/${options["handle_token"]}"
        bus.reply(call) { string(handle) }
        if (isLeaving) bus.close()
        if (!isAnswering || isLeaving) return
        val isAutostart = options["autostart"] == true && isGranting
        sender?.let { other ->
            bus.signal(path = handle, interfaceName = REQUEST, member = "Response", sender = other) { int(0) }
        }
        bus.signal(path = handle, interfaceName = REQUEST, member = "Response") {
            int(response)
            dictionary(mapOf("autostart" to ("b" to { boolean(isAutostart) })))
        }
    }
}
