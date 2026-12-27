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
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val HANDLE: String = "/org/freedesktop/portal/desktop/request/other"
private const val REQUEST: String = "org.freedesktop.portal.Request"
private const val OPEN: String = "OpenFile"
private const val PORTAL_CODE: Int = 2
private const val RESPONSE: String = "Response"
private const val URIS: String = "uris"
private const val FILES: Int = 10_000
private const val NAME: Int = 110
private const val TOO_MANY: Int = 160_000

private val opening: PortalRequest = PortalRequest(
    interfaceName = "org.freedesktop.portal.FileChooser",
    member = OPEN,
    signature = "ss",
    options = mapOf("multiple" to ("b" to { boolean(true) })),
) {
    string("")
    string("Open")
}

private suspend fun asked(
    timeout: Duration = 5.seconds,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    open: DbusMock.(DbusMessage) -> Unit,
): Pair<PortalResponse?, DbusMock> {
    val scope = CoroutineScope(dispatcher)
    val bus = DbusMock { call ->
        when (call.member) {
            "Hello" -> reply(call) { string(":1.7") }
            "AddMatch" -> reply(call)
            OPEN -> open(call)
        }
    }
    return bus.use {
        bus.start(scope)
        val path: FilePath = checkNotNull(DbusAddress.of(bus.environment))
        val portal = DesktopPortal(
            bus = path,
            dispatcher = dispatcher,
            busTimeout = 5.seconds,
            responseTimeout = timeout,
        )
        val response = portal.ask(opening)
        scope.cancel()
        response to bus
    }
}

private fun DbusMock.answer(count: Int) {
    val files = List(count) { index -> "file:///${"$index".padStart(NAME, 'a')}" }
    signal(path = HANDLE, interfaceName = REQUEST, member = RESPONSE) {
        int(PortalResponse.GRANTED)
        dictionary(mapOf(URIS to ("as" to { strings(files) })))
    }
}

class DesktopPortalTest : FunSpec({
    test("asks with its arguments and options and hands the answer of the portal over") {
        val [answer, bus] = asked { call ->
            reply(call) { string(HANDLE) }
            signal(path = HANDLE, interfaceName = REQUEST, member = RESPONSE, sender = ":1.9") {
                int(PORTAL_CODE)
                dictionary(emptyMap())
            }
            signal(path = HANDLE, interfaceName = REQUEST, member = RESPONSE) {
                int(PortalResponse.GRANTED)
                dictionary(mapOf(URIS to ("as" to { strings(listOf("file:///a")) })))
            }
        }

        val response = checkNotNull(answer)
        response.code shouldBe PortalResponse.GRANTED
        response.results shouldBe mapOf(URIS to listOf("file:///a"))
        "$response" shouldBe "PortalResponse(code=0)"
        val call = bus.callsOf(OPEN).single()
        val reader = call.reader()
        reader.string() shouldBe ""
        reader.string() shouldBe "Open"
        reader.variants() shouldBe mapOf("multiple" to true, "handle_token" to "kiro_1")
        "$opening" shouldBe "PortalRequest(OpenFile)"
    }

    test("tells a missing portal from one that refuses") {
        asked { call -> refuse(call, "org.freedesktop.DBus.Error.UnknownInterface") }.first shouldBe
            PortalResponse.Missing
        asked { call -> refuse(call) }.first shouldBe null
    }

    test("hands over the answer of a person who chose thousands of files") {
        val answer = asked { call ->
            reply(call) { string(HANDLE) }
            answer(FILES)
        }.first

        val uris = answer?.run { results[URIS] as? List<*> }
        uris?.size shouldBe FILES
    }

    test("tells an answer that was lost from a portal that is missing") {
        asked(timeout = Duration.INFINITE) { call ->
            reply(call) { string(HANDLE) }
            answer(TOO_MANY)
        }.first shouldBe PortalResponse.Lost
        asked(timeout = Duration.INFINITE) { call ->
            reply(call) { string(HANDLE) }
            signal(path = HANDLE, interfaceName = REQUEST, member = RESPONSE)
        }.first shouldBe PortalResponse.Lost
        asked(timeout = Duration.INFINITE) { call ->
            reply(call) { string(HANDLE) }
            close()
        }.first shouldBe PortalResponse.Lost
    }

    test("ends without an answer when the time runs out") {
        asked(timeout = 50.milliseconds) { call -> reply(call) { string(HANDLE) } }.first shouldBe null
    }
})
