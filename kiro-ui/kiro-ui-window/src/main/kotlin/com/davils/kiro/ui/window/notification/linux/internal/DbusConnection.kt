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

package com.davils.kiro.ui.window.notification.linux.internal

import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.UnixDomainSocketAddress
import java.nio.ByteBuffer
import java.nio.channels.SocketChannel
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration

private const val LINE_LIMIT: Int = 1_024

private const val LINE_FEED: Byte = 0x0A

internal class DbusConnection private constructor(
    private val channel: SocketChannel,
    private val dispatcher: CoroutineDispatcher,
    private val timeout: Duration,
) {
    private val writing: Mutex = Mutex()
    private val waiting: MutableMap<Int, CompletableDeferred<DbusMessage?>> = ConcurrentHashMap()
    private var lastSerial: Int = 0

    suspend fun call(call: DbusCall): DbusMessage? {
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

    fun listen(scope: CoroutineScope, onSignal: (DbusMessage) -> Unit) {
        val _ = scope.launch(dispatcher) {
            val _ = attempted { while (true) receive(onSignal) }
            close()
        }
    }

    fun close() {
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

    companion object {
        suspend fun open(path: Path, dispatcher: CoroutineDispatcher, timeout: Duration): DbusConnection? {
            val opened = withTimeoutOrNull(timeout) { attempted { connected(path, dispatcher, timeout) } }
            return opened?.getOrNull()
        }

        private suspend fun connected(path: Path, dispatcher: CoroutineDispatcher, timeout: Duration): DbusConnection =
            withContext(dispatcher) {
                val channel = SocketChannel.open(UnixDomainSocketAddress.of(path))
                val connection = DbusConnection(channel = channel, dispatcher = dispatcher, timeout = timeout)
                val authenticated = attempted { connection.authenticate() }
                authenticated.onFailure { channel.close() }
                authenticated.getOrThrow()
                connection
            }
    }
}
