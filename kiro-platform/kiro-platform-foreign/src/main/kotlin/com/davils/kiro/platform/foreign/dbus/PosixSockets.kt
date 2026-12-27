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

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.ForeignResult
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.Linker
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

private const val UNIX: Int = 1

private const val BACKLOG: Int = 16

private const val INTERRUPTED: Int = 4

private const val BOTH: Int = 2

private const val READABLE: Short = 1

private const val POLL_SIZE: Long = 8

private const val VECTOR_SIZE: Long = 16

private const val VECTOR: Long = 16

private const val VECTOR_LENGTH: Long = 24

private const val CONTROL: Long = 32

private const val CONTROL_LENGTH: Long = 40

private const val NO_SIGNAL_LEVEL: Int = 0xFFFF

private const val NO_SIGNAL: Int = 0x1022

private const val MAX_RETRIES: Int = 64

private const val CONNECT_SECONDS: Long = 3

private const val TIME_SIZE: Long = 16

@DavilsPlatformBinding
internal object PosixSockets {
    val layout: SocketLayout? = SocketLayout.of(System.getProperty("os.name"))

    private val lookup: SymbolLookup by lazy { Linker.nativeLinker().defaultLookup() }

    fun connect(path: String, seconds: Long = CONNECT_SECONDS): Int {
        val layout = required()
        val fd = opened(layout)
        limitSending(layout, fd, seconds)
        val connected = Arena.ofConfined().use { arena ->
            val address = addressOf(arena, layout, path)
            connected { Foreign.checked(function("connect"), listOf(fd, address, layout.addressSize.toInt())) }
        }
        if (connected.value != 0) {
            close(fd)
            throw DbusException("The socket refused the connection")
        }
        limitSending(layout, fd, 0)
        return fd
    }

    fun listen(path: String): Int {
        val layout = required()
        val fd = opened(layout)
        val bound = Arena.ofConfined().use { arena ->
            val address = addressOf(arena, layout, path)
            Foreign.integer(function("bind"), listOf(fd, address, layout.addressSize.toInt()))
        }
        val isListening = bound == 0 && Foreign.integer(function("listen"), listOf(fd, BACKLOG)) == 0
        if (!isListening) {
            close(fd)
            throw DbusException("The socket could not listen")
        }
        return fd
    }

    fun accept(server: Int, timeoutMillis: Int): Int? {
        val layout = required()
        if (!isReady(layout, server, timeoutMillis)) return null
        val accepted = Foreign.checked(function("accept"), listOf(server, MemorySegment.NULL, MemorySegment.NULL))
        if (accepted.value < 0 && !isRetried(accepted)) throw DbusException("The socket refused a connection")
        return accepted.value.takeIf { fd -> fd >= 0 }?.also { fd -> quiet(layout, fd) }
    }

    private fun isReady(layout: SocketLayout, server: Int, timeoutMillis: Int): Boolean =
        Arena.ofConfined().use { arena ->
            val poll = arena.allocate(POLL_SIZE, Int.SIZE_BYTES.toLong())
            poll.set(ValueLayout.JAVA_INT, 0, server)
            poll.set(ValueLayout.JAVA_SHORT, Int.SIZE_BYTES.toLong(), READABLE)
            val count: Any = 1L.takeIf { layout.isLong } ?: 1
            Foreign.integer(function("poll"), listOf(poll, count, timeoutMillis)) > 0
        }

    fun send(fd: Int, bytes: ByteArray, offset: Int, fds: IntArray): ForeignResult {
        val layout = required()
        return Arena.ofConfined().use { arena ->
            val length = bytes.size - offset
            val data = arena.allocate(maxOf(a = length, b = 1).toLong())
            MemorySegment.copy(bytes, offset, data, ValueLayout.JAVA_BYTE, 0, length)
            val size = maxOf(a = ControlMessages.space(layout, fds.size), b = 1L)
            val control = arena.allocate(size, Long.SIZE_BYTES.toLong())
            if (fds.isNotEmpty()) ControlMessages.write(layout, control, fds)
            val controlSize = ControlMessages.space(layout, fds.size).takeIf { fds.isNotEmpty() } ?: 0L
            val message = messageOf(
                arena = arena,
                layout = layout,
                data = data,
                length = length.toLong(),
                control = control,
                controlSize = controlSize,
            )
            Foreign.checked(function("sendmsg"), listOf(fd, message, layout.sendFlags))
        }
    }

    fun receive(fd: Int, into: ByteArray): PosixReceived {
        val layout = required()
        return Arena.ofConfined().use { arena -> received(arena = arena, layout = layout, fd = fd, into = into) }
    }

    private fun received(arena: Arena, layout: SocketLayout, fd: Int, into: ByteArray): PosixReceived {
        val data = arena.allocate(into.size.toLong())
        val space = ControlMessages.space(layout, ControlMessages.MAX_FDS)
        val control = arena.allocate(space, Long.SIZE_BYTES.toLong())
        val message = messageOf(
            arena = arena,
            layout = layout,
            data = data,
            length = into.size.toLong(),
            control = control,
            controlSize = space,
        )
        val result = Foreign.checked(function("recvmsg"), listOf(fd, message, layout.receiveFlags))
        if (isRetried(result)) return PosixReceived(count = -1, fds = IntArray(0))
        if (result.value < 0) throw DbusException("The socket refused to read")
        val fds = ControlMessages.read(layout, control, lengthOf(layout, message, CONTROL_LENGTH))
        val flags = message.get(ValueLayout.JAVA_INT, layout.messageFlags)
        if (flags and layout.truncated != 0) {
            fds.forEach(::close)
            throw DbusException("A socket passed more descriptors than it could hold")
        }
        MemorySegment.copy(data, ValueLayout.JAVA_BYTE, 0, into, 0, result.value)
        return PosixReceived(count = result.value, fds = fds)
    }

    fun isRetried(result: ForeignResult): Boolean =
        result.value < 0 && (result.error == INTERRUPTED || result.error == layout?.again)

    fun shutdown(fd: Int) {
        val _ = Foreign.integer(function("shutdown"), listOf(fd, BOTH))
    }

    fun close(fd: Int) {
        val _ = Foreign.integer(function("close"), listOf(fd))
    }

    private fun opened(layout: SocketLayout): Int {
        val fd = Foreign.integer(function("socket"), listOf(UNIX, layout.socketType, 0))
        if (fd < 0) throw DbusException("The system refused a socket")
        quiet(layout, fd)
        return fd
    }

    private fun quiet(layout: SocketLayout, fd: Int) {
        if (layout != SocketLayout.Darwin) return
        Arena.ofConfined().use { arena ->
            val one = arena.allocateFrom(ValueLayout.JAVA_INT, 1)
            val arguments = listOf(fd, NO_SIGNAL_LEVEL, NO_SIGNAL, one, Int.SIZE_BYTES)
            val _ = Foreign.integer(function("setsockopt"), arguments)
        }
    }

    private fun limitSending(layout: SocketLayout, fd: Int, seconds: Long) {
        Arena.ofConfined().use { arena ->
            val time = arena.allocate(TIME_SIZE, Long.SIZE_BYTES.toLong())
            time.set(ValueLayout.JAVA_LONG, 0, seconds)
            val arguments = listOf(fd, layout.socketLevel, layout.sendTimeout, time, TIME_SIZE.toInt())
            val _ = Foreign.integer(function("setsockopt"), arguments)
        }
    }

    private fun addressOf(arena: Arena, layout: SocketLayout, path: String): MemorySegment {
        val bytes = path.encodeToByteArray()
        val isFitting = bytes.size < layout.pathSize && 0.toByte() !in bytes
        if (!isFitting) throw DbusException("The path of a socket does not fit")
        val address = arena.allocate(layout.addressSize, Long.SIZE_BYTES.toLong())
        if (layout == SocketLayout.Darwin) {
            address.set(ValueLayout.JAVA_BYTE, 0, layout.addressSize.toByte())
            address.set(ValueLayout.JAVA_BYTE, 1, UNIX.toByte())
        }
        if (layout == SocketLayout.Linux) address.set(ValueLayout.JAVA_SHORT, 0, UNIX.toShort())
        MemorySegment.copy(bytes, 0, address, ValueLayout.JAVA_BYTE, 2, bytes.size)
        return address
    }

    private fun messageOf(
        arena: Arena,
        layout: SocketLayout,
        data: MemorySegment,
        length: Long,
        control: MemorySegment,
        controlSize: Long,
    ): MemorySegment {
        val vector = arena.allocate(VECTOR_SIZE, Long.SIZE_BYTES.toLong())
        vector.set(ValueLayout.ADDRESS, 0, data)
        vector.set(ValueLayout.JAVA_LONG, Long.SIZE_BYTES.toLong(), length)
        val message = arena.allocate(layout.messageSize, Long.SIZE_BYTES.toLong())
        message.set(ValueLayout.ADDRESS, VECTOR, vector)
        writeLength(layout = layout, message = message, offset = VECTOR_LENGTH, value = 1)
        message.set(ValueLayout.ADDRESS, CONTROL, control.takeIf { controlSize > 0 } ?: MemorySegment.NULL)
        writeLength(layout = layout, message = message, offset = CONTROL_LENGTH, value = controlSize)
        return message
    }

    private fun writeLength(layout: SocketLayout, message: MemorySegment, offset: Long, value: Long) {
        if (layout.isLong) return message.set(ValueLayout.JAVA_LONG, offset, value)
        message.set(ValueLayout.JAVA_INT, offset, value.toInt())
    }

    private fun lengthOf(layout: SocketLayout, message: MemorySegment, offset: Long): Long {
        if (layout.isLong) return message.get(ValueLayout.JAVA_LONG, offset)
        return message.get(ValueLayout.JAVA_INT, offset).toLong()
    }

    private fun connected(call: () -> ForeignResult): ForeignResult {
        val results = generateSequence(call()) { found -> found.takeIf(::isInterrupted)?.let { call() } }
        return results.take(MAX_RETRIES).last()
    }

    private fun isInterrupted(result: ForeignResult): Boolean = result.value < 0 && result.error == INTERRUPTED

    private fun required(): SocketLayout = layout ?: throw DbusException("This system has no sockets of Unix")

    private fun function(name: String): MemorySegment = lookup.find(name).orElseThrow()
}
