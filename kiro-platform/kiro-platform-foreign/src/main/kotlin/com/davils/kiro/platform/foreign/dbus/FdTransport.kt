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
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

private const val CHUNK: Int = 65_536

private const val MAX_QUEUED: Int = 1_024

private const val MAX_RETRIES: Int = 64

private const val CLOSE_WAIT: Long = 5

@DavilsPlatformBinding
internal class FdTransport(private val fd: Int) : DbusTransport {
    private val reading: ReentrantLock = ReentrantLock()
    private val writing: ReentrantLock = ReentrantLock()
    private val closed: AtomicBoolean = AtomicBoolean(false)
    private val queued: ArrayDeque<UnixFd> = ArrayDeque()
    private val buffer: ByteArray = ByteArray(CHUNK)
    private var start: Int = 0
    private var end: Int = 0

    override val isPassingFds: Boolean = true

    override fun write(bytes: ByteArray, fds: List<UnixFd>) {
        if (fds.size > ControlMessages.MAX_FDS) throw DbusException("A message carries too many descriptors")
        writing.withLock { sent(bytes = bytes, offset = 0, fds = fds.map(UnixFd::number).toIntArray(), retries = 0) }
    }

    override fun read(count: Int): ByteArray = reading.withLock {
        val bytes = ByteArray(count)
        filled(bytes, 0)
        bytes
    }

    override fun takeFds(count: Int): List<UnixFd> = synchronized(queued) {
        if (count > queued.size) throw DbusException("A message names more descriptors than arrived")
        List(count) { queued.removeFirst() }
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        PosixSockets.shutdown(fd)
        val until = System.nanoTime() + TimeUnit.SECONDS.toNanos(CLOSE_WAIT)
        val isRead = isLocked(reading, until)
        val isWritten = isLocked(writing, until)
        if (isRead && isWritten) PosixSockets.close(fd)
        if (isWritten) writing.unlock()
        if (isRead) reading.unlock()
        synchronized(queued) {
            queued.forEach(UnixFd::close)
            queued.clear()
        }
    }

    override fun toString(): String = "FdTransport(isOpen=${!closed.get()}, queued=${queued.size})"

    private fun isLocked(lock: ReentrantLock, until: Long): Boolean {
        val tried = runCatching { lock.tryLock(until - System.nanoTime(), TimeUnit.NANOSECONDS) }
        val isTaken = tried.getOrNull()
        if (isTaken != null) return isTaken
        val isTakenLater = isLocked(lock, until)
        Thread.currentThread().interrupt()
        return isTakenLater
    }

    private tailrec fun sent(bytes: ByteArray, offset: Int, fds: IntArray, retries: Int) {
        if (offset >= bytes.size && fds.isEmpty()) return
        if (closed.get()) throw DbusException("The connection is closed")
        val result = PosixSockets.send(fd = fd, bytes = bytes, offset = offset, fds = fds)
        val isRetried = PosixSockets.isRetried(result) && retries < MAX_RETRIES
        if (!isRetried && result.value <= 0) throw DbusException("The bus closed the connection")
        val written = result.value.takeUnless { isRetried } ?: 0
        val remaining = fds.takeIf { isRetried } ?: IntArray(0)
        val next = (retries + 1).takeIf { isRetried } ?: 0
        sent(bytes = bytes, offset = offset + written, fds = remaining, retries = next)
    }

    private tailrec fun filled(bytes: ByteArray, filled: Int) {
        if (filled >= bytes.size) return
        filled(bytes, copied(bytes, filled))
    }

    private fun copied(bytes: ByteArray, filled: Int): Int {
        if (start == end) fill(retries = 0)
        val count = minOf(a = bytes.size - filled, b = end - start)
        buffer.copyInto(destination = bytes, destinationOffset = filled, startIndex = start, endIndex = start + count)
        start += count
        return filled + count
    }

    private tailrec fun fill(retries: Int) {
        if (closed.get()) throw DbusException("The connection is closed")
        val received = PosixSockets.receive(fd, buffer)
        keep(received.fds)
        if (received.count < 0 && retries < MAX_RETRIES) return fill(retries + 1)
        if (received.count <= 0) throw DbusException("The bus closed the connection")
        start = 0
        end = received.count
    }

    private fun keep(fds: IntArray) {
        val owned = fds.map(::owned)
        val isKept = synchronized(queued) {
            val isRoom = queued.size + owned.size <= MAX_QUEUED
            if (isRoom) queued.addAll(owned)
            isRoom
        }
        if (isKept) return
        owned.forEach(UnixFd::close)
        throw DbusException("Too many descriptors arrived that nobody took")
    }

    private fun owned(number: Int): UnixFd = UnixFd(number, PosixSockets::close)

    companion object {
        fun connect(path: FilePath): DbusTransport = FdTransport(PosixSockets.connect(path.toString()))
    }
}
