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
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.UnixDomainSocketAddress
import java.nio.ByteBuffer
import java.nio.channels.SocketChannel
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration

private const val LINE_LIMIT: Int = 1_024

private const val LINE_FEED: Byte = 0x0A

/**
 * A connection to the session bus over its socket. Calls may run at once; an answer finds its call by the serial.
 *
 * @since 1.0.0
 */
@DavilsInternal
public class DbusConnection private constructor(
    private val channel: SocketChannel,
    private val dispatcher: CoroutineDispatcher,
    private val timeout: Duration,
) {
    private val writing: Mutex = Mutex()
    private val waiting: MutableMap<Int, CompletableDeferred<DbusMessage?>> = ConcurrentHashMap()
    private var lastSerial: Int = 0

    /**
     * Calls a method and waits for its answer, at most as long as the timeout of the connection.
     *
     * @param call the call.
     * @return the answer, or `null` if the service refused the call, did not answer in time or the connection ended.
     * @since 1.0.0
     */
    public suspend fun call(call: DbusCall): DbusMessage? {
        val answer = CompletableDeferred<DbusMessage?>()
        var serial = 0
        val replied = attempted {
            withTimeoutOrNull(timeout) {
                writing.withLock {
                    serial = ++lastSerial
                    waiting[serial] = answer
                    write(call.message(serial).encoded())
                }
                answer.await()
            }
        }
        val _ = waiting.remove(serial)
        return replied.getOrNull()?.takeIf { reply -> reply.type == DbusMessage.REPLY }
    }

    /**
     * Begins to read from the bus. It must run before the first [call].
     *
     * @param scope the scope the reading runs in.
     * @param onSignal is handed every signal, on the thread that reads.
     * @since 1.0.0
     */
    public fun listen(scope: CoroutineScope, onSignal: (DbusMessage) -> Unit) {
        val _ = scope.launch(dispatcher) {
            val _ = attempted { while (true) receive(onSignal) }
            close()
        }
    }

    /**
     * Closes the socket; every call that waits ends without an answer.
     *
     * @since 1.0.0
     */
    public fun close() {
        channel.close()
        waiting.values.forEach { answer -> answer.complete(null) }
    }

    private fun receive(onSignal: (DbusMessage) -> Unit) {
        val prefix = read(DbusMessage.PREFIX)
        val message = DbusMessage.decoded(prefix + read(DbusMessage.remainderOf(prefix)))
        if (message.type == DbusMessage.SIGNAL) return onSignal(message)
        val _ = message.replyTo?.let(waiting::remove)?.complete(message)
    }

    private suspend fun write(bytes: ByteArray) {
        withContext(dispatcher) { send(bytes) }
    }

    private fun send(bytes: ByteArray) {
        val buffer = ByteBuffer.wrap(bytes)
        while (buffer.hasRemaining()) channel.write(buffer)
    }

    private fun read(count: Int): ByteArray {
        val buffer = ByteBuffer.allocate(count)
        while (buffer.hasRemaining()) {
            if (channel.read(buffer) < 0) throw DbusException("The bus closed the connection")
        }
        return buffer.array()
    }

    private fun authenticate() {
        send(byteArrayOf(0))
        send("AUTH EXTERNAL\r\n".encodeToByteArray())
        expect("DATA")
        send("DATA\r\n".encodeToByteArray())
        expect("OK")
        send("BEGIN\r\n".encodeToByteArray())
    }

    private fun expect(command: String) {
        val line = mutableListOf<Byte>()
        while (line.lastOrNull() != LINE_FEED) {
            if (line.size > LINE_LIMIT) throw DbusException("The bus answers with an endless line")
            line += read(1).first()
        }
        val answer = line.toByteArray().decodeToString()
        if (!answer.startsWith(command)) throw DbusException("The bus refused the authentication")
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
         * @return the connection, or `null` if the bus refused it or did not answer in time.
         * @since 1.0.0
         */
        public suspend fun open(path: FilePath, dispatcher: CoroutineDispatcher, timeout: Duration): DbusConnection? {
            val opened = withTimeoutOrNull(timeout) { attempted { connected(path, dispatcher, timeout) } }
            return opened?.getOrNull()
        }

        private suspend fun connected(
            path: FilePath,
            dispatcher: CoroutineDispatcher,
            timeout: Duration,
        ): DbusConnection = runInterruptible(dispatcher) {
            val channel = SocketChannel.open(UnixDomainSocketAddress.of(path.toString()))
            val connection = DbusConnection(channel = channel, dispatcher = dispatcher, timeout = timeout)
            val authenticated = runCatching { connection.authenticate() }
            authenticated.onFailure { channel.close() }
            authenticated.getOrThrow()
            connection
        }
    }
}
