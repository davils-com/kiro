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

package com.davils.kiro.ui.window.notification.linux.fixture

import com.davils.kiro.ui.window.notification.linux.internal.DbusMessage
import com.davils.kiro.ui.window.notification.linux.internal.DbusReader
import com.davils.kiro.ui.window.notification.linux.internal.DbusWriter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.StandardProtocolFamily
import java.net.UnixDomainSocketAddress
import java.nio.ByteBuffer
import java.nio.channels.ClosedChannelException
import java.nio.channels.ServerSocketChannel
import java.nio.channels.SocketChannel
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger

private const val OWNER: String = ":1.7"

internal class FakeBus(
    private val capabilities: List<String>?,
    private val greeting: String,
    private val settings: MutableMap<String, DbusWriter.() -> Unit> = mutableMapOf(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AutoCloseable {
    private val directory: Path = Files.createTempDirectory("kiro")
    private val path: Path = directory.resolve("bus")
    private val server: ServerSocketChannel = ServerSocketChannel.open(StandardProtocolFamily.UNIX)
    private val numbers: AtomicInteger = AtomicInteger()

    @Volatile
    private var client: SocketChannel? = null

    val calls: MutableList<DbusMessage> = CopyOnWriteArrayList()

    val environment: (String) -> String? =
        { name -> "unix:path=$path".takeIf { name == "DBUS_SESSION_BUS_ADDRESS" } }

    fun callsOf(member: String): List<DbusMessage> = calls.filter { call -> call.member == member }

    fun readerOf(member: String): DbusReader {
        val call = callsOf(member).last()
        return call.reader()
    }

    fun start(scope: CoroutineScope) {
        val _ = server.bind(UnixDomainSocketAddress.of(path))
        val _ = scope.launch(dispatcher) {
            try {
                serve(server.accept())
            } catch (_: ClosedChannelException) {
                client = null
            }
        }
    }

    fun signal(member: String, number: Int, sender: String = OWNER, write: DbusWriter.() -> Unit) {
        val body = DbusWriter()
        body.int(number)
        body.write()
        val fields = mapOf(
            DbusMessage.PATH to "/org/freedesktop/Notifications",
            DbusMessage.INTERFACE to "org.freedesktop.Notifications",
            DbusMessage.MEMBER to member,
            DbusMessage.SENDER to sender,
        )
        send(DbusMessage(type = DbusMessage.SIGNAL, serial = 1, fields = fields, body = body.toByteArray()).encoded())
    }

    fun send(bytes: ByteArray) {
        val _ = client?.write(ByteBuffer.wrap(bytes))
    }

    override fun close() {
        client?.close()
        server.close()
        val _ = Files.deleteIfExists(path)
        val _ = Files.deleteIfExists(directory)
    }

    private fun serve(channel: SocketChannel) {
        client = channel
        val _ = read(channel, 1)
        line(channel)
        send("DATA\r\n".encodeToByteArray())
        line(channel)
        send("$greeting\r\n".encodeToByteArray())
        line(channel)
        while (true) answer(receive(channel))
    }

    private fun receive(channel: SocketChannel): DbusMessage {
        val prefix = read(channel, DbusMessage.PREFIX)
        return DbusMessage.decoded(prefix + read(channel, DbusMessage.remainderOf(prefix)))
    }

    private fun answer(call: DbusMessage) {
        calls += call
        val body = DbusWriter()
        val setting = settingOf(call)
        if (call.member == "Read" && setting == null) return refuse(call)
        setting?.invoke(body)
        when (call.member) {
            "Hello" -> body.string(":1.42")
            "GetCapabilities" -> body.strings(capabilities ?: return)
            "Notify" -> body.int(numbers.incrementAndGet())
        }
        val fields = mapOf(DbusMessage.REPLY_SERIAL to call.serial, DbusMessage.SENDER to OWNER)
        send(DbusMessage(type = DbusMessage.REPLY, serial = 1, fields = fields, body = body.toByteArray()).encoded())
    }

    private fun settingOf(call: DbusMessage): (DbusWriter.() -> Unit)? {
        if (call.member != "Read") return null
        val reader = call.reader()
        return settings["${reader.string()} ${reader.string()}"]
    }

    private fun refuse(call: DbusMessage) {
        val fields = mapOf(DbusMessage.REPLY_SERIAL to call.serial, DbusMessage.SENDER to OWNER)
        send(DbusMessage(type = DbusMessage.ERROR, serial = 1, fields = fields).encoded())
    }

    private fun line(channel: SocketChannel) {
        var last = 0
        while (last != '\n'.code) {
            val bytes = read(channel, 1)
            last = bytes.first().toInt()
        }
    }

    private fun read(channel: SocketChannel, count: Int): ByteArray {
        val buffer = ByteBuffer.allocate(count)
        while (buffer.hasRemaining()) if (channel.read(buffer) < 0) throw ClosedChannelException()
        return buffer.array()
    }
}
