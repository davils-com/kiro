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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.time.Duration

private const val MAX_ACTIONS: Int = 64

internal class WindowActions {
    private val waiting: LinkedBlockingQueue<FutureTask<*>> = LinkedBlockingQueue(MAX_ACTIONS)

    fun <T> run(limit: Duration, wake: () -> Boolean, action: () -> T): T {
        val task = FutureTask(action)
        check(waiting.offer(task)) { "The window has too many actions waiting" }
        if (!wake()) {
            val _ = waiting.remove(task)
            error("The window refused an action")
        }
        val done = runCatching { task.get(limit.inWholeMilliseconds, TimeUnit.MILLISECONDS) }
        val failure = done.exceptionOrNull() ?: return done.getOrThrow()
        val _ = task.cancel(false)
        val cause = (failure as? ExecutionException)?.cause
        if (cause != null) throw cause
        error("The window did not run an action in time")
    }

    fun serve() {
        generateSequence { waiting.poll() }.forEach(FutureTask<*>::run)
    }

    fun serveUntil(done: CompletableFuture<*>, limit: Duration) {
        val _ = done.whenComplete { _, _ -> val _ = waiting.offer(FutureTask {}) }
        val until = System.nanoTime() + limit.inWholeNanoseconds
        while (!done.isDone) {
            val task = waiting.poll(until - System.nanoTime(), TimeUnit.NANOSECONDS) ?: return
            task.run()
        }
    }

    fun cancel() {
        generateSequence { waiting.poll() }.forEach { task -> val _ = task.cancel(false) }
    }

    override fun toString(): String = "WindowActions(waiting=${waiting.size})"
}
