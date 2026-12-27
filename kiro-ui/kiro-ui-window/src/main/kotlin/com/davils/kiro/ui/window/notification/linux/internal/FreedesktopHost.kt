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
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicReference

private const val BUS: String = "org.freedesktop.DBus"

private const val BUS_PATH: String = "/org/freedesktop/DBus"

private const val SERVICE: String = "org.freedesktop.Notifications"

private const val SERVICE_PATH: String = "/org/freedesktop/Notifications"

private const val RULE: String = "type='signal',sender='$SERVICE',interface='$SERVICE',path='$SERVICE_PATH'"

private val entities: Map<Char, String> = mapOf('&' to "&amp;", '<' to "&lt;", '>' to "&gt;")

private const val DEFAULT: String = "default"

private const val INVOKED: String = "ActionInvoked"

private const val CLOSED: String = "NotificationClosed"

private const val SERVER_DECIDES: Int = -1

private const val NULL: Char = '\u0000'

internal class FreedesktopHost(
    private val scope: CoroutineScope,
    private val identity: NotificationIdentity,
    private val onSignal: (NotificationSignal) -> Unit,
    private val connect: suspend () -> DbusConnection?,
) : NotificationHost {
    private val opening: Mutex = Mutex()
    private val link: AtomicReference<DbusConnection?> = AtomicReference(null)
    private val shown: SentBubbles = SentBubbles()

    @Volatile
    private var isEnded: Boolean = false

    @Volatile
    private var offered: Set<String> = emptySet()

    private val hasActions: Boolean get() = "actions" in offered

    override val capabilities: NotificationCapabilities
        get() = NotificationCapabilities(hasButtons = hasActions, isReplacing = true, isResponsive = hasActions)

    suspend fun start(): Boolean = connected() != null

    override suspend fun permission(): NotificationPermission = NotificationPermission.Granted

    override suspend fun requestPermission(): NotificationPermission = NotificationPermission.Granted

    override suspend fun show(spec: NotificationSpec): Boolean {
        val connection = connected()
        return connection != null && isSent(connection, spec)
    }

    override suspend fun withdraw(id: String) {
        val bubble = shown.remove(id) ?: return
        val _ = link.get()?.call(closing(bubble.number))
    }

    override suspend fun close() {
        isEnded = true
        link.getAndSet(null)?.close()
    }

    override fun toString(): String = "FreedesktopHost"

    private suspend fun isSent(connection: DbusConnection, spec: NotificationSpec): Boolean {
        val replaced = shown.numberOf(spec.id) ?: 0
        val call = service(member = "Notify", signature = "susssasa{sv}i") { write(spec, replaced) }
        val reply = connection.call(call, onLate = { late -> answeredLate(connection, spec, late) })
        val bubble = reply?.let { answer -> bubbleOf(spec, answer) } ?: return false
        keep(spec, bubble)
        return true
    }

    private fun answeredLate(connection: DbusConnection, spec: NotificationSpec, reply: DbusMessage) {
        val bubble = bubbleOf(spec, reply) ?: return
        if (shown.numberOf(spec.id) != null) return keep(spec, bubble)
        val _ = scope.launch { val _ = connection.call(closing(bubble.number)) }
    }

    private fun keep(spec: NotificationSpec, bubble: SentBubble) {
        shown.keep(id = spec.id, bubble = bubble).forEach { early -> heard(early) }
    }

    private fun bubbleOf(spec: NotificationSpec, reply: DbusMessage): SentBubble? {
        if (reply.type != DbusMessage.REPLY) return null
        val number = isolated { reply.reader().int() }
        val buttons = spec.buttons.map { button -> button.id }
        return number.getOrNull()?.let { sent ->
            SentBubble(number = sent, owner = reply.sender.orEmpty(), buttons = buttons)
        }
    }

    private suspend fun connected(): DbusConnection? = opening.withLock {
        val attach = ::attached.takeUnless { isEnded }
        link.get() ?: attach?.invoke()
    }

    private suspend fun attached(): DbusConnection? {
        val connection = connect() ?: return null
        var isStarted = false
        try {
            isStarted = greeted(connection) && !isEnded
        } finally {
            if (!isStarted) connection.close()
        }
        return connection.takeIf { isStarted }
    }

    private suspend fun greeted(connection: DbusConnection): Boolean {
        link.set(connection)
        connection.listen(scope, onClosed = { lost(connection) }, onSignal = ::receive)
        val greeted = connection.call(bus(member = "Hello"))
        val matched = connection.call(bus(member = "AddMatch", signature = "s") { string(RULE) })
        val answer = connection.call(service(member = "GetCapabilities"))
        val found = attempted { answer?.run { reader().strings() } }
        val names = found.getOrNull()
        offered = names.orEmpty().toSet()
        return greeted != null && matched != null && names != null
    }

    private fun lost(connection: DbusConnection) {
        if (!link.compareAndSet(connection, null)) return
        shown.clear().forEach { id -> onSignal(NotificationSignal.Closed(id)) }
    }

    private fun DbusWriter.write(spec: NotificationSpec, replaced: Int) {
        plain(identity.name)
        int(replaced)
        string("")
        plain(spec.title)
        plain(bodyOf(spec.message))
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
        val buttons = spec.buttons.flatMapIndexed { index, button -> listOf("$index", plainOf(button.label)) }
        return listOf(DEFAULT, "") + buttons
    }

    private fun hintsOf(spec: NotificationSpec): Map<String, Pair<String, DbusWriter.() -> Unit>> = mapOf(
        "urgency" to ("y" to { byte(levelOf(spec.urgency)) }),
        "desktop-entry" to ("s" to { plain(identity.applicationId) }),
        "suppress-sound" to ("b" to { boolean(spec.isSilent) }),
    )

    private fun receive(message: DbusMessage) {
        val name = message.member.takeIf { message.interfaceName == SERVICE } ?: return
        val reader = message.reader()
        val number = reader.int()
        val action = name.takeIf { member -> member == INVOKED }?.let { reader.string() }
        if (action == null && name != CLOSED) return
        val signal = BubbleSignal(number = number, owner = message.sender.orEmpty(), action = action)
        if (shown.expect(signal)) heard(signal)
    }

    private fun heard(signal: BubbleSignal) {
        val [id, bubble] = shown.find(signal) ?: return
        val action = signal.action
        val told = action?.let { name -> signalOf(id = id, action = name, bubble = bubble) }
        if (told != null) onSignal(told)
        if (action == null && shown.remove(id, bubble)) onSignal(NotificationSignal.Closed(id))
    }

    private fun signalOf(id: String, action: String, bubble: SentBubble): NotificationSignal? {
        if (action == DEFAULT) return NotificationSignal.Activated(id)
        val button = action.toIntOrNull()?.let(bubble.buttons::getOrNull)
        return button?.let { pressed -> NotificationSignal.Pressed(id = id, button = pressed) }
    }

    private fun closing(number: Int): DbusCall = service(member = "CloseNotification", signature = "u") { int(number) }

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

private fun plainOf(text: String): String = text.filterNot { character -> character == NULL }

private fun DbusWriter.plain(text: String) {
    string(plainOf(text))
}

private fun levelOf(urgency: NotificationUrgency): Int = when (urgency) {
    NotificationUrgency.Low -> 0
    NotificationUrgency.Normal -> 1
    NotificationUrgency.Critical -> 2
}
