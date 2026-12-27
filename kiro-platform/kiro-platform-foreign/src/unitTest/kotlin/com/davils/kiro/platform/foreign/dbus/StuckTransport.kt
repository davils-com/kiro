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
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import java.util.concurrent.CountDownLatch

class StuckTransport : DbusTransport {
    private val closed: CountDownLatch = CountDownLatch(1)
    val reached: CompletableDeferred<Unit> = CompletableDeferred()
    val isClosed: Boolean get() = closed.count == 0L

    override val isPassingFds: Boolean = false

    override fun write(bytes: ByteArray, fds: List<UnixFd>) {
        if (isClosed) throw DbusException("closed")
    }

    override fun read(count: Int): ByteArray {
        val _ = reached.complete(Unit)
        awaitUninterruptibly()
        throw DbusException("closed")
    }

    suspend fun closed(dispatcher: CoroutineDispatcher = Dispatchers.IO) {
        runInterruptible(dispatcher) { closed.await() }
    }

    override fun takeFds(count: Int): List<UnixFd> = emptyList()

    override fun close() {
        closed.countDown()
    }

    private tailrec fun awaitUninterruptibly() {
        val waited = runCatching { closed.await() }
        if (waited.isFailure) awaitUninterruptibly()
    }
}
