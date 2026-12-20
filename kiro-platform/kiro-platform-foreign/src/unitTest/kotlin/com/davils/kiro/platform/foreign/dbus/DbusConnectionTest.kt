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
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val SERVICE: String = "com.davils.kiro.test"

private const val PATH: String = "/com/davils/kiro/test"

private const val ENDLESS: Int = 2_000

private val Sent: ByteArray = "kiro".encodeToByteArray()

private fun callOf(member: String, signature: String = "", write: DbusWriter.() -> Unit = {}): DbusCall = DbusCall(
    destination = SERVICE,
    path = PATH,
    interfaceName = SERVICE,
    member = member,
    signature = signature,
    write = write,
)

private suspend fun unanswered(path: FilePath, dispatcher: CoroutineDispatcher = Dispatchers.IO): DbusConnection? =
    DbusConnection.open(path = path, dispatcher = dispatcher, timeout = 50.milliseconds)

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
                bus.signal(path = PATH, interfaceName = SERVICE, member = "Changed") { string("a") }
                val signal = heard.await()
                signal.member shouldBe "Changed"
                signal.sender shouldNotBe null
                signal.reader().string() shouldBe "a"
                connection.close()
            }
        }

        test("gives up on a service that never answers") {
            connected(timeout = 50.milliseconds) { _, opened, scope ->
                val connection = checkNotNull(opened)
                connection.listen(scope) {}
                connection.call(callOf("Silent")) shouldBe null
                connection.close()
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
