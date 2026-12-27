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

import com.davils.katalog.files.Disk
import com.davils.katalog.files.withTempDirectory
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlin.time.Duration.Companion.seconds

private const val GREETING: String = "kiro"

private const val PAIR: String = "pair"

private const val WAIT: Int = 5_000

private const val BAD_DESCRIPTOR: Int = 9

private val isPosix: Boolean = PosixSockets.layout != null

private fun callOf(member: String, fds: List<UnixFd> = emptyList(), write: DbusWriter.() -> Unit = {}): DbusCall =
    DbusCall(
        destination = "a.b",
        path = "/",
        interfaceName = "a.b",
        member = member,
        signature = "h".repeat(fds.size),
        fds = fds,
        write = write,
    )

private fun heldOf(number: Int): UnixFd = UnixFd(number, PosixSockets::close)

private fun keptOf(number: Int): UnixFd = UnixFd(number) {}

private suspend fun withSockets(
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    test: suspend (path: String, scope: CoroutineScope, dispatcher: CoroutineDispatcher) -> Unit,
) {
    Disk(dispatcher).withTempDirectory(prefix = "kiro") { directory ->
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        test("${directory.path.resolve(PAIR)}", scope, dispatcher)
        scope.cancel()
    }
}

class DbusSocketTest : FunSpec({
    test("a socket of the C library passes a descriptor that works on the other side").config(enabled = isPosix) {
        withSockets { path, scope, dispatcher ->
            val server = PosixSockets.listen(path)
            val near = PosixSockets.connect(path)
            val far = checkNotNull(PosixSockets.accept(server, WAIT))
            val held = listOf(near).map(::heldOf)
            DbusMock(dispatcher = dispatcher, bus = DbusBus.System, isPassingFds = true) { call ->
                reply(call, fds = held) { fd(0) }
            }.use { bus ->
                bus.start(scope)
                val address = checkNotNull(DbusAddress.system(bus.environment))
                val connector = checkNotNull(DbusConnectors.descriptors(isNativeAllowed = true))
                val opened = DbusConnection.open(
                    path = address,
                    dispatcher = dispatcher,
                    timeout = 5.seconds,
                    connector = connector,
                )
                val connection = checkNotNull(opened)
                connection.listen(scope) {}
                val reply = checkNotNull(connection.call(callOf("Inhibit")))
                val received = reply.fds.map(UnixFd::number).single()

                received shouldNotBe near
                val bytes = GREETING.encodeToByteArray()
                val sent = PosixSockets.send(fd = received, bytes = bytes, offset = 0, fds = IntArray(0))
                sent.value shouldBe GREETING.length
                val buffer = ByteArray(GREETING.length)
                PosixSockets.receive(far, buffer).count shouldBe GREETING.length
                buffer.decodeToString() shouldBe GREETING
                reply.closeFds()
                connection.close()
            }
            held.forEach(UnixFd::close)
            listOf(far, server).forEach(PosixSockets::close)
        }
    }

    test("a socket of the C library is closed even by a thread that was interrupted").config(enabled = isPosix) {
        withSockets { path, _, _ ->
            val server = PosixSockets.listen(path)
            val near = PosixSockets.connect(path)
            FdTransport(near).use { _ -> Thread.currentThread().interrupt() }
            val isStillInterrupted = Thread.interrupted()
            val sent = PosixSockets.send(fd = near, bytes = ByteArray(1), offset = 0, fds = IntArray(0))
            PosixSockets.close(server)

            isStillInterrupted shouldBe true
            sent.error shouldBe BAD_DESCRIPTOR
        }
    }

    test("a socket of the C library carries a call with a descriptor to the bus").config(enabled = isPosix) {
        withSockets { path, scope, dispatcher ->
            val server = PosixSockets.listen(path)
            val counting = DbusMock(dispatcher = dispatcher, isPassingFds = true) { call ->
                reply(call) { int(call.fds.size) }
            }
            counting.use { bus ->
                bus.start(scope)
                val address = checkNotNull(DbusAddress.of(bus.environment))
                val opened = DbusConnection.open(
                    path = address,
                    dispatcher = dispatcher,
                    timeout = 5.seconds,
                    connector = FdTransport::connect,
                )
                val connection = checkNotNull(opened)
                connection.listen(scope) {}
                val held = listOf(server).map(::keptOf)
                val reply = checkNotNull(connection.call(callOf("Take", fds = held) { fd(0) }))
                val received = bus.calls.single()

                reply.reader().int() shouldBe 1
                received.fds.map(UnixFd::isOpen) shouldBe listOf(true)
                connection.close()
            }
            PosixSockets.close(server)
        }
    }
})
