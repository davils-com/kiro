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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.katalog.files.FilePath
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kiro.platform.foreign.dbus.DesktopPortal
import com.davils.kiro.platform.foreign.dbus.PortalRequest
import com.davils.kiro.platform.foreign.dbus.PortalResponse
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineDispatcher
import kotlin.time.Duration

internal class BackgroundPortal(
    bus: FilePath,
    dispatcher: CoroutineDispatcher,
    busTimeout: Duration,
    responseTimeout: Duration,
) {
    private val portal: DesktopPortal = DesktopPortal(
        bus = bus,
        dispatcher = dispatcher,
        busTimeout = busTimeout,
        responseTimeout = responseTimeout,
    )

    suspend fun request(isAutostart: Boolean, commandline: List<String>, reason: String?): PortalAnswer? {
        val options = buildMap<String, Pair<String, DbusWriter.() -> Unit>> {
            this["autostart"] = "b" to { boolean(isAutostart) }
            this["commandline"] = "as" to { strings(commandline) }
            this["dbus-activatable"] = "b" to { boolean(false) }
            reason?.let { text -> this["reason"] = "s" to { string(text) } }
        }
        val request = PortalRequest(
            interfaceName = "org.freedesktop.portal.Background",
            member = "RequestBackground",
            signature = "s",
            options = options,
        ) { string("") }
        val response = portal.ask(request)
        val answer = response?.let(::answerOf)
        return PortalAnswer.Missing.takeIf { response == PortalResponse.Missing } ?: answer
    }

    override fun toString(): String = "BackgroundPortal"

    private fun answerOf(response: PortalResponse): PortalAnswer =
        PortalAnswer(response = response.code, isAutostart = response.results["autostart"] as? Boolean)
}
