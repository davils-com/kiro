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

package com.davils.kiro.platform.foreign.dbus

import com.davils.katalog.files.FilePath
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
private const val REQUEST: String = "org.freedesktop.portal.Request"
private const val RESPONSE: String = "Response"
private const val TOKEN: String = "handle_token"
private const val INBOX: Int = 16
private const val MAX_ANSWER: Int = 16_777_216
private const val MATCH: String = "type='signal',sender='$PORTAL',interface='$REQUEST',member='$RESPONSE'"

private val absences: Set<String> = setOf(
    "org.freedesktop.DBus.Error.ServiceUnknown",
    "org.freedesktop.DBus.Error.NameHasNoOwner",
    "org.freedesktop.DBus.Error.UnknownInterface",
    "org.freedesktop.DBus.Error.UnknownMethod",
)

/**
 * The desktop portal, which asks the person on behalf of an application, inside a sandbox and outside of one.
 *
 * Every request has a connection of its own. Leaving the coroutine closes it, which makes the portal take its dialog
 * away.
 *
 * @param bus where the bus of the session listens.
 * @param dispatcher where the connection blocks.
 * @param busTimeout how long the bus and the portal may take to accept a request.
 * @param responseTimeout how long the person may take, or [Duration.INFINITE].
 * @since 1.0.0
 */
@DavilsInternal
public class DesktopPortal(
    private val bus: FilePath,
    private val dispatcher: CoroutineDispatcher,
    private val busTimeout: Duration,
    private val responseTimeout: Duration,
) {
    private val tokens: AtomicInteger = AtomicInteger(0)

    /**
     * Asks the person and waits for the answer.
     *
     * @param request what to ask for.
     * @return the answer, [PortalResponse.Missing] without a portal for it, [PortalResponse.Lost] when the portal took
     * the request but its answer never arrived whole, or `null` when the bus cannot be reached, the request is refused
     * or the time runs out.
     * @since 1.0.0
     */
    public suspend fun ask(request: PortalRequest): PortalResponse? {
        val opened = DbusConnection.open(path = bus, dispatcher = dispatcher, timeout = busTimeout, limit = MAX_ANSWER)
        val connection = opened ?: return null
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        val signals = Channel<DbusMessage>(INBOX, onUndeliveredElement = DbusMessage::closeFds)
        try {
            val hear = { message: DbusMessage ->
                val isTaken = isResponse(message) && signals.trySend(message).isSuccess
                if (!isTaken) message.closeFds()
            }
            val close = { val _ = signals.close() }
            connection.listen(scope = scope, onClosed = close, onSkipped = hear, onSignal = hear)
            val answer = attempted { asked(connection = connection, signals = signals, request = request) }
            return answer.getOrNull()
        } finally {
            connection.close()
            signals.cancel()
            scope.cancel()
        }
    }

    override fun toString(): String = "DesktopPortal"

    private suspend fun asked(
        connection: DbusConnection,
        signals: Channel<DbusMessage>,
        request: PortalRequest,
    ): PortalResponse? {
        val hello = connection.call(bus(member = "Hello"))
        val unique = hello?.let { found -> read(found) { reader().string() } } ?: return null
        val token = "kiro_${tokens.incrementAndGet()}"
        val expected = "$PORTAL_PATH/request/${unique.removePrefix(":").replace(oldChar = '.', newChar = '_')}/$token"
        val matched = connection.call(bus(member = "AddMatch", signature = "s") { string(MATCH) })
        val reply = matched?.let { _ -> connection.answer(callOf(request = request, token = token)) }
        val accepted = reply?.takeIf { found -> found.type == DbusMessage.REPLY }
        val answer = accepted?.let { found -> answered(signals = signals, reply = found, expected = expected) }
        return PortalResponse.Missing.takeIf { reply?.errorName in absences } ?: answer
    }

    private suspend fun answered(signals: Channel<DbusMessage>, reply: DbusMessage, expected: String): PortalResponse? {
        val handle = read(reply) { reader().string() }
        val portal = reply.sender
        if (handle == null || portal == null) return null
        val paths = setOf(handle, expected)
        return withTimeoutOrNull(responseTimeout) { awaited(signals = signals, paths = paths, portal = portal) }
    }

    private suspend fun awaited(signals: Channel<DbusMessage>, paths: Set<String>, portal: String): PortalResponse {
        for (message in signals) {
            val isAnswer = message.sender == portal && message.path in paths
            val answer = message.takeIf { isAnswer }?.let { found -> responseOf(found) ?: PortalResponse.Lost }
            message.closeFds()
            if (answer != null) return answer
        }
        return PortalResponse.Lost
    }

    private fun isResponse(message: DbusMessage): Boolean =
        message.interfaceName == REQUEST && message.member == RESPONSE

    private suspend fun responseOf(message: DbusMessage): PortalResponse? = read(message) {
        val reader = reader()
        PortalResponse(code = reader.int(), results = reader.variants())
    }

    private fun callOf(request: PortalRequest, token: String): DbusCall = DbusCall(
        destination = PORTAL,
        path = PORTAL_PATH,
        interfaceName = request.interfaceName,
        member = request.member,
        signature = "${request.signature}a{sv}",
    ) {
        request.write(this)
        dictionary(request.options + (TOKEN to ("s" to { string(token) })))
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
}
