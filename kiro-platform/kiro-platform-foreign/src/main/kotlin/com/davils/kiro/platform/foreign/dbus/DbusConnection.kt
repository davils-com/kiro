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
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration

private const val LINE_LIMIT: Int = 1_024

private const val LINE_FEED: Byte = 0x0A

private const val UNKNOWN_METHOD: String = "org.freedesktop.DBus.Error.UnknownMethod"

private const val TOO_LARGE: String = "org.freedesktop.DBus.Error.LimitsExceeded"

private const val MAX_KEPT: Int = 256

/**
 * A connection to a bus over its socket. Calls may run at once; an answer finds its call by the serial. Descriptors
 * travel only when the transport passes them and the bus agreed to `NEGOTIATE_UNIX_FD`; one that nobody takes, such as
 * on a late answer, is closed. A handler that fails loses only its own message, and a message larger than the limit of
 * the connection is passed over in pieces and lost alone; only a message that breaks the protocol ends the connection.
 *
 * @since 1.0.0
 */
@DavilsInternal
public class DbusConnection private constructor(
    private val transport: DbusTransport,
    private val dispatcher: CoroutineDispatcher,
    private val timeout: Duration,
    private val limit: Int,
) {
    private val writing: Mutex = Mutex()
    private val waiting: MutableMap<Int, DbusWaiter> = ConcurrentHashMap()
    private var lastSerial: Int = 0

    /**
     * Whether descriptors travel on this connection.
     *
     * @since 1.0.0
     */
    @Volatile
    public var isPassingFds: Boolean = false
        private set

    /**
     * Calls a method and waits for its answer, at most as long as the timeout of the connection.
     *
     * @param call the call.
     * @param onLate is handed an answer that came after the caller had left, whether its time ran out or it was
     * cancelled, so that what the service granted can be given back. It runs on the thread that reads and must not
     * block it; the connection closes the descriptors of the answer afterwards.
     * @return the answer, or `null` if the service refused the call, did not answer in time, answered with more than
     * the connection takes, or the connection ended.
     * @since 1.0.0
     */
    public suspend fun call(call: DbusCall, onLate: ((DbusMessage) -> Unit)? = null): DbusMessage? {
        val answer = answer(call, onLate)
        if (answer?.type == DbusMessage.REPLY) return answer
        answer?.closeFds()
        return null
    }

    /**
     * Calls a method and waits for its answer or its refusal, at most as long as the timeout of the connection.
     *
     * @param call the call; its descriptors are refused unless [isPassingFds].
     * @param onLate is handed an answer or a refusal that came after the caller had left, as [call] does.
     * @return the answer, or the refusal with its [DbusMessage.errorName], or `null` if the service did not answer in
     * time, answered with more than the connection takes, the call could not be sent or the connection ended.
     * @since 1.0.0
     */
    public suspend fun answer(call: DbusCall, onLate: ((DbusMessage) -> Unit)? = null): DbusMessage? {
        if (call.fds.isNotEmpty() && !isPassingFds) return null
        val waiter = DbusWaiter(onLate)
        var isSent = true
        var found: DbusMessage? = null
        try {
            val replied = attempted { withTimeoutOrNull(timeout) { replyOf(call, waiter) } }
            isSent = replied.isSuccess
            found = replied.getOrNull()
        } finally {
            if (found == null) waiter.leave()
            val isKept = found == null && isSent && waiter.isKept && waiting.size <= MAX_KEPT
            if (!isKept) forget(waiter)
        }
        return found?.takeIf { reply -> reply.type == DbusMessage.REPLY || reply.type == DbusMessage.ERROR }
    }

    /**
     * Answers a call that came in. A call whose sender waits for no answer gets none.
     *
     * @param call the call.
     * @param signature the types of the arguments, empty for none.
     * @param write writes the arguments.
     * @return whether the answer was sent, or none is expected.
     * @since 1.0.0
     */
    public suspend fun reply(call: DbusMessage, signature: String = "", write: DbusWriter.() -> Unit = {}): Boolean {
        if (!call.isAnswerExpected) return true
        val fields = answerTo(call)
        if (signature.isNotEmpty()) fields[DbusMessage.SIGNATURE] = signature
        return sent(type = DbusMessage.REPLY, fields = fields, write = write)
    }

    /**
     * Refuses a call that came in. A call whose sender waits for no answer gets none.
     *
     * @param call the call.
     * @param name the name of the error, such as `org.freedesktop.DBus.Error.InvalidArgs`.
     * @return whether the refusal was sent, or none is expected.
     * @since 1.0.0
     */
    public suspend fun refuse(call: DbusMessage, name: String): Boolean {
        if (!call.isAnswerExpected) return true
        val fields = answerTo(call)
        fields[DbusMessage.ERROR_NAME] = name
        return sent(type = DbusMessage.ERROR, fields = fields)
    }

    /**
     * Sends a signal to everyone who listens for it.
     *
     * @param path the object it comes from.
     * @param interfaceName its interface.
     * @param member its name.
     * @param signature the types of the arguments, empty for none.
     * @param write writes the arguments.
     * @return whether it was sent.
     * @since 1.0.0
     */
    public suspend fun emit(
        path: String,
        interfaceName: String,
        member: String,
        signature: String = "",
        write: DbusWriter.() -> Unit = {},
    ): Boolean {
        val fields = buildMap<Int, Any> {
            this[DbusMessage.PATH] = path
            this[DbusMessage.INTERFACE] = interfaceName
            this[DbusMessage.MEMBER] = member
            if (signature.isNotEmpty()) this[DbusMessage.SIGNATURE] = signature
        }
        return sent(type = DbusMessage.SIGNAL, fields = fields, write = write)
    }

    /**
     * Begins to read from the bus. It must run before the first [call]. The handlers run on the thread that reads and
     * must not block it; one that fails loses its message and nothing else. The connection ends with the scope.
     *
     * @param scope the scope the reading runs in.
     * @param onCall is handed every call of another process; `true` means that it took the call with its descriptors
     * and answers with [reply] or [refuse], `false` that nobody knows the method, which the connection then answers.
     * @param onClosed runs once when the connection ended, whether the bus or [close] ended it.
     * @param onSkipped is handed the header of every signal that was larger than the connection takes, without its
     * arguments and descriptors.
     * @param onSignal is handed every signal and owns its descriptors.
     * @since 1.0.0
     */
    @OptIn(DelicateCoroutinesApi::class)
    public fun listen(
        scope: CoroutineScope,
        onCall: (DbusMessage) -> Boolean = { false },
        onClosed: () -> Unit = {},
        onSkipped: (DbusMessage) -> Unit = {},
        onSignal: (DbusMessage) -> Unit,
    ) {
        val handlers = DbusHandlers(onCall = onCall, onSkipped = onSkipped, onSignal = onSignal)
        val _ = scope.launch(context = dispatcher, start = CoroutineStart.ATOMIC) {
            val guard = launch(start = CoroutineStart.UNDISPATCHED) { closedAtTheEnd() }
            try {
                val _ = attempted { while (true) handle(transport.read(DbusMessage.PREFIX), handlers) }
            } finally {
                guard.cancel()
                close()
                val _ = isolated(onClosed)
            }
        }
    }

    /**
     * Closes the socket and every descriptor nobody took; every call that waits ends without an answer.
     *
     * @since 1.0.0
     */
    public fun close() {
        transport.close()
        waiting.values.forEach(DbusWaiter::end)
    }

    /**
     * Shows whether descriptors travel.
     *
     * @return the connection as text.
     * @since 1.0.0
     */
    override fun toString(): String = "DbusConnection(isPassingFds=$isPassingFds, waiting=${waiting.size})"

    private suspend fun closedAtTheEnd() {
        try {
            awaitCancellation()
        } finally {
            close()
        }
    }

    private fun forget(waiter: DbusWaiter) {
        val _ = waiting.values.remove(waiter)
    }

    private suspend fun replyOf(call: DbusCall, waiter: DbusWaiter): DbusMessage? {
        writing.withLock {
            val serial = ++lastSerial
            waiting[serial] = waiter
            write(call.message(serial))
        }
        return waiter.answer.await()
    }

    private fun answerTo(call: DbusMessage): MutableMap<Int, Any> {
        val fields = mutableMapOf<Int, Any>(DbusMessage.REPLY_SERIAL to call.serial)
        call.sender?.let { sender -> fields[DbusMessage.DESTINATION] = sender }
        return fields
    }

    private suspend fun sent(type: Int, fields: Map<Int, Any>, write: DbusWriter.() -> Unit = {}): Boolean {
        val sent = attempted {
            val writer = DbusWriter().apply(write)
            val body = writer.toByteArray()
            writing.withLock {
                write(DbusMessage(type = type, serial = ++lastSerial, fields = fields, body = body))
            }
        }
        return sent.isSuccess
    }

    private suspend fun handle(prefix: ByteArray, handlers: DbusHandlers) {
        val frame = DbusFrame(prefix)
        if (!frame.isWithin(limit)) return skip(frame, handlers)
        val message = received(prefix, frame)
        when (message.type) {
            DbusMessage.SIGNAL -> isolated { handlers.onSignal(message) }.onFailure { message.closeFds() }
            DbusMessage.CALL -> called(message, handlers.onCall)
            DbusMessage.REPLY, DbusMessage.ERROR -> answered(message)
        }
    }

    private suspend fun skip(frame: DbusFrame, handlers: DbusHandlers) {
        val message = DbusLeftover(frame, transport).skipped()
        fdsOf(message.unixFds).forEach(UnixFd::close)
        when (message.type) {
            DbusMessage.SIGNAL -> {
                val _ = isolated { handlers.onSkipped(message) }
            }

            DbusMessage.CALL -> {
                val _ = refuse(message, TOO_LARGE)
            }

            DbusMessage.REPLY, DbusMessage.ERROR -> {
                message.replyTo?.let(waiting::remove)?.end()
            }
        }
    }

    private fun received(prefix: ByteArray, frame: DbusFrame): DbusMessage {
        val bytes = prefix + transport.read((frame.header + frame.body).toInt())
        val fds = fdsOf(DbusMessage.fdsOf(bytes))
        val message = runCatching { DbusMessage.decoded(bytes, fds) }
        message.onFailure { fds.forEach(UnixFd::close) }
        return message.getOrThrow()
    }

    private fun fdsOf(count: Int): List<UnixFd> {
        if (count > 0 && !isPassingFds) throw DbusException("The bus sent descriptors it did not agree to")
        if (count !in 0..ControlMessages.MAX_FDS) throw DbusException("A message names too many descriptors")
        return transport.takeFds(count)
    }

    private suspend fun called(message: DbusMessage, onCall: (DbusMessage) -> Boolean) {
        val taken = isolated { onCall(message) }
        if (taken.getOrDefault(false)) return
        message.closeFds()
        val _ = refuse(message, UNKNOWN_METHOD)
    }

    private fun answered(message: DbusMessage) {
        val waiter = message.replyTo?.let(waiting::remove) ?: return message.closeFds()
        waiter.take(message)
    }

    private suspend fun write(message: DbusMessage) {
        val bytes = message.encoded()
        withContext(NonCancellable + dispatcher) {
            val watchdog = launch(start = CoroutineStart.UNDISPATCHED) {
                delay(timeout)
                transport.close()
            }
            try {
                transport.write(bytes, message.fds)
            } finally {
                watchdog.cancel()
            }
        }
    }

    private fun send(text: String) {
        transport.write(text.encodeToByteArray())
    }

    private fun authenticate() {
        transport.write(byteArrayOf(0))
        send("AUTH EXTERNAL\r\n")
        expect("DATA")
        send("DATA\r\n")
        expect("OK")
        if (transport.isPassingFds) {
            send("NEGOTIATE_UNIX_FD\r\n")
            isPassingFds = lineOf().startsWith("AGREE_UNIX_FD")
        }
        send("BEGIN\r\n")
    }

    private fun expect(command: String) {
        if (!lineOf().startsWith(command)) throw DbusException("The bus refused the authentication")
    }

    private fun lineOf(): String {
        val line = mutableListOf<Byte>()
        while (line.lastOrNull() != LINE_FEED) {
            if (line.size > LINE_LIMIT) throw DbusException("The bus answers with an endless line")
            line += transport.read(1).first()
        }
        return line.toByteArray().decodeToString()
    }

    /**
     * Opens connections.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Connects to the bus and authenticates as the user of the process.
         *
         * @param path the path of the socket.
         * @param dispatcher runs what blocks.
         * @param timeout how long the opening and every call may take.
         * @param limit how many bytes the arguments, and how many the header, of a message may take; a larger one is
         * left out.
         * @param connector the way to the socket, [DbusConnectors.channel] unless descriptors must travel.
         * @return the connection, or `null` if the bus refused it or did not answer in time. A socket that connects
         * later is closed.
         * @since 1.0.0
         */
        @Suppress("MissingUseCall")
        public suspend fun open(
            path: FilePath,
            dispatcher: CoroutineDispatcher,
            timeout: Duration,
            limit: Int = DbusMessage.MAX_SIZE,
            connector: DbusConnector = DbusConnectors.channel,
        ): DbusConnection? {
            val opening = DbusOpening()
            val connecting = CoroutineScope(dispatcher).async {
                runInterruptible {
                    val transport = connector.connect(path)
                    opening.opened(transport)
                    val opened = DbusConnection(
                        transport = transport,
                        dispatcher = dispatcher,
                        timeout = timeout,
                        limit = limit,
                    )
                    opened.authenticate()
                    opened
                }
            }
            var connection: DbusConnection? = null
            try {
                connection = attempted { withTimeoutOrNull(timeout) { connecting.await() } }.getOrNull()
            } finally {
                if (connection == null) opening.giveUp()
                connecting.cancel()
            }
            return connection
        }
    }
}
