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

import com.davils.kore.core.annotation.DavilsInternal
import java.util.concurrent.LinkedBlockingQueue

internal class PipeTransport(
    override val isPassingFds: Boolean,
    private val inbox: LinkedBlockingQueue<PipeChunk>,
    private val outbox: LinkedBlockingQueue<PipeChunk>,
    private val closer: (Int) -> Unit,
) : DbusTransport {
    private val queued: ArrayDeque<UnixFd> = ArrayDeque()
    private var pending: ByteArray = ByteArray(0)

    @Volatile
    private var isClosed: Boolean = false

    override fun write(bytes: ByteArray, fds: List<UnixFd>) {
        if (isClosed) throw DbusException("closed")
        if (fds.isNotEmpty() && !isPassingFds) throw DbusException("no descriptors")
        outbox.put(PipeChunk(bytes, fds.map(UnixFd::number)))
    }

    override fun read(count: Int): ByteArray {
        while (pending.size < count) take()
        val read = pending.copyOf(count)
        pending = pending.copyOfRange(fromIndex = count, toIndex = pending.size)
        return read
    }

    override fun takeFds(count: Int): List<UnixFd> = synchronized(queued) {
        if (count > queued.size) throw DbusException("missing")
        List(count) { queued.removeFirst() }
    }

    override fun close() {
        isClosed = true
        inbox.put(PipeChunk.End)
        outbox.put(PipeChunk.End)
        synchronized(queued) {
            queued.forEach(UnixFd::close)
            queued.clear()
        }
    }

    private fun fdOf(number: Int): UnixFd = UnixFd(number, closer)

    private fun take() {
        val chunk = inbox.take()
        if (chunk === PipeChunk.End || isClosed) {
            inbox.put(PipeChunk.End)
            throw DbusException("closed")
        }
        val received = chunk.fds.map(::fdOf)
        synchronized(queued) { queued += received }
        pending += chunk.bytes
    }
}
