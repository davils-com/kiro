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

import com.davils.katalog.files.Disk
import com.davils.katalog.files.withTempDirectory
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CompletableDeferred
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
import java.util.concurrent.CopyOnWriteArrayList

private const val ADDRESS: String = "DBUS_SESSION_BUS_ADDRESS"

private const val OWNER: String = ":1.7"

/**
 * A session bus for tests that listens on a socket of its own and takes one connection after the other.
 *
 * @param greeting what it answers to the authentication, such as `OK 1234`.
 * @param dispatcher runs what blocks.
 * @param answer answers a call with [reply] or [refuse], or with nothing at all.
 * @constructor Creates the bus; [start] begins to listen.
 * @since 1.0.0
 */
@DavilsInternal
public class DbusMock(
    private val greeting: String = "OK 1234",
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val answer: DbusMock.(DbusMessage) -> Unit,
) : AutoCloseable {
    private val server: ServerSocketChannel = ServerSocketChannel.open(StandardProtocolFamily.UNIX)
    private val received: MutableList<DbusMessage> = CopyOnWriteArrayList()

    @Volatile
    private var socket: String? = null

    @Volatile
    private var client: SocketChannel? = null

    /**
     * The calls so far.
     *
     * @since 1.0.0
     */
    public val calls: List<DbusMessage> get() = received

    /**
     * An environment whose session bus is this one, once it listens.
     *
     * @since 1.0.0
     */
    public val environment: (String) -> String? =
        { name -> socket?.takeIf { name == ADDRESS }?.let { path -> "unix:path=$path" } }

    /**
     * Returns the calls of one method.
     *
     * @param member the name of the method.
     * @return the calls, the oldest first.
     * @since 1.0.0
     */
    public fun callsOf(member: String): List<DbusMessage> = calls.filter { call -> call.member == member }

    /**
     * Creates a directory for the socket and begins to listen.
     *
     * @param scope the scope the bus runs in.
     * @since 1.0.0
     */
    public suspend fun start(scope: CoroutineScope) {
        val bound = CompletableDeferred<String>()
        val serving = scope.launch(dispatcher) {
            Disk(dispatcher).withTempDirectory(prefix = "kiro") { directory ->
                val path = "${directory.path.resolve("bus")}"
                val _ = server.bind(UnixDomainSocketAddress.of(path))
                val _ = bound.complete(path)
                listen()
            }
        }
        val _ = serving.invokeOnCompletion { cause ->
            val _ = bound.completeExceptionally(cause ?: ClosedChannelException())
        }
        socket = bound.await()
    }

    /**
     * Answers a call.
     *
     * @param call the call.
     * @param write writes the answer.
     * @since 1.0.0
     */
    public fun reply(call: DbusMessage, write: DbusWriter.() -> Unit = {}) {
        val fields = mapOf(DbusMessage.REPLY_SERIAL to call.serial, DbusMessage.SENDER to OWNER)
        val body = DbusWriter().apply(write)
        send(DbusMessage(type = DbusMessage.REPLY, serial = 1, fields = fields, body = body.toByteArray()).encoded())
    }

    /**
     * Refuses a call.
     *
     * @param call the call.
     * @since 1.0.0
     */
    public fun refuse(call: DbusMessage) {
        val fields = mapOf(DbusMessage.REPLY_SERIAL to call.serial, DbusMessage.SENDER to OWNER)
        send(DbusMessage(type = DbusMessage.ERROR, serial = 1, fields = fields).encoded())
    }

    /**
     * Sends a signal.
     *
     * @param path the object it comes from.
     * @param interfaceName its interface.
     * @param member its name.
     * @param sender who sends it.
     * @param write writes its arguments.
     * @since 1.0.0
     */
    public fun signal(
        path: String,
        interfaceName: String,
        member: String,
        sender: String = OWNER,
        write: DbusWriter.() -> Unit = {},
    ) {
        val fields = mapOf(
            DbusMessage.PATH to path,
            DbusMessage.INTERFACE to interfaceName,
            DbusMessage.MEMBER to member,
            DbusMessage.SENDER to sender,
        )
        val body = DbusWriter().apply(write)
        send(DbusMessage(type = DbusMessage.SIGNAL, serial = 1, fields = fields, body = body.toByteArray()).encoded())
    }

    /**
     * Sends bytes as they are, such as a message that is broken.
     *
     * @param bytes the bytes.
     * @since 1.0.0
     */
    public fun send(bytes: ByteArray) {
        val _ = client?.write(ByteBuffer.wrap(bytes))
    }

    /**
     * Closes the connection and the socket, whose directory is deleted then.
     *
     * @since 1.0.0
     */
    override fun close() {
        client?.close()
        server.close()
    }

    /**
     * Shows the number of calls.
     *
     * @return the bus as text.
     * @since 1.0.0
     */
    override fun toString(): String = "DbusMock(calls=${calls.size})"

    private fun listen() {
        while (server.isOpen) {
            try {
                serve(server.accept())
            } catch (_: ClosedChannelException) {
                client = null
            }
        }
    }

    private fun serve(channel: SocketChannel) {
        client = channel
        val _ = read(channel, 1)
        line(channel)
        send("DATA\r\n".encodeToByteArray())
        line(channel)
        send("$greeting\r\n".encodeToByteArray())
        line(channel)
        while (true) {
            val call = receive(channel)
            received += call
            answer(call)
        }
    }

    private fun receive(channel: SocketChannel): DbusMessage {
        val prefix = read(channel, DbusMessage.PREFIX)
        return DbusMessage.decoded(prefix + read(channel, DbusMessage.remainderOf(prefix)))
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
