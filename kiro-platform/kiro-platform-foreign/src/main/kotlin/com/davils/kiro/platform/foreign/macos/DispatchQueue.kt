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

package com.davils.kiro.platform.foreign.macos

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

private const val MAX_PENDING: Int = 1_024

/**
 * A serial queue of Grand Central Dispatch, `dispatch_queue_create`, which runs actions with `dispatch_async_f`
 * one after the other on a thread of the system. Every action runs contained.
 *
 * @property queue the queue, `dispatch_queue_t`.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class DispatchQueue private constructor(public val queue: MemorySegment) : AutoCloseable {
    @Volatile
    private var isClosed: Boolean = false

    /**
     * Runs an action on the queue, `dispatch_async_f`.
     *
     * @param isRequired whether the action is queued however many wait, such as one that gives something back.
     * @param action the action; what it throws is contained.
     * @return whether the action was queued, `false` once the queue is closed or too many actions wait.
     * @since 1.0.0
     */
    @Synchronized
    public fun async(isRequired: Boolean = false, action: () -> Unit): Boolean {
        val isFull = pending.size >= MAX_PENDING && !isRequired
        if (isClosed || isFull) return false
        val id = ids.incrementAndGet()
        pending[id] = action
        Foreign.run(symbol("dispatch_async_f"), listOf(queue, MemorySegment.ofAddress(id), work))
        return true
    }

    /**
     * Releases the queue, `dispatch_release`; actions that were queued still run.
     *
     * @since 1.0.0
     */
    @Synchronized
    override fun close() {
        if (isClosed) return
        isClosed = true
        Foreign.run(symbol("dispatch_release"), listOf(queue))
    }

    /**
     * Shows whether the queue is closed.
     *
     * @return the queue as text.
     * @since 1.0.0
     */
    override fun toString(): String = "DispatchQueue(isClosed=$isClosed)"

    /**
     * Creates queues.
     *
     * @since 1.0.0
     */
    public companion object {
        private val ids: AtomicLong = AtomicLong()
        private val pending: MutableMap<Long, () -> Unit> = ConcurrentHashMap()
        private val system: SymbolLookup by lazy { Foreign.library("/usr/lib/libSystem.B.dylib") }

        private val work: MemorySegment by lazy {
            Foreign.callback(listOf(ValueLayout.ADDRESS)) { arguments ->
                val context = arguments[0] as? MemorySegment
                val action = context?.let { found -> pending.remove(found.address()) }
                val _ = isolated { action?.invoke() }
                null
            }
        }

        /**
         * Creates a serial queue.
         *
         * @param label the label the system shows for the queue.
         * @param isNativeAllowed whether native code may run.
         * @return the queue, or `null` if native access is not allowed or the system refused it.
         * @since 1.0.0
         */
        public fun create(label: String, isNativeAllowed: Boolean = Foreign.isAllowed): DispatchQueue? {
            if (!isNativeAllowed) return null
            val queue = Arena.ofConfined().use { arena ->
                Foreign.pointer(symbol("dispatch_queue_create"), listOf(arena.allocateFrom(label), MemorySegment.NULL))
            }
            return queue.takeUnless(ObjectiveC::isNil)?.let(::DispatchQueue)
        }

        /**
         * Returns the queue of the main thread, which runs its actions once a user interface runs there. Closing it
         * only keeps this object from taking more actions.
         *
         * @return the queue.
         * @since 1.0.0
         */
        public fun main(): DispatchQueue = DispatchQueue(symbol("_dispatch_main_q"))

        private fun symbol(name: String): MemorySegment = system.find(name).orElseThrow()
    }
}
