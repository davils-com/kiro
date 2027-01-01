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

import com.davils.katalog.files.FilePath
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kiro.platform.foreign.dbus.DesktopPortal
import com.davils.kiro.platform.foreign.dbus.PortalRequest
import com.davils.kiro.platform.foreign.dbus.PortalResponse
import com.davils.kiro.ui.transfer.picker.DirectoryRequest
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kiro.ui.transfer.picker.SaveRequest
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import java.net.URI
import java.nio.file.Path
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val STRUCT: Int = 8
private const val GLOB: Int = 0

private val busTimeout: Duration = 5.seconds

internal class PortalFileDialogs(bus: FilePath, dispatcher: CoroutineDispatcher = Dispatchers.IO) : FileDialogs {
    private val portal: DesktopPortal = DesktopPortal(
        bus = bus,
        dispatcher = dispatcher,
        busTimeout = busTimeout,
        responseTimeout = Duration.INFINITE,
    )

    override suspend fun choose(request: FileRequest): Outcome<List<Path>, FilePickerFailure>? =
        answered(requestOf(request))

    override suspend fun chooseDirectory(request: DirectoryRequest): Outcome<Path?, FilePickerFailure>? =
        firstOf(requestOf(request))

    override suspend fun chooseTarget(request: SaveRequest): Outcome<Path?, FilePickerFailure>? =
        firstOf(requestOf(request))

    override fun toString(): String = "PortalFileDialogs"

    private suspend fun firstOf(request: PortalRequest): Outcome<Path?, FilePickerFailure>? =
        when (val answer = answered(request)) {
            null -> null
            is Outcome.Failure -> answer
            is Outcome.Success -> Outcome.Success(answer.value.firstOrNull())
        }

    private suspend fun answered(request: PortalRequest): Outcome<List<Path>, FilePickerFailure>? {
        val response = portal.ask(request)
        val answer = response?.takeUnless { found -> found == PortalResponse.Missing }
        return answer?.let(::pathsOf)
    }

    private fun requestOf(request: FileRequest): PortalRequest {
        val options = buildMap<String, Pair<String, DbusWriter.() -> Unit>> {
            this["multiple"] = "b" to { boolean(request.isMultiple) }
            if (request.extensions.isNotEmpty()) this["filters"] = "a(sa(us))" to { filterOf(request.extensions) }
        }
        return requestOf(title = request.title, options = options)
    }

    private fun requestOf(request: DirectoryRequest): PortalRequest {
        val options = buildMap<String, Pair<String, DbusWriter.() -> Unit>> {
            this["directory"] = "b" to { boolean(true) }
            request.start?.let { start -> this["current_folder"] = "ay" to { bytes("$start\u0000".toByteArray()) } }
        }
        return requestOf(title = request.title, options = options)
    }

    private fun requestOf(request: SaveRequest): PortalRequest {
        val options = buildMap<String, Pair<String, DbusWriter.() -> Unit>> {
            this["current_name"] = "s" to { string(request.name) }
            if (request.extensions.isNotEmpty()) this["filters"] = "a(sa(us))" to { filterOf(request.extensions) }
        }
        return requestOf(title = request.title, options = options, member = "SaveFile")
    }

    private fun requestOf(
        title: String?,
        options: Map<String, Pair<String, DbusWriter.() -> Unit>>,
        member: String = "OpenFile",
    ): PortalRequest = PortalRequest(
        interfaceName = "org.freedesktop.portal.FileChooser",
        member = member,
        signature = "ss",
        options = options,
    ) {
        string("")
        string(title.orEmpty())
    }

    private fun DbusWriter.filterOf(extensions: Set<String>) {
        array(STRUCT) {
            struct {
                string(extensions.joinToString { ending -> "*.$ending" })
                array(STRUCT) { extensions.forEach { ending -> struct { globOf(ending) } } }
            }
        }
    }

    private fun DbusWriter.globOf(ending: String) {
        int(GLOB)
        val letters = ending.map { char -> char.takeUnless(Char::isLetter)?.toString() ?: "[$char${char.uppercase()}]" }
        string("*.${letters.joinToString(separator = "")}")
    }

    private fun pathsOf(response: PortalResponse): Outcome<List<Path>, FilePickerFailure> {
        if (response.code == PortalResponse.CANCELLED) return Outcome.Success(emptyList())
        val uris = (response.results["uris"] as? List<*>).orEmpty().filterIsInstance<String>()
        val paths = uris.mapNotNull { uri -> isolated { Path.of(URI(uri)) }.getOrNull() }
        val isPicked = response.code == PortalResponse.GRANTED && paths.isNotEmpty()
        return Outcome.Success(paths).takeIf { isPicked } ?: Outcome.Failure(FilePickerFailure.Unavailable)
    }
}
