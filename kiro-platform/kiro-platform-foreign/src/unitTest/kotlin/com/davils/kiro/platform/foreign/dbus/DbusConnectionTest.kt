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
import com.davils.katalog.files.PathStyle
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val SERVICE: String = "com.davils.kiro.test"

private const val PATH: String = "/com/davils/kiro/test"

private const val CHANGED: String = "Changed"

private const val UNKNOWN: String = "Unknown"

private const val SILENT: String = "Silent"

private const val QUIET: String = "Quiet"

private const val ENDLESS: Int = 2_000

private val Nowhere: FilePath = FilePath.parse("/nowhere/bus", PathStyle.Posix)

private val Sent: ByteArray = "kiro".encodeToByteArray()

private fun callOf(member: String, signature: String = "", write: DbusWriter.() -> Unit = {}): DbusCall = DbusCall(
    destination = SERVICE,
    path = PATH,
    interfaceName = SERVICE,
    member = member,
    signature = signature,
    write = write,
)

private suspend fun unanswered(
    path: FilePath,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    connector: DbusConnector = DbusConnectors.channel,
): DbusConnection? = DbusConnection.open(
    path = path,
    dispatcher = dispatcher,
    timeout = 50.milliseconds,
    connector = connector,
)

private suspend fun connected(
    timeout: Duration = 5.seconds,
    greeting: String = "OK 1234",
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    test: suspend (DbusMock, DbusConnection?, CoroutineScope) -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    val bus = DbusMock(greeting = greeting) { call ->
        when (call.member) {
            "Echo" -> reply(call) { bytes(call.reader().bytes()) }
            "Refused" -> refuse(call)
        }
    }
    bus.use { open ->
        open.start(scope)
        val path = checkNotNull(DbusAddress.of(open.environment))
        test(open, DbusConnection.open(path = path, dispatcher = dispatcher, timeout = timeout), scope)
    }
    scope.cancel()
}

private fun served(connection: DbusConnection, call: DbusMessage, scope: CoroutineScope): Boolean {
    if (call.member == UNKNOWN) return false
    val _ = scope.launch {
        val isNamed = call.member == "Name" && connection.reply(call, "s") { string("kiro") }
        if (!isNamed) connection.refuse(call, "$SERVICE.No")
    }
    return true
}

private suspend fun stuck(
    transport: StuckTransport,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    test: suspend (Job) -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    val opening = scope.launch {
        val opened = DbusConnection.open(path = Nowhere, dispatcher = dispatcher, timeout = 60.seconds) { transport }
        opened?.close()
    }
    transport.reached.await()
    test(opening)
    scope.cancel()
}

@Suppress("MissingUseCall")
private suspend fun jammed(
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    timeout: Duration = 1.seconds,
    test: suspend (JammedTransport, DbusConnection) -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    val toBus = LinkedBlockingQueue<PipeChunk>()
    val toClient = LinkedBlockingQueue<PipeChunk>()
    DbusMock {}.use { bus ->
        bus.serveOn(scope, PipeTransport(isPassingFds = false, inbox = toBus, outbox = toClient) {})
        val transport = JammedTransport(PipeTransport(isPassingFds = false, inbox = toClient, outbox = toBus) {})
        val opened = DbusConnection.open(path = Nowhere, dispatcher = dispatcher, timeout = timeout) { transport }
        val connection = checkNotNull(opened)
        connection.listen(scope) {}
        test(transport, connection)
    }
    scope.cancel()
}

private fun echoed(
    connection: DbusConnection,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
): Deferred<DbusMessage?> = CoroutineScope(dispatcher).async { connection.call(callOf("Echo")) }

private suspend fun DbusConnection.changed(text: String): Boolean =
    emit(path = PATH, interfaceName = SERVICE, member = CHANGED, signature = "s") { string(text) }

class DbusConnectionTest : FunSpec({
    context("a connection to the bus") {
        test("finds the answer of a call") {
            connected { bus, opened, scope ->
                val connection = checkNotNull(opened)
                connection.listen(scope) {}
                val answer = connection.call(callOf(member = "Echo", signature = "ay") { bytes(Sent) })
                val reader = checkNotNull(answer).reader()
                reader.bytes() shouldBe Sent
                connection.call(callOf("Refused")) shouldBe null
                bus.calls.size shouldBe 2
                bus.callsOf("Echo").size shouldBe 1
                "$bus" shouldBe "DbusMock(calls=2)"
                connection.close()
                connection.call(callOf("Echo")) shouldBe null
            }
        }

        test("hands on a signal") {
            connected { bus, opened, scope ->
                val connection = checkNotNull(opened)
                val heard = CompletableDeferred<DbusMessage>()
                connection.listen(scope) { signal -> heard.complete(signal) }
                bus.signal(path = PATH, interfaceName = SERVICE, member = CHANGED) { string("a") }
                val signal = heard.await()
                signal.member shouldBe CHANGED
                signal.sender shouldNotBe null
                signal.reader().string() shouldBe "a"
                connection.close()
            }
        }

        test("gives up on a service that never answers") {
            connected(timeout = 1.seconds) { _, opened, scope ->
                val connection = checkNotNull(opened)
                connection.listen(scope) {}
                connection.call(callOf(SILENT)) shouldBe null
                connection.close()
            }
        }

        test("goes on after a handler that failed") {
            connected { bus, opened, scope ->
                val connection = checkNotNull(opened)
                val heard = CompletableDeferred<String>()
                connection.listen(scope) { signal -> heard.complete(signal.reader().string()) }
                bus.signal(path = PATH, interfaceName = SERVICE, member = "Empty")
                bus.signal(path = PATH, interfaceName = SERVICE, member = CHANGED) { string("b") }

                withTimeout(5.seconds) { heard.await() } shouldBe "b"
                connection.call(callOf(member = "Echo", signature = "ay") { bytes(Sent) }) shouldNotBe null
                connection.close()
            }
        }

        test("answers, refuses and does not know the calls of others") {
            connected { bus, opened, scope ->
                val connection = checkNotNull(opened)
                connection.listen(scope = scope, onCall = { call -> served(connection, call, scope) }) {}
                val name = checkNotNull(bus.call(path = PATH, interfaceName = SERVICE, member = "Name"))
                val refused = checkNotNull(bus.call(path = PATH, interfaceName = SERVICE, member = "Secret"))
                val unknown = checkNotNull(bus.call(path = PATH, interfaceName = SERVICE, member = UNKNOWN))

                name.signature shouldBe "s"
                name.reader().string() shouldBe "kiro"
                refused.errorName shouldBe "$SERVICE.No"
                unknown.errorName shouldBe "org.freedesktop.DBus.Error.UnknownMethod"
                connection.close()
            }
        }

        test("stays silent when a caller waits for no answer") {
            connected { bus, opened, scope ->
                val connection = checkNotNull(opened)
                connection.listen(scope) {}
                val answer = bus.call(
                    path = PATH,
                    interfaceName = SERVICE,
                    member = UNKNOWN,
                    flags = DbusMessage.NO_REPLY,
                    timeout = 200.milliseconds,
                )

                answer shouldBe null
                connection.close()
            }
        }

        test("sends signals, and none with a null character") {
            connected { bus, opened, scope ->
                val connection = checkNotNull(opened)
                connection.listen(scope) {}

                connection.changed("a\u0000b") shouldBe false
                connection.changed("ab") shouldBe true
                withTimeout(5.seconds) { while (bus.signals.isEmpty()) delay(10.milliseconds) }
                val sent = bus.signals.single().reader()
                sent.string() shouldBe "ab"
                connection.close()
            }
        }

        test("tells once that it ended") {
            connected { bus, opened, scope ->
                val connection = checkNotNull(opened)
                val ended = CompletableDeferred<Unit>()
                val times = AtomicInteger()
                connection.listen(scope, onClosed = {
                    val _ = times.incrementAndGet()
                    val _ = ended.complete(Unit)
                }) {}
                bus.close()
                withTimeout(5.seconds) { ended.await() }
                connection.close()

                times.get() shouldBe 1
                connection.changed("late") shouldBe false
            }
        }

        test("releases the socket when its opening is cancelled") {
            StuckTransport().use { transport ->
                stuck(transport) { opening ->
                    withTimeout(5.seconds) { opening.cancelAndJoin() }
                    transport.isClosed shouldBe true
                }
            }
        }

        test("is given up in time while the socket still connects, and the socket is closed when it does") {
            StuckTransport().use { transport ->
                val connector = BlockedConnector(transport)
                withTimeout(5.seconds) { unanswered(path = Nowhere, connector = connector) } shouldBe null
                connector.reached.isCompleted shouldBe true
                transport.isClosed shouldBe false
                connector.open()

                withTimeout(5.seconds) { transport.closed() }
            }
        }

        test("hands on an answer that comes after its caller left") {
            connected(timeout = 1.seconds) { bus, opened, scope ->
                val connection = checkNotNull(opened)
                val late = Channel<DbusMessage>(Channel.UNLIMITED)
                connection.listen(scope) {}
                connection.call(callOf(SILENT)) { found -> late.trySend(found) } shouldBe null
                val leaving = scope.launch {
                    val _ = connection.call(callOf(QUIET)) { found -> late.trySend(found) }
                }
                withTimeout(5.seconds) { while (bus.callsOf(QUIET).isEmpty()) delay(10.milliseconds) }
                leaving.cancelAndJoin()
                bus.reply(bus.callsOf(SILENT).single()) { string("first") }
                bus.reply(bus.callsOf(QUIET).single()) { string("second") }

                val heard = withTimeout(5.seconds) { List(2) { late.receive().reader() } }
                heard.map(DbusReader::string) shouldBe listOf("first", "second")
                connection.close()
            }
        }

        test("ends when a write blocks longer than a call may take") {
            jammed { transport, connection ->
                transport.isJammed = true

                withTimeout(5.seconds) { connection.call(callOf("Echo")) } shouldBe null
                connection.changed("late") shouldBe false
            }
        }

        test("ends such a write although no other thread takes what its thread was handed") {
            jammed(dispatcher = OwnThreadFirst()) { transport, connection ->
                transport.isJammed = true
                val calling = echoed(connection)
                try {
                    withTimeout(5.seconds) { calling.await() } shouldBe null
                } finally {
                    connection.close()
                }
            }
        }

        test("is not opened when the bus is full and never greets") {
            connected { bus, opened, _ ->
                val path = checkNotNull(DbusAddress.of(bus.environment))
                unanswered(path) shouldBe null
                opened?.close()
            }
        }

        test("is not opened when the bus refuses the user or answers without an end") {
            connected(greeting = "REJECTED") { _, opened, _ -> opened shouldBe null }
            connected(greeting = "O".repeat(ENDLESS)) { _, opened, _ -> opened shouldBe null }
        }
    }
})
