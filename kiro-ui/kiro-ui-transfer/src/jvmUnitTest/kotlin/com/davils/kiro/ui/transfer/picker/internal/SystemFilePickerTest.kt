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

import com.davils.katalog.files.Disk
import com.davils.katalog.files.FilePath
import com.davils.katalog.files.readText
import com.davils.katalog.files.toNioPath
import com.davils.katalog.files.withTempDirectory
import com.davils.kiro.platform.foreign.dbus.DbusAddress
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kiro.ui.transfer.content.path
import com.davils.kiro.ui.transfer.picker.DirectoryRequest
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kiro.ui.transfer.picker.SaveRequest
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
private const val SAVE: String = "SaveFile"
private const val PLAN: String = "/home/ada/floor plan.pdf"
private const val ENDED: Int = 2
private const val THEME: String = "night.yaml"
private const val CONTENT: String = "name: Night"

private suspend fun <T> withPortal(
    open: DbusMock.(DbusMessage) -> Unit,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    test: suspend (DbusMock, FileDialogs) -> T,
): T = DbusMock { call ->
    when (call.member) {
        "Hello" -> reply(call) { string(":1.7") }
        "AddMatch" -> reply(call)
        OPEN, SAVE -> open(call)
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

private fun diskOn(dispatcher: CoroutineDispatcher = Dispatchers.IO): Disk = Disk(dispatcher)

private fun targetOf(target: FilePath?): FileDialogs = object : FileDialogs {
    override suspend fun choose(request: FileRequest): Outcome<List<Path>, FilePickerFailure>? = null

    override suspend fun chooseTarget(request: SaveRequest): Outcome<Path?, FilePickerFailure> =
        Outcome.Success(target?.toNioPath())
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

        test("is asked for a directory with the place it opens in") {
            val uris = listOf("file:///home/ada/dev")
            withPortal(open = { call -> respond(call = call, code = 0, uris = uris) }) { bus, dialogs ->
                val request = DirectoryRequest(title = "Project", start = "/home")

                dialogs.chooseDirectory(request) shouldBe Outcome.Success(Path.of("/home/ada/dev"))
                val call = bus.callsOf(OPEN).single()
                val reader = call.reader()
                reader.string() shouldBe ""
                reader.string() shouldBe "Project"
                val options = reader.variants()
                options["directory"] shouldBe true
                options["current_folder"] shouldBe "/home\u0000".toByteArray().toList()
            }
            withPortal(open = { call -> respond(call = call, code = 1, uris = emptyList()) }) { _, dialogs ->
                dialogs.chooseDirectory(DirectoryRequest()) shouldBe Outcome.Success(null)
            }
            withPortal(open = { call -> respond(call = call, code = ENDED, uris = emptyList()) }) { _, dialogs ->
                dialogs.chooseDirectory(DirectoryRequest()) shouldBe Outcome.Failure(FilePickerFailure.Unavailable)
            }
        }

        test("is asked where to save with the suggested name") {
            val uris = listOf("file:///home/ada/night.yaml")
            withPortal(open = { call -> respond(call = call, code = 0, uris = uris) }) { bus, dialogs ->
                val request = SaveRequest(name = THEME, title = "Theme", extensions = setOf("7z"))

                dialogs.chooseTarget(request) shouldBe Outcome.Success(Path.of("/home/ada/night.yaml"))
                val call = bus.callsOf(SAVE).single()
                val reader = call.reader()
                reader.string() shouldBe ""
                reader.string() shouldBe "Theme"
                val options = reader.variants()
                options["current_name"] shouldBe THEME
                options["filters"] shouldBe listOf(listOf("*.7z", listOf(listOf(0, "*.7[zZ]"))))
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

    context("the dialog of Windows") {
        test("is asked for a directory on a thread of its own and never for files") {
            val dialogs = WindowsFolderDialogs { title, start -> "/$title/$start/${Thread.currentThread().name}" }

            dialogs.chooseDirectory(DirectoryRequest(title = "a", start = "b")) shouldBe
                Outcome.Success(Path.of("/a/b/kiro-folder-dialog"))
            dialogs.choose(FileRequest()) shouldBe null
            "$dialogs" shouldBe "WindowsFolderDialogs"
        }

        test("tells a person who cancelled from a dialog that failed") {
            val cancelled = WindowsFolderDialogs { _, _ -> null }
            val broken = WindowsFolderDialogs { _, _ -> error("Windows failed") }

            cancelled.chooseDirectory(DirectoryRequest()) shouldBe Outcome.Success(null)
            broken.chooseDirectory(DirectoryRequest()) shouldBe Outcome.Failure(FilePickerFailure.Unavailable)
        }
    }

    context("the picker") {
        test("answers with the directory of the first dialog that has one") {
            val files = FileDialogs { Outcome.Success(listOf(Path.of(PLAN))) }
            val folders = WindowsFolderDialogs { _, _ -> "/home/ada" }

            val picked = SystemFilePicker(listOf(files, folders)).pickDirectory()
            picked.getOrNull()?.path shouldBe Path.of("/home/ada").toAbsolutePath()
            SystemFilePicker(listOf(files)).pickDirectory() shouldBe Outcome.Failure(FilePickerFailure.Unavailable)
            val cancelled = WindowsFolderDialogs { _, _ -> null }
            SystemFilePicker(listOf(cancelled)).pickDirectory() shouldBe Outcome.Success(null)
        }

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

        test("writes the file where the person wants it and tells when it cannot") {
            val request = SaveRequest(name = THEME)
            val content = CONTENT.toByteArray()
            diskOn().withTempDirectory { folder ->
                val target = folder.file(THEME)
                SystemFilePicker(listOf(targetOf(target.path))).save(request, content) shouldBe Outcome.Success(true)
                target.readText() shouldBe CONTENT
                val missing = targetOf(folder.directory("gone").file(THEME).path)
                SystemFilePicker(listOf(missing)).save(request, content) shouldBe
                    Outcome.Failure(FilePickerFailure.NotWritten)
            }
            SystemFilePicker(listOf(targetOf(null))).save(request, content) shouldBe Outcome.Success(false)
            SystemFilePicker(listOf(FileDialogs { null })).save(request, content) shouldBe
                Outcome.Failure(FilePickerFailure.Unavailable)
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
