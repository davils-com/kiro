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
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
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

/**
 * A connection to a bus over its socket. Calls may run at once; an answer finds its call by the serial. Descriptors
 * travel only when the transport passes them and the bus agreed to `NEGOTIATE_UNIX_FD`; one that nobody takes, such as
 * on a late answer, is closed.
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
        var serial = 0
        val replied = attempted {
            withTimeoutOrNull(timeout) {
                writing.withLock {
                    serial = ++lastSerial
                    waiting[serial] = answer
                    write(call.message(serial))
                }
                answer.await()
            }
        }
        val _ = waiting.remove(serial)
        val found = replied.getOrNull()
        if (found == null && !answer.complete(null)) late(answer)
        return found?.takeIf { reply -> reply.type == DbusMessage.REPLY || reply.type == DbusMessage.ERROR }
    }

    /**
     * Begins to read from the bus. It must run before the first [call].
     *
     * @param scope the scope the reading runs in.
     * @param onSignal is handed every signal, on the thread that reads, and owns its descriptors.
     * @since 1.0.0
     */
    public fun listen(scope: CoroutineScope, onSignal: (DbusMessage) -> Unit) {
        val _ = scope.launch(dispatcher) {
            val _ = attempted { while (true) receive(onSignal) }
            close()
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

    private fun late(answer: CompletableFuture<DbusMessage?>) {
        val late = runCatching { answer.getNow(null) }
        late.getOrNull()?.closeFds()
    }

    private fun receive(onSignal: (DbusMessage) -> Unit) {
        val prefix = transport.read(DbusMessage.PREFIX)
        val bytes = prefix + transport.read(DbusMessage.remainderOf(prefix))
        val count = DbusMessage.fdsOf(bytes)
        if (count > 0 && !isPassingFds) throw DbusException("The bus sent descriptors it did not agree to")
        val fds = transport.takeFds(count)
        val message = runCatching { DbusMessage.decoded(bytes, fds) }
        message.onFailure { fds.forEach(UnixFd::close) }
        dispatch(message.getOrThrow(), onSignal)
    }

    private fun dispatch(message: DbusMessage, onSignal: (DbusMessage) -> Unit) {
        if (message.type == DbusMessage.SIGNAL) return onSignal(message)
        val waiter = message.replyTo?.let(waiting::remove)
        if (waiter == null || !waiter.complete(message)) message.closeFds()
    }

    private suspend fun write(message: DbusMessage) {
        val bytes = message.encoded()
        withContext(dispatcher) { transport.write(bytes, message.fds) }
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
            val watchdog = launch {
                delay(timeout)
                if (isSettled.compareAndSet(false, true)) transport.get()?.close()
            }
            val taken = { found: DbusTransport ->
                transport.set(found)
                if (isSettled.get()) found.close()
            }
            val opening = Opening(connector = connector, taken = taken)
            val opened = attempted {
                connected(path = path, dispatcher = dispatcher, timeout = timeout, opening = opening)
            }
            watchdog.cancel()
            val connection = opened.getOrNull()
            val isKept = connection != null && isSettled.compareAndSet(false, true)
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
