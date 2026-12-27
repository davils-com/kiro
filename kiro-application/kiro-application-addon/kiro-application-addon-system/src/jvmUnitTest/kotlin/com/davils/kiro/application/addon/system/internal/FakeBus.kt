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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kiro.platform.foreign.dbus.UnixFd
import com.davils.kore.core.annotation.DavilsInternal

internal const val SESSION: String = "/org/freedesktop/login1/session/_31"

internal const val HANDLE: String = "/org/freedesktop/portal/desktop/request/1_1/kiro"

private const val LOGIN_SERVICE: String = "org.freedesktop.login1"

internal const val TIME_SERVICE: String = "org.freedesktop.timedate1"

private const val PAIR: Int = 8

private const val STDERR: Int = 2

private const val OWNER: String = ":1.7"

private const val FULL_STATE: Int = 70

private const val NOT_METERED: Int = 2

private const val DELAY: Long = 5_000_000

private const val ONLINE: Int = 4

private val Places: Map<String, String> = mapOf(
    "/org/freedesktop/login1" to LOGIN_SERVICE,
    "/org/freedesktop/NetworkManager" to "org.freedesktop.NetworkManager",
    "/org/freedesktop/timedate1" to TIME_SERVICE,
    "/org/freedesktop/locale1" to "org.freedesktop.locale1",
)

internal val Trusted: Set<String> = Places.values.toSet() + "org.freedesktop.portal.Desktop"

internal class FakeBus(
    var isRefusingHello: Boolean = false,
    var connectivity: Int = ONLINE,
    val services: Set<String> = Trusted,
    private val sessionFrom: String = "GetSessionByPID",
) {
    @Volatile
    var isPreparingForSleep: Boolean = false

    @Volatile
    var isPreparingForShutdown: Boolean = false

    @Volatile
    var isRefusingInhibit: Boolean = false

    @Volatile
    var isSilent: Boolean = false

    @Volatile
    var owner: String = OWNER

    fun answer(mock: DbusMock, call: DbusMessage) {
        val path = call.path.orEmpty()
        val service = Places.entries.firstOrNull { [prefix, _] -> path.startsWith(prefix) }?.value
        val isUnserved = service != null && service !in services
        if (isRefusingHello || isUnserved) return mock.refuse(call)
        val answers: Map<String, () -> Unit> = mapOf(
            "Hello" to { mock.reply(call) { string(":1.42") } },
            "AddMatch" to { mock.reply(call) },
            "Close" to { mock.reply(call) },
            "GetNameOwner" to { owner(mock, call) },
            "GetSessionByPID" to { session(mock, call) },
            "GetSession" to { session(mock, call) },
            "GetUserByPID" to { mock.reply(call) { string("/org/freedesktop/login1/user/_1000") } },
            "Get" to { property(mock, call) },
            "GetAll" to { all(mock, call) },
            "Inhibit" to { inhibit(mock, call) },
        )
        answers[call.member.orEmpty()]?.invoke()
    }

    override fun toString(): String = "FakeBus"

    private fun owner(mock: DbusMock, call: DbusMessage) {
        val name = call.reader().string()
        if (name !in services) return mock.refuse(call)
        mock.reply(call) { string(owner) }
    }

    private fun session(mock: DbusMock, call: DbusMessage) {
        if (call.member != sessionFrom) return mock.refuse(call)
        mock.reply(call) { string(SESSION) }
    }

    private fun all(mock: DbusMock, call: DbusMessage) {
        mock.reply(call) {
            dictionary(
                mapOf(
                    "State" to ("u" to { int(FULL_STATE) }),
                    "Connectivity" to ("u" to { int(connectivity) }),
                    "Metered" to ("u" to { int(NOT_METERED) }),
                ),
            )
        }
    }

    private fun property(mock: DbusMock, call: DbusMessage) {
        val reader = call.reader()
        val _ = reader.string()
        val values: Map<String, () -> Unit> = mapOf(
            "PreparingForSleep" to { mock.reply(call) { variant("b") { boolean(isPreparingForSleep) } } },
            "PreparingForShutdown" to { mock.reply(call) { variant("b") { boolean(isPreparingForShutdown) } } },
            "InhibitDelayMaxUSec" to { mock.reply(call) { variant("t") { long(DELAY) } } },
            "Timezone" to { mock.reply(call) { variant("s") { string("Europe/Berlin") } } },
            "Display" to {
                mock.reply(call) {
                    variant("(so)") {
                        align(PAIR)
                        string("1")
                        string(SESSION)
                    }
                }
            },
            "Locale" to {
                mock.reply(call) { variant("as") { strings(listOf("LANG=de_DE.UTF-8", "LANGUAGE=de:en")) } }
            },
        )
        values[reader.string()]?.invoke()
    }

    @Suppress("MissingUseCall")
    private fun inhibit(mock: DbusMock, call: DbusMessage) {
        if (isSilent) return
        val isPortal = call.signature == "sua{sv}"
        if (isRefusingInhibit) mock.refuse(call)
        if (!isRefusingInhibit && isPortal) mock.reply(call) { string(HANDLE) }
        if (!isRefusingInhibit && !isPortal) mock.reply(call, fds = listOf(UnixFd(STDERR) {})) { fd(0) }
    }
}
