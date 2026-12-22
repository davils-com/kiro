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

package com.davils.kiro.ui.window.notification.linux.fixture

import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kiro.platform.foreign.dbus.DbusReader
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineScope
import java.util.concurrent.atomic.AtomicInteger

private const val SERVICE: String = "org.freedesktop.Notifications"

internal class FakeBus(
    private val capabilities: List<String>?,
    greeting: String,
    private val settings: MutableMap<String, DbusWriter.() -> Unit> = mutableMapOf(),
    isSilent: (DbusMessage) -> Boolean = { false },
    private val beforeReply: DbusMock.(DbusMessage) -> Unit = {},
) : AutoCloseable {
    private val numbers: AtomicInteger = AtomicInteger()
    private val bus: DbusMock = DbusMock(greeting = greeting) { call -> if (!isSilent(call)) answer(call) }

    val environment: (String) -> String? get() = bus.environment

    fun callsOf(member: String): List<DbusMessage> = bus.callsOf(member)

    fun readerOf(member: String): DbusReader {
        val call = callsOf(member).last()
        return call.reader()
    }

    suspend fun start(scope: CoroutineScope) {
        bus.start(scope)
    }

    fun signal(member: String, number: Int, sender: String = ":1.7", write: DbusWriter.() -> Unit) {
        bus.signal(path = "/org/freedesktop/Notifications", interfaceName = SERVICE, member = member, sender = sender) {
            int(number)
            write()
        }
    }

    fun send(bytes: ByteArray) {
        bus.send(bytes)
    }

    override fun close() {
        bus.close()
    }

    private fun DbusMock.answer(call: DbusMessage) {
        if (call.member == "GetCapabilities" && capabilities == null) return
        if (call.member == "Read") return setting(call)
        beforeReply(call)
        reply(call) {
            when (call.member) {
                "Hello" -> string(":1.42")
                "GetCapabilities" -> strings(capabilities.orEmpty())
                "Notify" -> int(numbers.incrementAndGet())
            }
        }
    }

    private fun DbusMock.setting(call: DbusMessage) {
        val reader = call.reader()
        val value = settings["${reader.string()} ${reader.string()}"]
        value?.let { write -> reply(call, write = write) } ?: refuse(call)
    }
}
