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

package com.davils.kiro.ui.window.notification.linux.internal

import com.davils.kiro.platform.foreign.dbus.DbusCall
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kiro.ui.window.notification.NotificationCapabilities
import com.davils.kiro.ui.window.notification.NotificationHost
import com.davils.kiro.ui.window.notification.NotificationIdentity
import com.davils.kiro.ui.window.notification.NotificationPermission
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CoroutineScope
import java.util.concurrent.ConcurrentHashMap

private const val BUS: String = "org.freedesktop.DBus"

private const val BUS_PATH: String = "/org/freedesktop/DBus"

private const val SERVICE: String = "org.freedesktop.Notifications"

private const val SERVICE_PATH: String = "/org/freedesktop/Notifications"

private const val RULE: String = "type='signal',sender='$SERVICE',interface='$SERVICE',path='$SERVICE_PATH'"

private val entities: Map<Char, String> = mapOf('&' to "&amp;", '<' to "&lt;", '>' to "&gt;")

private const val DEFAULT: String = "default"

private const val SERVER_DECIDES: Int = -1

internal class FreedesktopHost(
    private val connection: DbusConnection,
    private val identity: NotificationIdentity,
    private val onSignal: (NotificationSignal) -> Unit,
) : NotificationHost {
    private val shown: MutableMap<String, SentBubble> = ConcurrentHashMap()

    @Volatile
    private var offered: Set<String> = emptySet()

    private val hasActions: Boolean get() = "actions" in offered

    override val capabilities: NotificationCapabilities
        get() = NotificationCapabilities(hasButtons = hasActions, isReplacing = true, isResponsive = hasActions)

    suspend fun start(scope: CoroutineScope): Boolean {
        connection.listen(scope, ::receive)
        val greeted = connection.call(bus(member = "Hello"))
        val matched = connection.call(bus(member = "AddMatch", signature = "s") { string(RULE) })
        val answer = connection.call(service(member = "GetCapabilities"))
        val found = attempted { answer?.run { reader().strings() } }
        val names = found.getOrNull()
        offered = names.orEmpty().toSet()
        val isStarted = greeted != null && matched != null && names != null
        if (!isStarted) connection.close()
        return isStarted
    }

    override suspend fun permission(): NotificationPermission = NotificationPermission.Granted

    override suspend fun requestPermission(): NotificationPermission = NotificationPermission.Granted

    override suspend fun show(spec: NotificationSpec): Boolean {
        val replaced = shown[spec.id]?.number ?: 0
        val call = service(member = "Notify", signature = "susssasa{sv}i") { write(spec, replaced) }
        val reply = connection.call(call)
        val number = attempted { reply?.run { reader().int() } }
        val sent = number.getOrNull() ?: return false
        shown[spec.id] = SentBubble(
            number = sent,
            owner = reply?.sender.orEmpty(),
            buttons = spec.buttons.map { button -> button.id },
        )
        return true
    }

    override suspend fun withdraw(id: String) {
        val bubble = shown.remove(id) ?: return
        val _ = connection.call(service(member = "CloseNotification", signature = "u") { int(bubble.number) })
    }

    override suspend fun close() {
        connection.close()
    }

    override fun toString(): String = "FreedesktopHost"

    private fun DbusWriter.write(spec: NotificationSpec, replaced: Int) {
        string(identity.name)
        int(replaced)
        string("")
        string(spec.title)
        string(bodyOf(spec.message))
        strings(actionsOf(spec))
        dictionary(hintsOf(spec))
        int(SERVER_DECIDES)
    }

    private fun bodyOf(message: String): String {
        if ("body-markup" !in offered) return message
        val escaped = message.map { character -> entities[character] ?: "$character" }
        return escaped.joinToString(separator = "")
    }

    private fun actionsOf(spec: NotificationSpec): List<String> {
        if (!hasActions) return emptyList()
        val buttons = spec.buttons.flatMapIndexed { index, button -> listOf("$index", button.label) }
        return listOf(DEFAULT, "") + buttons
    }

    private fun hintsOf(spec: NotificationSpec): Map<String, Pair<String, DbusWriter.() -> Unit>> = mapOf(
        "urgency" to ("y" to { byte(levelOf(spec.urgency)) }),
        "desktop-entry" to ("s" to { string(identity.applicationId) }),
        "suppress-sound" to ("b" to { boolean(spec.isSilent) }),
    )

    private fun receive(message: DbusMessage) {
        if (message.interfaceName != SERVICE) return
        val reader = message.reader()
        val number = reader.int()
        val bubbles = shown.filterValues { bubble -> isFrom(bubble, number, message.sender) }
        val found = bubbles.entries.firstOrNull() ?: return
        when (message.member) {
            "ActionInvoked" -> signalOf(id = found.key, action = reader.string(), bubble = found.value)?.let(onSignal)
            "NotificationClosed" -> closed(found.key, found.value)
        }
    }

    private fun closed(id: String, bubble: SentBubble) {
        if (shown.remove(id, bubble)) onSignal(NotificationSignal.Closed(id))
    }

    private fun signalOf(id: String, action: String, bubble: SentBubble): NotificationSignal? {
        if (action == DEFAULT) return NotificationSignal.Activated(id)
        val button = action.toIntOrNull()?.let(bubble.buttons::getOrNull)
        return button?.let { pressed -> NotificationSignal.Pressed(id = id, button = pressed) }
    }

    private fun bus(member: String, signature: String = "", write: DbusWriter.() -> Unit = {}): DbusCall = DbusCall(
        destination = BUS,
        path = BUS_PATH,
        interfaceName = BUS,
        member = member,
        signature = signature,
        write = write,
    )

    private fun service(member: String, signature: String = "", write: DbusWriter.() -> Unit = {}): DbusCall = DbusCall(
        destination = SERVICE,
        path = SERVICE_PATH,
        interfaceName = SERVICE,
        member = member,
        signature = signature,
        write = write,
    )
}

private fun isFrom(bubble: SentBubble, number: Int, owner: String?): Boolean =
    bubble.number == number && bubble.owner == owner

private fun levelOf(urgency: NotificationUrgency): Int = when (urgency) {
    NotificationUrgency.Low -> 0
    NotificationUrgency.Normal -> 1
    NotificationUrgency.Critical -> 2
}
