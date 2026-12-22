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

package com.davils.kiro.ui.transfer.picker.internal

import com.davils.kiro.platform.foreign.dbus.DbusAddress
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kiro.ui.transfer.content.path
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import java.nio.file.Path

private const val HANDLE: String = "/org/freedesktop/portal/desktop/request/other"
private const val OPEN: String = "OpenFile"
private const val PLAN: String = "/home/ada/floor plan.pdf"
private const val ENDED: Int = 2

private suspend fun <T> withPortal(
    open: DbusMock.(DbusMessage) -> Unit,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    test: suspend (DbusMock, FileDialogs) -> T,
): T = DbusMock { call ->
    when (call.member) {
        "Hello" -> reply(call) { string(":1.7") }
        "AddMatch" -> reply(call)
        OPEN -> open(call)
    }
}.use { bus ->
    val scope = CoroutineScope(dispatcher)
    try {
        bus.start(scope)
        test(bus, PortalFileDialogs(checkNotNull(DbusAddress.of(bus.environment))))
    } finally {
        scope.cancel()
    }
}

private fun DbusMock.respond(call: DbusMessage, code: Int, uris: List<String>) {
    reply(call) { string(HANDLE) }
    val write: DbusWriter.() -> Unit = { strings(uris) }
    signal(path = HANDLE, interfaceName = "org.freedesktop.portal.Request", member = "Response") {
        int(code)
        dictionary(mapOf("uris" to ("as" to write)))
    }
}

class SystemFilePickerTest : FunSpec({
    context("the portal") {
        test("is asked with the title, the number and the endings and answers with paths") {
            val uris = listOf("file:///home/ada/floor%20plan.pdf", "https://example.com/a")
            withPortal(open = { call -> respond(call = call, code = 0, uris = uris) }) { bus, dialogs ->
                val request = FileRequest(title = "Plan", isMultiple = true, extensions = setOf("pdf", "7z"))

                dialogs.choose(request) shouldBe Outcome.Success(listOf(Path.of(PLAN)))
                val call = bus.callsOf(OPEN).single()
                val reader = call.reader()
                reader.string() shouldBe ""
                reader.string() shouldBe "Plan"
                val options = reader.variants()
                options["multiple"] shouldBe true
                val globs = listOf(listOf(0, "*.[pP][dD][fF]"), listOf(0, "*.7[zZ]"))
                options["filters"] shouldBe listOf(listOf("*.pdf, *.7z", globs))
                "$dialogs" shouldBe "PortalFileDialogs"
            }
        }

        test("tells a person who cancelled from a dialog that failed and from no portal") {
            withPortal(open = { call -> respond(call = call, code = 1, uris = emptyList()) }) { _, dialogs ->
                dialogs.choose(FileRequest()) shouldBe Outcome.Success(emptyList())
            }
            withPortal(open = { call -> respond(call = call, code = ENDED, uris = emptyList()) }) { _, dialogs ->
                dialogs.choose(FileRequest()) shouldBe Outcome.Failure(FilePickerFailure.Unavailable)
            }
            val missing = "org.freedesktop.DBus.Error.ServiceUnknown"
            withPortal(open = { call -> refuse(call, missing) }) { _, dialogs ->
                dialogs.choose(FileRequest()) shouldBe null
            }
        }
    }

    context("the picker") {
        test("takes the first dialog there is") {
            val absent = FileDialogs { null }
            val present = FileDialogs { Outcome.Success(listOf(Path.of(PLAN))) }
            val picker = SystemFilePicker(listOf(absent, present))

            val picked = picker.pick(FileRequest())
            val file = picked.getOrNull()?.single()
            file?.path shouldBe Path.of(PLAN).toAbsolutePath()
            "$picker" shouldBe "SystemFilePicker(dialogs=2)"
        }

        test("fails without a dialog and with the failure of one") {
            SystemFilePicker(emptyList()).pick() shouldBe Outcome.Failure(FilePickerFailure.Unavailable)
            val broken = FileDialogs { Outcome.Failure(FilePickerFailure.Unavailable) }
            SystemFilePicker(listOf(broken)).pick() shouldBe Outcome.Failure(FilePickerFailure.Unavailable)
        }

        test("opens one dialog at a time") {
            val closing = CompletableDeferred<Unit>()
            val waiting = FileDialogs {
                closing.await()
                Outcome.Success(emptyList())
            }
            val picker = SystemFilePicker(listOf(waiting))
            coroutineScope {
                val first = async(start = CoroutineStart.UNDISPATCHED) { picker.pick() }

                picker.pick() shouldBe Outcome.Failure(FilePickerFailure.Busy)
                val _ = closing.complete(Unit)
                first.await() shouldBe Outcome.Success(emptyList())
                picker.pick() shouldBe Outcome.Success(emptyList())
            }
        }
    }
})
