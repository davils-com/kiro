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
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration.Companion.seconds

private const val ROUNDS: Int = 200

private const val STDERR: Int = 2

private const val CONNECTIONS: Int = 2

private const val SERVICE: String = "com.davils.kiro.test"

private const val LOCK: String = "Lock"

private val Nowhere: FilePath = FilePath.parse("/nowhere/bus", PathStyle.Posix)

private suspend fun visited(
    leaks: MutableList<Throwable>,
    isListening: Boolean,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    val handler = CoroutineExceptionHandler { _, failure -> leaks += failure }
    val scope = CoroutineScope(SupervisorJob() + dispatcher + handler)
    DbusMock(greeting = "OK 1234".takeIf { isListening } ?: "REJECTED") { call -> reply(call) }.use { bus ->
        bus.start(scope)
        val path = checkNotNull(DbusAddress.of(bus.environment))
        val connection = DbusConnection.open(path = path, dispatcher = dispatcher, timeout = 5.seconds)
        connection?.listen(scope) {}
        connection?.close()
    }
    scope.coroutineContext.job.cancelAndJoin()
}

private suspend fun endedWithItsScope(dispatcher: CoroutineDispatcher = Dispatchers.IO): Boolean {
    val outer = CoroutineScope(SupervisorJob() + dispatcher)
    val scope = CoroutineScope(SupervisorJob())
    val closed = CompletableDeferred<Unit>()
    val ended = DbusMock { call -> reply(call) }.use { bus ->
        bus.start(outer)
        val path = checkNotNull(DbusAddress.of(bus.environment))
        val connection = DbusConnection.open(path = path, dispatcher = dispatcher, timeout = 5.seconds)
        checkNotNull(connection).listen(scope = scope, onClosed = { val _ = closed.complete(Unit) }) {}
        scope.cancel()
        withTimeoutOrNull(5.seconds) {
            closed.await()
            scope.coroutineContext.job.join()
        }
    }
    outer.cancel()
    return ended != null
}

@Suppress("MissingUseCall")
private fun descriptorOf(call: DbusMessage, bus: DbusMock) {
    bus.reply(call, fds = listOf(UnixFd(STDERR) {})) { fd(0) }
}

@Suppress("MissingUseCall")
private suspend fun lockedWithin(bus: DbusMock, scope: CoroutineScope, dispatcher: CoroutineDispatcher): Int? {
    val connection = DbusConnection.open(
        path = Nowhere,
        dispatcher = dispatcher,
        timeout = 5.seconds,
        connector = bus.connector(scope),
    )
    val opened = checkNotNull(connection)
    opened.listen(scope) {}
    val call = DbusCall(destination = SERVICE, path = "/", interfaceName = SERVICE, member = LOCK)
    val reply = checkNotNull(opened.call(call))
    val number = reply.fd(reply.reader().fd())?.number
    reply.closeFds()
    opened.close()
    return number
}

private suspend fun withinTheProcess(dispatcher: CoroutineDispatcher = Dispatchers.IO) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    DbusMock(dispatcher = dispatcher, isPassingFds = true) { call -> descriptorOf(call, this) }.use { bus ->
        val numbers = List(CONNECTIONS) { lockedWithin(bus = bus, scope = scope, dispatcher = dispatcher) }
        numbers shouldBe List(CONNECTIONS) { STDERR }
        bus.callsOf(LOCK).size shouldBe CONNECTIONS
    }
    scope.cancel()
}

class DbusMockTest : FunSpec({
    context("a bus for tests") {
        test("leaves no failure behind when it is closed") {
            val leaks = CopyOnWriteArrayList<Throwable>()

            repeat(ROUNDS) { round -> visited(leaks = leaks, isListening = round % 2 == 0) }
            leaks.map(Throwable::stackTraceToString).shouldBeEmpty()
        }

        test("loses the connection whose scope ends") {
            endedWithItsScope() shouldBe true
        }

        test("passes a descriptor within the process, to one connection after the other") {
            withinTheProcess()
        }
    }
})
