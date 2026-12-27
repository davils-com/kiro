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

package com.davils.kiro.platform.foreign.macos

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Duration

private const val CONTEXT_SIZE: Long = 80

private const val CONTEXT_INFO: Long = 8

private const val CONTEXT_PERFORM: Long = 72

private const val MAX_TASKS: Int = 256

private const val PAUSE: Long = 100

/**
 * A thread of its own that runs `CFRunLoopRun`, independent of AWT and of the main thread. A source of its own keeps
 * the loop alive and runs the actions that are handed to it; other sources are added and removed from any thread. An
 * exception of Objective-C that a source raises ends neither the process nor the loop.
 *
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class RunLoopThread private constructor(private val timeout: Duration) : AutoCloseable {
    private val gate: Any = Any()
    private val id: Long = ids.incrementAndGet()
    private val started: CompletableFuture<MemorySegment> = CompletableFuture()
    private val tasks: LinkedBlockingQueue<FutureTask<*>> = LinkedBlockingQueue(MAX_TASKS)
    private val thread: Thread = Thread(::loop, "kiro-run-loop").apply { isDaemon = true }

    @Volatile
    private var isRunning: Boolean = true

    @Volatile
    private var source: MemorySegment = MemorySegment.NULL

    /**
     * The run loop, `CFRunLoopRef`.
     *
     * @since 1.0.0
     */
    @Volatile
    public var loop: MemorySegment = MemorySegment.NULL
        private set

    /**
     * Whether the loop still runs.
     *
     * @since 1.0.0
     */
    public val isOpen: Boolean get() = isRunning && thread.isAlive

    /**
     * Adds a source in the default mode, `CFRunLoopAddSource`.
     *
     * @param source the source, `CFRunLoopSourceRef`.
     * @throws IllegalStateException if the loop ended.
     * @since 1.0.0
     */
    public fun add(source: MemorySegment): Unit = synchronized(gate) {
        check(isOpen && !ObjectiveC.isNil(loop)) { "The run loop ended" }
        Foreign.run(CoreFoundation.symbol("CFRunLoopAddSource"), listOf(loop, source, CoreFoundation.defaultMode))
    }

    /**
     * Removes a source, `CFRunLoopRemoveSource`.
     *
     * @param source the source.
     * @since 1.0.0
     */
    public fun remove(source: MemorySegment): Unit = synchronized(gate) {
        if (ObjectiveC.isNil(loop)) return
        Foreign.run(CoreFoundation.symbol("CFRunLoopRemoveSource"), listOf(loop, source, CoreFoundation.defaultMode))
    }

    /**
     * Runs an action on the thread of the loop and waits for it.
     *
     * @param T the type of the result.
     * @param action the action.
     * @return what the action returned.
     * @throws IllegalStateException if the loop ended, too many actions wait or the action did not end in time.
     * @since 1.0.0
     */
    public fun <T> onThread(action: () -> T): T {
        if (Thread.currentThread() == thread) return action()
        check(isOpen) { "The run loop ended" }
        val task = FutureTask(action)
        check(tasks.offer(task)) { "The run loop has too many actions waiting" }
        signal()
        val done = runCatching { task.get(timeout.inWholeMilliseconds, TimeUnit.MILLISECONDS) }
        val failure = done.exceptionOrNull() ?: return done.getOrThrow()
        val _ = task.cancel(false)
        val cause = (failure as? ExecutionException)?.cause
        if (cause != null) throw cause
        error("The run loop did not run an action in time")
    }

    /**
     * Stops the loop, removes and releases its source and waits a bounded time for the thread.
     *
     * @since 1.0.0
     */
    override fun close() {
        if (!isRunning) return
        isRunning = false
        if (Thread.currentThread() == thread) return stop()
        val stopping = FutureTask(::stop)
        if (tasks.offer(stopping)) signal()
        thread.join(timeout.inWholeMilliseconds)
    }

    /**
     * Shows whether the loop runs.
     *
     * @return the loop as text.
     * @since 1.0.0
     */
    override fun toString(): String = "RunLoopThread(isOpen=$isOpen)"

    private fun signal(): Unit = synchronized(gate) {
        if (ObjectiveC.isNil(source)) return
        Foreign.run(CoreFoundation.symbol("CFRunLoopSourceSignal"), listOf(source))
        Foreign.run(CoreFoundation.symbol("CFRunLoopWakeUp"), listOf(loop))
    }

    private fun stop() {
        Foreign.run(CoreFoundation.symbol("CFRunLoopStop"), listOf(loop))
    }

    private fun drain() {
        generateSequence { tasks.poll() }.forEach(FutureTask<*>::run)
    }

    private fun loop() {
        val current = Foreign.pointer(CoreFoundation.symbol("CFRunLoopGetCurrent"), emptyList())
        val created = Arena.ofConfined().use { arena ->
            val context = arena.allocate(CONTEXT_SIZE, ValueLayout.ADDRESS.byteAlignment())
            context.set(ValueLayout.ADDRESS, CONTEXT_INFO, MemorySegment.ofAddress(id))
            context.set(ValueLayout.ADDRESS, CONTEXT_PERFORM, perform)
            Foreign.pointer(CoreFoundation.symbol("CFRunLoopSourceCreate"), listOf(MemorySegment.NULL, 0L, context))
        }
        if (ObjectiveC.isNil(created)) {
            isRunning = false
            val _ = started.complete(MemorySegment.NULL)
            return
        }
        loops[id] = this
        loop = current
        source = created
        try {
            add(created)
            val _ = started.complete(current)
            turn()
        } finally {
            end(created)
        }
    }

    private fun turn() {
        while (isRunning) {
            val turned = isolated(ObjectiveC::runLoop)
            if (turned.isFailure) Thread.sleep(PAUSE)
        }
    }

    private fun end(created: MemorySegment) {
        isRunning = false
        remove(created)
        synchronized(gate) {
            source = MemorySegment.NULL
            loop = MemorySegment.NULL
        }
        Foreign.run(CoreFoundation.symbol("CFRunLoopSourceInvalidate"), listOf(created))
        CoreFoundation.release(created)
        loops.remove(id)
        generateSequence { tasks.poll() }.forEach { task -> task.cancel(false) }
    }

    /**
     * Starts loops.
     *
     * @since 1.0.0
     */
    public companion object {
        private val ids: AtomicLong = AtomicLong()
        private val loops: MutableMap<Long, RunLoopThread> = ConcurrentHashMap()

        private val perform: MemorySegment by lazy {
            Foreign.callback(listOf(ValueLayout.ADDRESS)) { arguments ->
                val info = arguments[0] as? MemorySegment
                val _ = isolated { info?.let { found -> loops[found.address()] }?.drain() }
                null
            }
        }

        /**
         * Starts a thread with a run loop and waits until the loop runs.
         *
         * @param timeout how long the start and an action on the thread may take.
         * @param isNativeAllowed whether native code may run.
         * @return the loop, or `null` if native access is not allowed, the native library of Kiro is missing or the
         *   loop did not start in time.
         * @since 1.0.0
         */
        public fun start(timeout: Duration, isNativeAllowed: Boolean = Foreign.isAllowed): RunLoopThread? {
            if (!isNativeAllowed || !NativeLibrary.isPresent) return null
            val started = RunLoopThread(timeout)
            started.thread.start()
            val loop = runCatching { started.started.get(timeout.inWholeMilliseconds, TimeUnit.MILLISECONDS) }
            val isRunning = loop.getOrNull()?.let { found -> !ObjectiveC.isNil(found) } == true
            if (!isRunning) started.close()
            return started.takeIf { isRunning }
        }
    }
}
