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
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration

private const val LINE_LIMIT: Int = 1_024

private const val LINE_FEED: Byte = 0x0A

private const val UNKNOWN_METHOD: String = "org.freedesktop.DBus.Error.UnknownMethod"

/**
 * A connection to a bus over its socket. Calls may run at once; an answer finds its call by the serial. Descriptors
 * travel only when the transport passes them and the bus agreed to `NEGOTIATE_UNIX_FD`; one that nobody takes, such as
 * on a late answer, is closed. A handler that fails loses only its own message.
 *
 * @since 1.0.0
 */
@DavilsInternal
public class DbusConnection private constructor(
    private val transport: DbusTransport,
    private val dispatcher: CoroutineDispatcher,
    private val timeout: Duration,
) {
    private val writing: Mutex = Mutex()
    private val waiting: MutableMap<Int, CompletableFuture<DbusMessage?>> = ConcurrentHashMap()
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
     * @return the answer, or `null` if the service refused the call, did not answer in time or the connection ended.
     * @since 1.0.0
     */
    public suspend fun call(call: DbusCall): DbusMessage? {
        val answer = answer(call)
        if (answer?.type == DbusMessage.REPLY) return answer
        answer?.closeFds()
        return null
    }

    /**
     * Calls a method and waits for its answer or its refusal, at most as long as the timeout of the connection.
     *
     * @param call the call; its descriptors are refused unless [isPassingFds].
     * @return the answer, or the refusal with its [DbusMessage.errorName], or `null` if the service did not answer in
     * time, the call could not be sent or the connection ended.
     * @since 1.0.0
     */
    public suspend fun answer(call: DbusCall): DbusMessage? {
        if (call.fds.isNotEmpty() && !isPassingFds) return null
        val answer = CompletableFuture<DbusMessage?>()
        var found: DbusMessage? = null
        try {
            val replied = attempted { withTimeoutOrNull(timeout) { replyOf(call, answer) } }
            found = replied.getOrNull()
        } finally {
            val _ = waiting.values.remove(answer)
            if (found == null && !answer.complete(null)) late(answer)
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
     * @param onSignal is handed every signal and owns its descriptors.
     * @since 1.0.0
     */
    @OptIn(DelicateCoroutinesApi::class)
    public fun listen(
        scope: CoroutineScope,
        onCall: (DbusMessage) -> Boolean = { false },
        onClosed: () -> Unit = {},
        onSignal: (DbusMessage) -> Unit,
    ) {
        val _ = scope.launch(context = dispatcher, start = CoroutineStart.ATOMIC) {
            val guard = launch(start = CoroutineStart.UNDISPATCHED) { closedAtTheEnd() }
            try {
                val _ = attempted { while (true) dispatch(received(), onCall, onSignal) }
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
        waiting.values.forEach { answer -> answer.complete(null) }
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

    private fun late(answer: CompletableFuture<DbusMessage?>) {
        val late = runCatching { answer.getNow(null) }
        late.getOrNull()?.closeFds()
    }

    private suspend fun replyOf(call: DbusCall, answer: CompletableFuture<DbusMessage?>): DbusMessage? {
        writing.withLock {
            val serial = ++lastSerial
            waiting[serial] = answer
            write(call.message(serial))
        }
        return answer.await()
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

    private fun received(): DbusMessage {
        val prefix = transport.read(DbusMessage.PREFIX)
        val bytes = prefix + transport.read(DbusMessage.remainderOf(prefix))
        val count = DbusMessage.fdsOf(bytes)
        if (count > 0 && !isPassingFds) throw DbusException("The bus sent descriptors it did not agree to")
        val fds = transport.takeFds(count)
        val message = runCatching { DbusMessage.decoded(bytes, fds) }
        message.onFailure { fds.forEach(UnixFd::close) }
        return message.getOrThrow()
    }

    private suspend fun dispatch(
        message: DbusMessage,
        onCall: (DbusMessage) -> Boolean,
        onSignal: (DbusMessage) -> Unit,
    ) {
        when (message.type) {
            DbusMessage.SIGNAL -> isolated { onSignal(message) }.onFailure { message.closeFds() }
            DbusMessage.CALL -> called(message, onCall)
            DbusMessage.REPLY, DbusMessage.ERROR -> answered(message)
        }
    }

    private suspend fun called(message: DbusMessage, onCall: (DbusMessage) -> Boolean) {
        val taken = isolated { onCall(message) }
        if (taken.getOrDefault(false)) return
        message.closeFds()
        val _ = refuse(message, UNKNOWN_METHOD)
    }

    private fun answered(message: DbusMessage) {
        val waiter = message.replyTo?.let(waiting::remove)
        if (waiter == null || !waiter.complete(message)) message.closeFds()
    }

    private suspend fun write(message: DbusMessage) {
        val bytes = message.encoded()
        withContext(NonCancellable + dispatcher) {
            val watchdog = launch {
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

    private class Opening(val connector: DbusConnector, val taken: (DbusTransport) -> Unit)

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
         * @param connector the way to the socket, [DbusConnectors.channel] unless descriptors must travel.
         * @return the connection, or `null` if the bus refused it or did not answer in time.
         * @since 1.0.0
         */
        public suspend fun open(
            path: FilePath,
            dispatcher: CoroutineDispatcher,
            timeout: Duration,
            connector: DbusConnector = DbusConnectors.channel,
        ): DbusConnection? = coroutineScope {
            val transport = AtomicReference<DbusTransport>()
            val isSettled = AtomicBoolean(false)
            val watchdog = launch(start = CoroutineStart.UNDISPATCHED) {
                try {
                    delay(timeout)
                } finally {
                    if (isSettled.compareAndSet(false, true)) transport.get()?.close()
                }
            }
            val taken = { found: DbusTransport ->
                transport.set(found)
                if (isSettled.get()) found.close()
            }
            val opening = Opening(connector = connector, taken = taken)
            val opened = attempted {
                connected(path = path, dispatcher = dispatcher, timeout = timeout, opening = opening)
            }
            val connection = opened.getOrNull()
            val isKept = connection != null && isSettled.compareAndSet(false, true)
            watchdog.cancel()
            if (!isKept) connection?.close()
            connection.takeIf { isKept }
        }

        @Suppress("MissingUseCall")
        private suspend fun connected(
            path: FilePath,
            dispatcher: CoroutineDispatcher,
            timeout: Duration,
            opening: Opening,
        ): DbusConnection = runInterruptible(dispatcher) {
            val transport = opening.connector.connect(path)
            opening.taken(transport)
            val connection = DbusConnection(transport = transport, dispatcher = dispatcher, timeout = timeout)
            val authenticated = runCatching { connection.authenticate() }
            authenticated.onFailure { transport.close() }
            authenticated.getOrThrow()
            connection
        }
    }
}
