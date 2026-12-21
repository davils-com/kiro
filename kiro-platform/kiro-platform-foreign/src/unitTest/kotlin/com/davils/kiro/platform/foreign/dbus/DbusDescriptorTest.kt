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
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import java.nio.channels.SocketChannel
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.LinkedBlockingQueue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val SERVICE: String = "com.davils.kiro.test"

private const val LOCK: Int = 7

private const val SENT: Int = 9

private const val SIGNALLED: Int = 5

private const val TAKE: String = "Take"

private const val DENY: String = "Deny"

private const val DENIED: String = "org.freedesktop.DBus.Error.AccessDenied"

private const val LATE_FACTOR: Long = 3

private val Anywhere: FilePath = FilePath.parse("/nowhere/bus", PathStyle.Posix)

private val Short: Duration = 200.milliseconds

@Suppress("MissingUseCall")
private fun fdsOf(vararg numbers: Int): List<UnixFd> = numbers.map { number -> UnixFd(number) {} }

private fun callOf(member: String, fds: List<UnixFd> = emptyList(), write: DbusWriter.() -> Unit = {}): DbusCall =
    DbusCall(
        destination = SERVICE,
        path = "/com/davils/kiro/test",
        interfaceName = SERVICE,
        member = member,
        signature = "h".repeat(fds.size),
        fds = fds,
        write = write,
    )

private fun DbusMock.answered(call: DbusMessage, timeout: Duration) {
    when (call.member) {
        "Lock" -> {
            reply(call, fds = fdsOf(LOCK)) { fd(0) }
        }

        TAKE -> {
            reply(call) { int(call.fds.size) }
        }

        DENY -> {
            refuse(call, DENIED)
        }

        "Late" -> {
            Thread.sleep(timeout.inWholeMilliseconds * LATE_FACTOR)
            reply(call, fds = fdsOf(LOCK)) { fd(0) }
        }
    }
}

private fun transportOf(
    isPassingFds: Boolean,
    inbox: LinkedBlockingQueue<PipeChunk>,
    outbox: LinkedBlockingQueue<PipeChunk>,
    closer: (Int) -> Unit,
): DbusTransport = PipeTransport(isPassingFds = isPassingFds, inbox = inbox, outbox = outbox, closer = closer)

@Suppress("MissingUseCall")
private suspend fun piped(
    clientPasses: Boolean = true,
    busPasses: Boolean = true,
    timeout: Duration = 5.seconds,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    test: suspend (PipedBus) -> Unit,
) {
    val closed = CopyOnWriteArrayList<Int>()
    val signals = CopyOnWriteArrayList<DbusMessage>()
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    val toBus = LinkedBlockingQueue<PipeChunk>()
    val toClient = LinkedBlockingQueue<PipeChunk>()
    val bus = DbusMock(dispatcher = dispatcher, isPassingFds = busPasses) { call -> answered(call, timeout) }
    bus.use { open ->
        val busSide = transportOf(isPassingFds = busPasses, inbox = toBus, outbox = toClient, closer = closed::add)
        open.serveOn(scope, busSide)
        val connection = DbusConnection.open(path = Anywhere, dispatcher = dispatcher, timeout = timeout) {
            transportOf(isPassingFds = clientPasses, inbox = toClient, outbox = toBus, closer = closed::add)
        }
        connection?.listen(scope) { signal -> signals += signal }
        test(PipedBus(bus = open, connection = connection, closed = closed, signals = signals))
        connection?.close()
    }
    scope.cancel()
}

private suspend fun eventually(check: () -> Boolean) {
    withTimeout(5.seconds) { while (!check()) delay(10.milliseconds) }
}

private fun brokenReply(): ByteArray {
    val header = mapOf(DbusMessage.REPLY_SERIAL to 1, DbusMessage.UNIX_FDS to 1)
    return DbusMessage(type = DbusMessage.REPLY, serial = 1, fields = header).encoded()
}

class DbusDescriptorTest : FunSpec({
    context("a connection that passes descriptors") {
        test("hands over the descriptor an answer names") {
            piped { piped ->
                val connection = checkNotNull(piped.connection)
                connection.isPassingFds shouldBe true
                val reply = checkNotNull(connection.call(callOf("Lock")))
                val index = reply.reader().fd()
                val numbers = reply.fds.map(UnixFd::number)

                reply.unixFds shouldBe 1
                numbers shouldBe listOf(LOCK)
                reply.fd(1)?.use { _ -> error("none") }
                reply.fd(index)?.use { held -> held.isOpen shouldBe true }
                reply.fds.map(UnixFd::isOpen) shouldBe listOf(false)
                reply.closeFds()
                piped.closed shouldContain LOCK
            }
        }

        test("sends the descriptors of a call") {
            piped { piped ->
                val connection = checkNotNull(piped.connection)
                val reply = checkNotNull(connection.call(callOf(TAKE, fds = fdsOf(SENT)) { fd(0) }))
                val received = piped.bus.callsOf(TAKE).single()

                reply.reader().int() shouldBe 1
                received.fds.map(UnixFd::number) shouldBe listOf(SENT)
            }
        }

        test("hands the descriptor of a signal to the listener") {
            piped { piped ->
                piped.bus.signal(path = "/a", interfaceName = SERVICE, member = "Changed", fds = fdsOf(SIGNALLED)) {
                    fd(0)
                }

                piped.bus.signal(path = "/a", interfaceName = SERVICE, member = "Ping")
                eventually { piped.signals.size == 2 }
                val signal = piped.signals.first()
                signal.fds.map(UnixFd::number) shouldBe listOf(SIGNALLED)
            }
        }

        test("closes the descriptor of an answer that comes too late") {
            piped(timeout = Short) { piped ->
                val connection = checkNotNull(piped.connection)

                connection.answer(callOf("Late")) shouldBe null
                eventually { LOCK in piped.closed }
            }
        }

        test("keeps the name of a refusal") {
            piped { piped ->
                val connection = checkNotNull(piped.connection)
                val refusal = checkNotNull(connection.answer(callOf(DENY)))

                refusal.type shouldBe DbusMessage.ERROR
                refusal.errorName shouldBe DENIED
                connection.call(callOf(DENY)) shouldBe null
                "$connection" shouldBe "DbusConnection(isPassingFds=true, waiting=0)"
            }
        }

        test("ends when an answer names descriptors that never came") {
            piped { piped ->
                val connection = checkNotNull(piped.connection)
                piped.bus.send(brokenReply())

                connection.call(callOf(TAKE)) shouldBe null
            }
        }
    }

    context("a connection the bus does not pass descriptors to") {
        test("refuses a call with descriptors") {
            piped(busPasses = false) { piped ->
                val connection = checkNotNull(piped.connection)
                val reply = checkNotNull(connection.call(callOf(TAKE)))

                connection.isPassingFds shouldBe false
                connection.answer(callOf(TAKE, fds = fdsOf(SENT))) shouldBe null
                reply.reader().int() shouldBe 0
            }
        }

        test("ends when the bus sends descriptors anyway") {
            piped(clientPasses = false, busPasses = false) { piped ->
                val connection = checkNotNull(piped.connection)
                piped.bus.send(brokenReply())

                connection.call(callOf(TAKE)) shouldBe null
            }
        }
    }

    context("a bus for tests") {
        test("does not start in a scope that ended") {
            val scope = CoroutineScope(SupervisorJob())
            scope.cancel()

            DbusMock {}.use { bus -> shouldThrow<CancellationException> { bus.start(scope) } }
        }
    }

    context("the transport of the JDK") {
        test("carries no descriptors") {
            ChannelTransport(SocketChannel.open()).use { transport ->
                val failures = listOf(
                    runCatching { transport.write(ByteArray(1), fdsOf(1)) },
                    runCatching { transport.takeFds(1) },
                )

                failures.map { failure -> failure.exceptionOrNull() is DbusException } shouldBe listOf(true, true)
                transport.takeFds(0) shouldBe emptyList()
                transport.isPassingFds shouldBe false
                "$transport" shouldBe "ChannelTransport(isOpen=true)"
            }
        }
    }

    context("a descriptor") {
        test("is closed once") {
            val closed = CopyOnWriteArrayList<Int>()
            UnixFd(LOCK) { number -> closed += number }.use { fd ->
                "$fd" shouldBe "UnixFd(isOpen=true)"
                fd.close()
                "$fd" shouldBe "UnixFd(isOpen=false)"
            }

            closed shouldBe listOf(LOCK)
        }
    }
})
