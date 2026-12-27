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

package com.davils.kiro.platform.web.drive.internal.remote

import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExecutorCoroutineDispatcher
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

internal class RemoteSession(
    private val link: RemoteLink,
    private val onEvent: (RemoteReader) -> Unit,
    private val onGone: (WebFailure) -> Unit,
) {
    private val threads: ExecutorCoroutineDispatcher =
        Executors.newFixedThreadPool(2, ::threadOf).asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + threads)
    private val outbox = RemoteOutbox(link)
    private val open = AtomicBoolean(true)
    private val end = CompletableDeferred<Unit>()

    val isOpen: Boolean get() = open.get()

    fun start() {
        val _ = scope.launch { write() }
        val _ = scope.launch { listen() }
    }

    fun offer(message: ByteArray): Boolean = outbox.offer(message)

    fun send(message: ByteArray) {
        if (!offer(message)) link.close()
    }

    suspend fun deliver(message: () -> ByteArray?) {
        outbox.deliver(message)
    }

    fun close() {
        open.set(false)
        link.close()
        outbox.close()
    }

    suspend fun join() {
        end.join()
    }

    private suspend fun write() {
        val _ = attempted { outbox.drain() }
        link.close()
    }

    private suspend fun listen() {
        val _ = attempted { hear() }
        link.close()
        outbox.close()
        val _ = attempted { if (open.compareAndSet(true, false)) onGone(link.problem) }
        val _ = attempted { hear() }
        val _ = end.complete(Unit)
        threads.close()
    }

    private fun hear() {
        while (true) {
            val message = link.receive() ?: return
            if (open.get()) onEvent(RemoteReader(message))
        }
    }

    private fun threadOf(work: Runnable): Thread = Thread(work, "kiro-web").apply { isDaemon = true }
}
