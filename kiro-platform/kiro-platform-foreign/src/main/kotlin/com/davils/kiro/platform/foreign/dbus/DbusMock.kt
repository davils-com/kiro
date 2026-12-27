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
import kotlinx.coroutines.withTimeoutOrNull
import java.nio.channels.ClosedChannelException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val OWNER: String = ":1.7"

private const val FAILED: String = "org.freedesktop.DBus.Error.Failed"

private const val LINE_LIMIT: Int = 1_024

private const val FIRST_SERIAL: Int = 1_000

/**
 * A bus for tests that listens on a socket of its own and takes one connection after the other. It acts as the
 * session bus or as the system bus, and passes descriptors when it is asked to. A [connector] leads to it without a
 * socket.
 *
 * @param greeting what it answers to the authentication, such as `OK 1234`.
 * @param dispatcher runs what blocks.
 * @param bus the bus whose variable [environment] answers.
 * @param isPassingFds whether it agrees to `NEGOTIATE_UNIX_FD` and passes descriptors: over its socket on Linux and
 *   macOS only, over its [connector] on every system.
 * @param answer answers a call with [reply] or [refuse], or with nothing at all.
 * @constructor Creates the bus; [start] begins to listen.
 * @since 1.0.0
 */
@DavilsInternal
public class DbusMock(
    private val greeting: String = "OK 1234",
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    bus: DbusBus = DbusBus.Session,
    private val isPassingFds: Boolean = false,
    private val answer: DbusMock.(DbusMessage) -> Unit,
) : AutoCloseable {
    private val received: MutableList<DbusMessage> = CopyOnWriteArrayList()
    private val heard: MutableList<DbusMessage> = CopyOnWriteArrayList()
    private val asked: MutableMap<Int, CompletableDeferred<DbusMessage>> = ConcurrentHashMap()
    private val serial: AtomicInteger = AtomicInteger(FIRST_SERIAL)

    @Volatile
    private var socket: String? = null

    @Volatile
    private var listener: DbusListener? = null

    @Volatile
    private var client: DbusTransport? = null

    @Volatile
    private var isClosed: Boolean = false

    /**
     * The calls so far, with the descriptors that came with them, which [close] closes.
     *
     * @since 1.0.0
     */
    public val calls: List<DbusMessage> get() = received

    /**
     * The signals the application sent so far.
     *
     * @since 1.0.0
     */
    public val signals: List<DbusMessage> get() = heard

    /**
     * An environment whose bus of the kind [bus] is this one, once it listens.
     *
     * @since 1.0.0
     */
    public val environment: (String) -> String? =
        { name -> socket?.takeIf { name == bus.variable }?.let { path -> "unix:path=$path" } }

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
                val opened = listenerOf(path)
                listener = opened
                val _ = bound.complete(path)
                opened.use(::listen)
            }
        }
        val _ = serving.invokeOnCompletion { cause ->
            val _ = bound.completeExceptionally(cause ?: ClosedChannelException())
        }
        socket = bound.await()
    }

    /**
     * Leads to this bus within the process, without a socket. When the bus passes descriptors, it does so on every
     * system. A new connection takes the place of the one before.
     *
     * @param scope the scope the bus runs in.
     * @return the connector, for [DbusConnection.open].
     * @since 1.0.0
     */
    @Suppress("MissingUseCall")
    public fun connector(scope: CoroutineScope): DbusConnector = DbusConnector { _ ->
        val toBus = LinkedBlockingQueue<PipeChunk>()
        val toClient = LinkedBlockingQueue<PipeChunk>()
        serveOn(scope, PipeTransport(isPassingFds = isPassingFds, inbox = toBus, outbox = toClient) {})
        PipeTransport(isPassingFds = isPassingFds, inbox = toClient, outbox = toBus) {}
    }

    /**
     * Answers a call.
     *
     * @param call the call.
     * @param fds the descriptors the answer carries; the caller still owns them.
     * @param write writes the answer.
     * @since 1.0.0
     */
    public fun reply(call: DbusMessage, fds: List<UnixFd> = emptyList(), write: DbusWriter.() -> Unit = {}) {
        val fields = buildMap {
            this[DbusMessage.REPLY_SERIAL] = call.serial
            this[DbusMessage.SENDER] = OWNER
            if (fds.isNotEmpty()) this[DbusMessage.UNIX_FDS] = fds.size
        }
        val writer = DbusWriter().apply(write)
        val body = writer.toByteArray()
        send(DbusMessage(type = DbusMessage.REPLY, serial = 1, fields = fields, body = body).encoded(), fds)
    }

    /**
     * Refuses a call.
     *
     * @param call the call.
     * @param name the name of the error.
     * @since 1.0.0
     */
    public fun refuse(call: DbusMessage, name: String = FAILED) {
        val fields = mapOf(
            DbusMessage.REPLY_SERIAL to call.serial,
            DbusMessage.SENDER to OWNER,
            DbusMessage.ERROR_NAME to name,
        )
        send(DbusMessage(type = DbusMessage.ERROR, serial = 1, fields = fields).encoded())
    }

    /**
     * Calls a method of the application, as another process on the bus does, and waits for its answer.
     *
     * @param path the object.
     * @param interfaceName its interface.
     * @param member the name of the method.
     * @param sender who calls.
     * @param flags the flags of the call, such as [DbusMessage.NO_REPLY].
     * @param timeout how long it waits.
     * @param signature the types of the arguments, empty for none.
     * @param write writes the arguments.
     * @return the answer or the refusal, or `null` if none came in time.
     * @since 1.0.0
     */
    public suspend fun call(
        path: String,
        interfaceName: String,
        member: String,
        sender: String = OWNER,
        flags: Int = 0,
        timeout: Duration = 5.seconds,
        signature: String = "",
        write: DbusWriter.() -> Unit = {},
    ): DbusMessage? {
        val fields = buildMap<Int, Any> {
            this[DbusMessage.PATH] = path
            this[DbusMessage.INTERFACE] = interfaceName
            this[DbusMessage.MEMBER] = member
            this[DbusMessage.SENDER] = sender
            if (signature.isNotEmpty()) this[DbusMessage.SIGNATURE] = signature
        }
        val number = serial.incrementAndGet()
        val answer = CompletableDeferred<DbusMessage>()
        asked[number] = answer
        val writer = DbusWriter().apply(write)
        val body = writer.toByteArray()
        val message = DbusMessage(
            type = DbusMessage.CALL,
            serial = number,
            fields = fields,
            body = body,
            flags = flags,
        )
        send(message.encoded())
        return withTimeoutOrNull(timeout) { answer.await() }
    }

    /**
     * Sends a signal.
     *
     * @param path the object it comes from.
     * @param interfaceName its interface.
     * @param member its name.
     * @param sender who sends it.
     * @param fds the descriptors the signal carries; the caller still owns them.
     * @param write writes its arguments.
     * @since 1.0.0
     */
    public fun signal(
        path: String,
        interfaceName: String,
        member: String,
        sender: String = OWNER,
        fds: List<UnixFd> = emptyList(),
        write: DbusWriter.() -> Unit = {},
    ) {
        val fields = buildMap {
            this[DbusMessage.PATH] = path
            this[DbusMessage.INTERFACE] = interfaceName
            this[DbusMessage.MEMBER] = member
            this[DbusMessage.SENDER] = sender
            if (fds.isNotEmpty()) this[DbusMessage.UNIX_FDS] = fds.size
        }
        val writer = DbusWriter().apply(write)
        val body = writer.toByteArray()
        send(DbusMessage(type = DbusMessage.SIGNAL, serial = 1, fields = fields, body = body).encoded(), fds)
    }

    /**
     * Sends bytes as they are, such as a message that is broken, with descriptors.
     *
     * @param bytes the bytes.
     * @param fds the descriptors; the caller still owns them.
     * @since 1.0.0
     */
    public fun send(bytes: ByteArray, fds: List<UnixFd> = emptyList()) {
        client?.write(bytes, fds)
    }

    /**
     * Closes the connection, the socket, whose directory is deleted then, and the descriptors of the calls.
     *
     * @since 1.0.0
     */
    override fun close() {
        isClosed = true
        client?.close()
        listener?.close()
        received.forEach(DbusMessage::closeFds)
    }

    /**
     * Shows the number of calls.
     *
     * @return the bus as text.
     * @since 1.0.0
     */
    override fun toString(): String = "DbusMock(calls=${calls.size})"

    internal fun serveOn(scope: CoroutineScope, transport: DbusTransport) {
        client = transport
        val _ = scope.launch(dispatcher) {
            val _ = runCatching { serve(transport) }
            transport.close()
        }
    }

    private fun listenerOf(path: String): DbusListener {
        if (isPassingFds) return FdListener(path)
        return ChannelListener(path)
    }

    @Suppress("MissingUseCall")
    private fun listen(listener: DbusListener) {
        while (!isClosed) {
            val accepted = listener.accept() ?: return
            client = accepted
            val _ = runCatching { serve(accepted) }
            accepted.close()
            client = null
        }
    }

    private fun serve(transport: DbusTransport) {
        val _ = transport.read(1)
        val _ = lineOf(transport)
        send("DATA\r\n".encodeToByteArray())
        val _ = lineOf(transport)
        send("$greeting\r\n".encodeToByteArray())
        negotiate(transport)
        while (!isClosed) {
            handle(receive(transport))
        }
    }

    private fun handle(message: DbusMessage) {
        when (message.type) {
            DbusMessage.SIGNAL -> {
                heard += message
            }

            DbusMessage.CALL -> {
                received += message
                answer(message)
            }

            DbusMessage.REPLY, DbusMessage.ERROR -> {
                val _ = message.replyTo?.let(asked::remove)?.complete(message)
            }
        }
    }

    private tailrec fun negotiate(transport: DbusTransport) {
        val line = lineOf(transport)
        if (!line.startsWith("NEGOTIATE_UNIX_FD")) return
        val agreement = "AGREE_UNIX_FD".takeIf { isPassingFds } ?: "ERROR"
        send("$agreement\r\n".encodeToByteArray())
        negotiate(transport)
    }

    private fun receive(transport: DbusTransport): DbusMessage {
        val prefix = transport.read(DbusMessage.PREFIX)
        val bytes = prefix + transport.read(DbusMessage.remainderOf(prefix))
        val fds = transport.takeFds(DbusMessage.fdsOf(bytes))
        return DbusMessage.decoded(bytes, fds)
    }

    private fun lineOf(transport: DbusTransport): String {
        val line = mutableListOf<Byte>()
        while (line.lastOrNull() != '\n'.code.toByte()) {
            if (line.size > LINE_LIMIT) throw ClosedChannelException()
            line += transport.read(1).first()
        }
        return line.toByteArray().decodeToString()
    }
}
