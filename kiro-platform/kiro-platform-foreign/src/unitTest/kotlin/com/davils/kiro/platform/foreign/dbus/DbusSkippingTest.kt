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
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeout
import java.nio.ByteOrder
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.LinkedBlockingQueue
import kotlin.time.Duration.Companion.seconds

private const val SERVICE: String = "com.davils.kiro.test"

private const val PLACE: String = "/com/davils/kiro/test"

private const val LARGE: String = "Large"

private const val SMALL: String = "Small"

private const val LOCK: Int = 7

private const val CARRIED: Int = 9

private const val UNKNOWN_FIELD: Int = 77

private const val NESTED: Int = 8

private const val DEEP: Int = 70

private const val PADDING: Int = 8

private const val MEMBER: Int = 0x55

private const val BEYOND: String = "6c 04 00 01 01000008 01000000 00000000"

private val Nowhere: FilePath = FilePath.parse("/nowhere/bus", PathStyle.Posix)

private val Oversized: ByteArray = ByteArray(DbusMessage.MAX_SIZE + 1)

private fun callOf(member: String): DbusCall =
    DbusCall(destination = SERVICE, path = PLACE, interfaceName = SERVICE, member = member)

@Suppress("MissingUseCall")
private fun fdOf(number: Int): UnixFd = UnixFd(number) {}

private fun DbusMock.answered(call: DbusMessage) {
    when (call.member) {
        LARGE -> reply(call) { bytes(Oversized) }
        SMALL -> reply(call, fds = listOf(LOCK).map(::fdOf)) { fd(0) }
    }
}

private fun fieldsOf(write: DbusWriter.() -> Unit): Map<Int, Any> {
    val writer = DbusWriter()
    writer.array(PADDING) {
        write()
        align(PADDING)
        byte(DbusMessage.MEMBER)
        variant("s") { string(SMALL) }
    }
    return DbusReader(bytes = writer.toByteArray(), order = ByteOrder.LITTLE_ENDIAN).fields()
}

private fun DbusWriter.unknown(type: String, write: DbusWriter.() -> Unit) {
    align(PADDING)
    byte(UNKNOWN_FIELD)
    variant(type, write)
}

private fun DbusWriter.nested(count: Int) {
    repeat(count) { signature("v") }
    variant("y") { byte(1) }
}

@Suppress("MissingUseCall")
private suspend fun heard(dispatcher: CoroutineDispatcher = Dispatchers.IO, test: suspend (Heard) -> Unit) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    val closed = CopyOnWriteArrayList<Int>()
    val toBus = LinkedBlockingQueue<PipeChunk>()
    val toClient = LinkedBlockingQueue<PipeChunk>()
    DbusMock(dispatcher = dispatcher, isPassingFds = true) { call -> answered(call) }.use { bus ->
        bus.serveOn(scope, PipeTransport(isPassingFds = true, inbox = toBus, outbox = toClient) {})
        val opened = DbusConnection.open(path = Nowhere, dispatcher = dispatcher, timeout = 60.seconds) {
            PipeTransport(isPassingFds = true, inbox = toClient, outbox = toBus, closer = closed::add)
        }
        val skipped = Channel<DbusMessage>(Channel.UNLIMITED)
        val ended = CompletableDeferred<Unit>()
        val connection = checkNotNull(opened)
        connection.listen(
            scope = scope,
            onClosed = { val _ = ended.complete(Unit) },
            onSkipped = { header -> val _ = skipped.trySend(header) },
            onSignal = DbusMessage::closeFds,
        )
        val heard = Heard(
            bus = bus,
            connection = connection,
            scope = scope,
            skipped = skipped,
            closed = closed,
            ended = ended,
        )
        withTimeout(20.seconds) { test(heard) }
        connection.close()
    }
    scope.cancel()
}

class DbusSkippingTest : FunSpec({
    context("a message larger than the connection takes") {
        test("is lost alone when it is a signal, and its descriptors are closed") {
            heard { heard ->
                heard.bus.signal(
                    path = PLACE,
                    interfaceName = SERVICE,
                    member = LARGE,
                    fds = listOf(CARRIED).map(::fdOf),
                ) { bytes(Oversized) }
                val header = heard.skipped.receive()
                val reply = checkNotNull(heard.connection.call(callOf(SMALL)))

                header.member shouldBe LARGE
                header.path shouldBe PLACE
                header.sender shouldNotBe null
                header.fds.shouldBeEmpty()
                heard.closed shouldBe listOf(CARRIED)
                reply.fds.map(UnixFd::number) shouldBe listOf(LOCK)
                heard.ended.isCompleted shouldBe false
            }
        }

        test("is lost alone when its header is the large part") {
            heard { heard ->
                val path = "/" + "a".repeat(DbusMessage.MAX_SIZE)
                heard.bus.signal(
                    path = path,
                    interfaceName = SERVICE,
                    member = LARGE,
                    fds = listOf(CARRIED).map(::fdOf),
                ) { int(1) }
                val header = heard.skipped.receive()
                val reply = checkNotNull(heard.connection.call(callOf(SMALL)))

                header.path shouldBe null
                header.member shouldBe LARGE
                heard.closed shouldBe listOf(CARRIED)
                reply.fds.map(UnixFd::number) shouldBe listOf(LOCK)
            }
        }

        test("ends the call it answers at once") {
            heard { heard ->
                heard.connection.call(callOf(LARGE)) shouldBe null
                heard.connection.call(callOf(SMALL)) shouldNotBe null
            }
        }

        test("is refused when it is a call") {
            heard { heard ->
                val refusal = heard.bus.call(path = PLACE, interfaceName = SERVICE, member = LARGE) { bytes(Oversized) }

                refusal?.errorName shouldBe "org.freedesktop.DBus.Error.LimitsExceeded"
            }
        }

        test("ends the connection when it is larger than the protocol allows") {
            heard { heard ->
                heard.bus.send(BEYOND.filterNot(Char::isWhitespace).hexToByteArray())
                heard.ended.await()

                heard.connection.call(callOf(SMALL)) shouldBe null
            }
        }
    }

    context("a header field nobody knows") {
        test("is passed over, however its value is made") {
            val values: Map<String, DbusWriter.() -> Unit> = mapOf(
                "y" to { byte(1) },
                "n" to {
                    align(Short.SIZE_BYTES)
                    raw(ByteArray(Short.SIZE_BYTES))
                },
                "t" to { long(1) },
                "s" to { string("text") },
                "g" to { signature("a{sv}") },
                "ax" to { array(Long.SIZE_BYTES) { long(1) } },
                "(yas)" to {
                    align(PADDING)
                    byte(1)
                    strings(listOf("a", "b"))
                },
                "v" to { nested(NESTED) },
            )

            values.forEach { [type, write] ->
                fieldsOf { unknown(type, write) } shouldBe mapOf(DbusMessage.MEMBER to SMALL)
            }
        }

        test("breaks the header when it is nested deeper than the protocol allows or leaves the header") {
            shouldThrow<DbusException> { fieldsOf { unknown("v") { nested(DEEP) } } }
            shouldThrow<DbusException> { fieldsOf { unknown("ay") { int(MEMBER) } } }
            shouldThrow<DbusException> { fieldsOf { unknown("") {} } }
        }
    }
})
