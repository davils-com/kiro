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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.katalog.files.FilePath
import com.davils.kiro.platform.foreign.dbus.DbusCall
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration

private const val BUS: String = "org.freedesktop.DBus"

private const val PORTAL: String = "org.freedesktop.portal.Desktop"

private const val PORTAL_PATH: String = "/org/freedesktop/portal/desktop"

private const val BACKGROUND: String = "org.freedesktop.portal.Background"

private const val REQUEST: String = "org.freedesktop.portal.Request"

private const val RESPONSE: String = "Response"

private const val INBOX: Int = 16

private const val MATCH: String = "type='signal',sender='$PORTAL',interface='$REQUEST',member='$RESPONSE'"

private val absences: Set<String> = setOf(
    "org.freedesktop.DBus.Error.ServiceUnknown",
    "org.freedesktop.DBus.Error.NameHasNoOwner",
    "org.freedesktop.DBus.Error.UnknownInterface",
    "org.freedesktop.DBus.Error.UnknownMethod",
)

internal class BackgroundPortal(
    private val bus: FilePath,
    private val dispatcher: CoroutineDispatcher,
    private val busTimeout: Duration,
    private val responseTimeout: Duration,
) {
    private val tokens: AtomicInteger = AtomicInteger(0)

    suspend fun request(isAutostart: Boolean, commandline: List<String>, reason: String?): PortalAnswer? {
        val connection = DbusConnection.open(path = bus, dispatcher = dispatcher, timeout = busTimeout) ?: return null
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        val signals = Channel<DbusMessage>(INBOX)
        try {
            connection.listen(scope) { message ->
                if (!signals.trySend(message).isSuccess) message.closeFds()
            }
            val request = Request(isAutostart = isAutostart, commandline = commandline, reason = reason)
            return asked(connection = connection, signals = signals, request = request)
        } finally {
            connection.close()
            val _ = signals.close()
            scope.cancel()
        }
    }

    override fun toString(): String = "BackgroundPortal"

    private suspend fun asked(
        connection: DbusConnection,
        signals: Channel<DbusMessage>,
        request: Request,
    ): PortalAnswer? {
        val hello = connection.call(bus(member = "Hello"))
        val unique = hello?.let { found -> read(found) { reader().string() } } ?: return null
        val token = "kiro_autostart_${tokens.incrementAndGet()}"
        val expected = "$PORTAL_PATH/request/${unique.removePrefix(":").replace(oldChar = '.', newChar = '_')}/$token"
        val matched = connection.call(bus(member = "AddMatch", signature = "s") { string(MATCH) })
        val reply = matched?.let { _ -> connection.answer(requesting(request, token)) }
        val accepted = reply?.takeIf { found -> found.type == DbusMessage.REPLY }
        val answer = accepted?.let { found -> answered(signals = signals, reply = found, expected = expected) }
        return PortalAnswer.Missing.takeIf { reply?.errorName in absences } ?: answer
    }

    private suspend fun answered(signals: Channel<DbusMessage>, reply: DbusMessage, expected: String): PortalAnswer? {
        val handle = read(reply) { reader().string() }
        val portal = reply.sender
        if (handle == null || portal == null) return null
        val paths = setOf(handle, expected)
        return withTimeoutOrNull(responseTimeout) { awaited(signals = signals, paths = paths, portal = portal) }
    }

    private suspend fun awaited(signals: Channel<DbusMessage>, paths: Set<String>, portal: String): PortalAnswer? {
        for (message in signals) {
            val isAnswer = message.sender == portal && message.path in paths && message.member == RESPONSE
            val answer = answerOf(message).takeIf { isAnswer && message.interfaceName == REQUEST }
            message.closeFds()
            if (answer != null) return answer
        }
        return null
    }

    private suspend fun answerOf(message: DbusMessage): PortalAnswer? = read(message) {
        val reader = reader()
        val response = reader.int()
        val results = reader.variants()
        PortalAnswer(response = response, isAutostart = results["autostart"] as? Boolean)
    }

    private fun requesting(request: Request, token: String): DbusCall = DbusCall(
        destination = PORTAL,
        path = PORTAL_PATH,
        interfaceName = BACKGROUND,
        member = "RequestBackground",
        signature = "sa{sv}",
    ) {
        string("")
        val options = buildMap<String, Pair<String, DbusWriter.() -> Unit>> {
            this["handle_token"] = "s" to { string(token) }
            this["autostart"] = "b" to { boolean(request.isAutostart) }
            this["commandline"] = "as" to { strings(request.commandline) }
            this["dbus-activatable"] = "b" to { boolean(false) }
            request.reason?.let { text -> this["reason"] = "s" to { string(text) } }
        }
        dictionary(options)
    }

    private fun bus(member: String, signature: String = "", write: DbusWriter.() -> Unit = {}): DbusCall = DbusCall(
        destination = BUS,
        path = "/org/freedesktop/DBus",
        interfaceName = BUS,
        member = member,
        signature = signature,
        write = write,
    )

    private suspend fun <T> read(message: DbusMessage, block: DbusMessage.() -> T): T? =
        attempted { message.block() }.getOrNull()

    private class Request(val isAutostart: Boolean, val commandline: List<String>, val reason: String?)
}
